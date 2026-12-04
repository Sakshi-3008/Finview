require("dotenv").config();

const express = require("express");
const path = require("path");
const fs = require("fs/promises");
const { MongoClient } = require("mongodb");

const app = express();
const PORT = process.env.PORT || 3000;
const DATA_DIR = path.join(__dirname, "data");
const CONSTRAINT_FILE = path.join(DATA_DIR, "constraints.json");

app.use(express.json());
app.use(express.static(path.join(__dirname, "public")));

let mongoClient = null;
let db = null;

async function connectMongo() {
  if (!process.env.MONGO_URI) {
    console.log("MongoDB URI not configured. Running in JSON fallback mode.");
    return;
  }

  try {
    mongoClient = new MongoClient(process.env.MONGO_URI);
    await mongoClient.connect();
    db = mongoClient.db();
    console.log("Connected to MongoDB:", db.databaseName);
  } catch (error) {
    console.error("MongoDB connection failed. JSON fallback will be used.");
    console.error(error.message);
    mongoClient = null;
    db = null;
  }
}

async function readJson(file) {
  const raw = await fs.readFile(file, "utf-8");
  return JSON.parse(raw);
}

async function writeJson(file, data) {
  await fs.writeFile(file, JSON.stringify(data, null, 2));
}

async function getConstraints() {
  if (db) {
    const records = await db.collection("constraints").find({}).sort({ code: 1 }).toArray();
    if (records.length > 0) return records.map(({ _id, ...item }) => item);
  }
  return readJson(CONSTRAINT_FILE);
}

async function saveConstraints(records) {
  if (db) {
    const collection = db.collection("constraints");
    await collection.deleteMany({});
    if (records.length) await collection.insertMany(records);
  }
  await writeJson(CONSTRAINT_FILE, records);
}

function evaluateConstraint(constraint, sampleValue) {
  const pass = constraint.operator === ">="
    ? sampleValue >= constraint.limit
    : constraint.operator === "<="
      ? sampleValue <= constraint.limit
      : false;

  return {
    ...constraint,
    sampleValue,
    status: pass ? "PASS" : "BREACH"
  };
}

function runLocalOptimization(constraints, scenario = {}) {
  const shock = Number(scenario.withdrawalShock || 0);
  const fundingCostChange = Number(scenario.fundingCostChange || 0);
  const fxShock = Number(scenario.fxShock || 0);

  const branches = [
    { name: "Mumbai", cash: 4120, minimum: 1800 },
    { name: "Delhi", cash: 1150, minimum: 1400 },
    { name: "Pune", cash: 1240, minimum: 900 },
    { name: "Bengaluru", cash: 1980, minimum: 1200 },
    { name: "Chennai", cash: 1010, minimum: 1050 }
  ];

  branches.forEach(branch => {
    branch.cash = Math.max(0, branch.cash - shock * 0.2);
    branch.surplus = branch.cash - branch.minimum;
  });

  const recommendations = [];
  let totalCost = 0;

  const donors = branches.filter(b => b.surplus > 0).sort((a, b) => b.surplus - a.surplus);
  const receivers = branches.filter(b => b.surplus < 0).sort((a, b) => a.surplus - b.surplus);

  for (const receiver of receivers) {
    let deficit = Math.abs(receiver.surplus);

    for (const donor of donors) {
      if (deficit <= 0 || donor.surplus <= 0) break;

      const amount = Math.min(deficit, donor.surplus, 500);
      if (amount <= 0) continue;

      const cost = (amount / 100) * (0.10 + fundingCostChange / 100);
      recommendations.push({
        from: donor.name,
        to: receiver.name,
        amount: Number(amount.toFixed(2)),
        cost: Number(cost.toFixed(2)),
        reason: `${receiver.name} needs liquidity coverage`
      });

      donor.surplus -= amount;
      deficit -= amount;
      totalCost += cost;
    }
  }

  const sampleValues = {
    totalLiquidity: branches.reduce((sum, b) => sum + b.cash, 0),
    mumbaiLiquidity: branches[0].cash,
    delhiLiquidity: branches[1].cash,
    puneLiquidity: branches[2].cash,
    bengaluruLiquidity: branches[3].cash,
    chennaiLiquidity: branches[4].cash,
    internalTransfer: recommendations.reduce((sum, r) => sum + r.amount, 0),
    tbillAllocation: 320,
    cashHolding: 4200 - shock,
    borrowing: 0,
    usdExposure: 980 + fxShock,
    eurExposure: 410,
    counterpartyExposure: 620,
    hqlA: 3900 - shock,
    maturityGap: 640,
    stressCoverage: 1.35 - shock / 10000,
    repoCost: 6.8 + fundingCostChange,
    dailyOutflow: 1420 + shock,
    forecastConfidence: 0.86,
    idleCash: 620
  };

  const evaluatedConstraints = constraints
    .filter(c => c.enabled)
    .map(c => evaluateConstraint(c, sampleValues[c.variable] ?? 0));

  return {
    mode: "LOCAL_DEMO",
    generatedAt: new Date().toISOString(),
    scenario,
    recommendations,
    totalTransferCost: Number(totalCost.toFixed(2)),
    evaluatedConstraints,
    sampleValues
  };
}

// -------------------- Constraint CRUD --------------------

app.get("/api/constraints", async (req, res) => {
  try {
    res.json({ success: true, constraints: await getConstraints() });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.post("/api/constraints", async (req, res) => {
  try {
    const constraints = await getConstraints();
    const incoming = req.body;

    if (!incoming.code || !incoming.name || !incoming.variable || !incoming.operator) {
      return res.status(400).json({ success: false, message: "code, name, variable and operator are required" });
    }

    if (constraints.some(c => c.code === incoming.code)) {
      return res.status(409).json({ success: false, message: "Constraint code already exists" });
    }

    const record = {
      ...incoming,
      limit: Number(incoming.limit),
      enabled: incoming.enabled !== false
    };

    constraints.push(record);
    await saveConstraints(constraints);
    res.status(201).json({ success: true, constraint: record });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.put("/api/constraints/:code", async (req, res) => {
  try {
    const constraints = await getConstraints();
    const index = constraints.findIndex(c => c.code === req.params.code);

    if (index === -1) {
      return res.status(404).json({ success: false, message: "Constraint not found" });
    }

    constraints[index] = {
      ...constraints[index],
      ...req.body,
      code: constraints[index].code,
      limit: Number(req.body.limit ?? constraints[index].limit)
    };

    await saveConstraints(constraints);
    res.json({ success: true, constraint: constraints[index] });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.delete("/api/constraints/:code", async (req, res) => {
  try {
    const constraints = await getConstraints();
    const filtered = constraints.filter(c => c.code !== req.params.code);

    if (filtered.length === constraints.length) {
      return res.status(404).json({ success: false, message: "Constraint not found" });
    }

    await saveConstraints(filtered);
    res.json({ success: true, message: "Constraint deleted" });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// -------------------- Modules --------------------

app.get("/api/summary", async (req, res) => {
  const result = runLocalOptimization(await getConstraints());
  res.json({
    success: true,
    totalCash: result.sampleValues.totalLiquidity,
    totalMinimumLiquidity: 6350,
    projectedSurplus: result.sampleValues.totalLiquidity - 6350,
    activeConstraints: result.evaluatedConstraints.length,
    breaches: result.evaluatedConstraints.filter(c => c.status === "BREACH").length,
    alerts: 3
  });
});

app.get("/api/branches", (req, res) => {
  res.json({
    success: true,
    branches: [
      { name: "Mumbai", cash: 4120, minimum: 1800 },
      { name: "Delhi", cash: 1150, minimum: 1400 },
      { name: "Pune", cash: 1240, minimum: 900 },
      { name: "Bengaluru", cash: 1980, minimum: 1200 },
      { name: "Chennai", cash: 1010, minimum: 1050 }
    ]
  });
});

app.get("/api/forecast", (req, res) => {
  const base = 8270;
  const data = Array.from({ length: 14 }, (_, index) => ({
    day: `D${index + 1}`,
    projected: Math.round(base + index * 45 - Math.sin(index / 2) * 180),
    minimum: 4210
  }));
  res.json({ success: true, forecast: data });
});

app.post("/api/optimize", async (req, res) => {
  try {
    const constraints = await getConstraints();
    const scenario = req.body?.scenario || {};

    if (process.env.OPTIMIZATION_API_URL) {
      try {
        const headers = { "Content-Type": "application/json" };
        if (process.env.OPTIMIZATION_API_KEY) {
          headers[process.env.OPTIMIZATION_API_HEADER || "x-api-key"] = process.env.OPTIMIZATION_API_KEY;
        }

        const externalResponse = await fetch(process.env.OPTIMIZATION_API_URL, {
          method: "POST",
          headers,
          body: JSON.stringify({ constraints, scenario })
        });

        if (externalResponse.ok) {
          const externalResult = await externalResponse.json();
          return res.json({ success: true, ...externalResult, mode: "EXTERNAL_API" });
        }
      } catch (error) {
        console.error("External optimization API failed; using local optimizer:", error.message);
      }
    }

    res.json({ success: true, ...runLocalOptimization(constraints, scenario) });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.get("/api/health", (req, res) => {
  res.json({
    status: "UP",
    mongoConnected: Boolean(db),
    externalOptimizationConfigured: Boolean(process.env.OPTIMIZATION_API_URL)
  });
});

connectMongo().then(() => {
  app.listen(PORT, () => {
    console.log(`LIQUIDEX running at http://localhost:${PORT}`);
  });
});
