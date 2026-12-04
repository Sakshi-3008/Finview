import { useEffect, useState } from "react";
import { Save } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { cn } from "@/lib/utils";
import {
  getAuth,
  getTwin,
  simulate,
  simulations as getSimulations,
  deleteSimulation
} from "../../lib/api";
import { money, type Simulation } from "../../features/banking/data";
import {
  ComparisonChart,
  EstimateNote,
  FinancialHealthCard,
  Section,
  SimulationHistory
} from "./core";

const modes = [
  "Income Change",
  "Expense Change",
  "Interest Rate Change",
  "EMI / Tenure Change",
  "New Obligation",
  "Combined Scenario"
];

const scenarioType = (m: string) =>
  m === "Income Change"
    ? "INCOME_CHANGE"
    : m === "Expense Change"
    ? "EXPENSE_CHANGE"
    : m === "Interest Rate Change"
    ? "INTEREST_RATE_CHANGE"
    : m === "EMI / Tenure Change"
    ? "EMI_TENURE_CHANGE"
    : m === "New Obligation"
    ? "NEW_OBLIGATION"
    : "COMBINED";

export function SimulationWorkbench({
  manager = false,
  customerId
}: {
  manager?: boolean;
  customerId?: string;
}) {
  const auth = getAuth();
  const targetId = customerId || auth?.customerId;
  const [mode, setMode] = useState(modes[0]);

  // Individual scenario state
  const [incomePct, setIncomePct] = useState(0);
  const [expenseDelta, setExpenseDelta] = useState(0);
  const [rate, setRate] = useState(0);
  const [emi, setEmi] = useState(0);
  const [tenure, setTenure] = useState(0);
  const [obligation, setObligation] = useState(0);

  // Combined scenario multi-variable state
  const [combIncome, setCombIncome] = useState(0);
  const [combExpenses, setCombExpenses] = useState(0);
  const [combObligation, setCombObligation] = useState(0);
  const [combEmi, setCombEmi] = useState(0);
  const [combRate, setCombRate] = useState(0);
  const [combTenure, setCombTenure] = useState(0);

  const [result, setResult] = useState<any>();
  const [history, setHistory] = useState<any[]>([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!targetId) return;
    Promise.all([getTwin(targetId), getSimulations(targetId)])
      .then(([t, h]) => {
        const baseRate = t.loan?.interestRate ?? 0;
        const baseEmi = t.loan?.emi ?? 0;
        const baseTenure = t.loan?.remainingTenure ?? 0;
        const baseIncome = t.income ?? t.monthlyIncome ?? 0;
        const baseExpenses = t.expenses ?? t.monthlyExpenses ?? 0;

        setRate(baseRate);
        setEmi(baseEmi);
        setTenure(baseTenure);

        // Load baseline values for the combined scenario
        setCombIncome(baseIncome);
        setCombExpenses(baseExpenses);
        setCombObligation(0);
        setCombEmi(baseEmi);
        setCombRate(baseRate);
        setCombTenure(baseTenure);

        setHistory(h);
      })
      .catch(() => {});
  }, [targetId]);

  async function run() {
    if (!targetId) return;
    setBusy(true);
    setError("");
    try {
      let body: any = {
        scenarioType: scenarioType(mode),
        name: mode
      };

      if (mode === "Income Change") {
        body.changeDescription = `Income ${incomePct}%`;
        body.incomeChangePercent = incomePct;
      } else if (mode === "Expense Change") {
        body.changeDescription = `Expenses ${expenseDelta >= 0 ? "+" : ""}${money(expenseDelta)}`;
        body.expenseChange = expenseDelta;
      } else if (mode === "Interest Rate Change") {
        body.changeDescription = `Rate ${rate}%`;
        body.interestRate = rate;
      } else if (mode === "EMI / Tenure Change") {
        body.changeDescription = `${money(emi)} / ${tenure} months`;
        body.emi = emi;
        body.tenure = tenure;
      } else if (mode === "New Obligation") {
        body.changeDescription = `New obligation ${money(obligation)}`;
        body.newObligation = obligation;
      } else if (mode === "Combined Scenario") {
        body.changeDescription = `Income ${money(combIncome)}, Expenses ${money(combExpenses)}, +Obligation ${money(combObligation)}, EMI ${money(combEmi)}, Rate ${combRate}%, Tenure ${combTenure}m`;
        body.simulatedIncome = combIncome;
        body.simulatedExpenses = combExpenses;
        body.newObligation = combObligation;
        body.emi = combEmi;
        body.interestRate = combRate;
        body.tenure = combTenure;
      }

      const r = await simulate(targetId, body);
      setResult(r);
      setHistory(h => [r.savedSimulation, ...h]);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to run simulation.");
    } finally {
      setBusy(false);
    }
  }

  const presets = (
    values: number[],
    value: number,
    set: (v: number) => void,
    suffix = ""
  ) => (
    <div className="flex flex-wrap gap-2">
      {values.map(v => (
        <Button
          key={v}
          size="sm"
          variant={value === v ? "default" : "outline"}
          onClick={() => set(v)}
        >
          {v > 0 ? "+" : ""}
          {v}
          {suffix}
        </Button>
      ))}
    </div>
  );

  const current = result?.current;
  const sim = result?.simulated;

  return (
    <div className="space-y-5">
      <Tabs value={mode} onValueChange={setMode}>
        <div className="overflow-x-auto">
          <TabsList className="h-auto min-w-max">
            {modes.map(m => (
              <TabsTrigger
                key={m}
                value={m}
                className="py-2 text-slate-900 font-semibold data-[state=active]:text-black data-[state=active]:font-bold data-[state=inactive]:text-slate-800 hover:text-black"
              >
                {m}
              </TabsTrigger>
            ))}
          </TabsList>
        </div>

        {modes.map(m => (
          <TabsContent key={m} value={m}>
            <div className="grid gap-5 xl:grid-cols-[.75fr_1.25fr]">
              <Section title={m}>
                <p className="mb-4 text-sm text-muted-foreground">
                  Values are loaded from your current Financial Digital Twin.
                </p>

                {m === "Income Change" && (
                  <>
                    {presets([-20, -10, 0, 10, 20], incomePct, setIncomePct, "%")}
                    <label className="mt-5 block text-xs font-bold text-slate-800">
                      Custom percentage
                      <input
                        type="number"
                        value={incomePct}
                        onChange={e => setIncomePct(Number(e.target.value))}
                        className="mt-2 h-10 w-full rounded-md border px-3"
                      />
                    </label>
                  </>
                )}

                {m === "Expense Change" && (
                  <>
                    {presets([5000, 10000, -5000, -10000], expenseDelta, setExpenseDelta)}
                    <label className="mt-5 block text-xs font-bold text-slate-800">
                      Custom monthly change
                      <input
                        type="number"
                        value={expenseDelta}
                        onChange={e => setExpenseDelta(Number(e.target.value))}
                        className="mt-2 h-10 w-full rounded-md border px-3"
                      />
                    </label>
                  </>
                )}

                {m === "Interest Rate Change" && (
                  <label className="text-xs font-bold text-slate-800">
                    Simulated interest rate (%)
                    <input
                      type="number"
                      step="0.1"
                      value={rate}
                      onChange={e => setRate(Number(e.target.value))}
                      className="mt-2 h-10 w-full rounded-md border px-3"
                    />
                  </label>
                )}

                {m === "EMI / Tenure Change" && (
                  <div className="space-y-5">
                    <div>
                      <label className="block text-xs font-bold text-slate-800">
                        Simulated monthly EMI
                        <input
                          type="number"
                          value={emi}
                          onChange={e => setEmi(Number(e.target.value))}
                          className="mt-2 h-10 w-full rounded-md border px-3"
                        />
                      </label>
                    </div>
                    <div>
                      <label className="block text-xs font-bold text-slate-800">
                        Simulated remaining tenure (months)
                        <input
                          type="number"
                          value={tenure}
                          onChange={e => setTenure(Number(e.target.value))}
                          className="mt-2 h-10 w-full rounded-md border px-3"
                        />
                      </label>
                    </div>
                  </div>
                )}

                {m === "New Obligation" && (
                  <label className="block text-xs font-bold text-slate-800">
                    Additional monthly obligation
                    <input
                      type="number"
                      value={obligation}
                      onChange={e => setObligation(Number(e.target.value))}
                      className="mt-2 h-10 w-full rounded-md border px-3"
                    />
                  </label>
                )}

                {m === "Combined Scenario" && (
                  <div className="space-y-4">
                    <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                      <div>
                        <label className="block text-xs font-bold text-slate-800">
                          Monthly Income
                          <input
                            type="number"
                            value={combIncome}
                            onChange={e => setCombIncome(Number(e.target.value))}
                            className="mt-1 h-10 w-full rounded-md border px-3"
                          />
                        </label>
                      </div>
                      <div>
                        <label className="block text-xs font-bold text-slate-800">
                          Monthly Expenses
                          <input
                            type="number"
                            value={combExpenses}
                            onChange={e => setCombExpenses(Number(e.target.value))}
                            className="mt-1 h-10 w-full rounded-md border px-3"
                          />
                        </label>
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-bold text-slate-800">
                        Additional Monthly Obligation
                        <input
                          type="number"
                          value={combObligation}
                          onChange={e => setCombObligation(Number(e.target.value))}
                          className="mt-1 h-10 w-full rounded-md border px-3"
                        />
                      </label>
                    </div>

                    <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                      <div>
                        <label className="block text-xs font-bold text-slate-800">
                          Simulated Monthly EMI
                          <input
                            type="number"
                            value={combEmi}
                            onChange={e => setCombEmi(Number(e.target.value))}
                            className="mt-1 h-10 w-full rounded-md border px-3"
                          />
                        </label>
                      </div>
                      <div>
                        <label className="block text-xs font-bold text-slate-800">
                          Simulated Interest Rate (%)
                          <input
                            type="number"
                            step="0.1"
                            value={combRate}
                            onChange={e => setCombRate(Number(e.target.value))}
                            className="mt-1 h-10 w-full rounded-md border px-3"
                          />
                        </label>
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-bold text-slate-800">
                        Remaining Loan Tenure (months)
                        <input
                          type="number"
                          value={combTenure}
                          onChange={e => setCombTenure(Number(e.target.value))}
                          className="mt-1 h-10 w-full rounded-md border px-3"
                        />
                      </label>
                    </div>
                  </div>
                )}

                <Button disabled={busy} className="mt-6 w-full" onClick={run}>
                  {busy
                    ? "Running simulation..."
                    : manager
                    ? "Run Manager Analysis"
                    : "Run Simulation"}
                </Button>
                {error && <p className="mt-3 text-sm text-destructive">{error}</p>}
              </Section>

              <Section title="Estimated Financial Impact">
                {!result ? (
                  <p className="text-sm text-muted-foreground">
                    Run a scenario to see the current versus simulated state.
                  </p>
                ) : (
                  <>
                    <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
                      <div>
                        <p className="text-xs text-muted-foreground">Income</p>
                        <p className="font-bold">{money(sim.monthlyIncome)}</p>
                      </div>
                      <div>
                        <p className="text-xs text-muted-foreground">Projected Monthly Surplus</p>
                        <p className={cn("font-bold", (sim.metrics?.disposableIncome ?? 0) >= 0 ? "text-emerald-600" : "text-destructive")}>
                          {money(sim.metrics?.disposableIncome ?? sim.metrics?.availableBalance ?? 0)}
                        </p>
                        <p className="text-[10px] text-muted-foreground">
                          Bank Account Balance: {money(sim.metrics?.availableBalance ?? 0)}
                        </p>
                      </div>
                      <FinancialHealthCard label="Stress" value={sim.metrics.financialStress} />
                      <FinancialHealthCard label="Risk" value={sim.metrics.repaymentRisk} />
                    </div>

                    <div className="mt-4">
                      <ComparisonChart current={current.currentEmi} simulated={sim.currentEmi} />
                    </div>

                    <div className="mt-4 overflow-x-auto">
                      <table className="w-full text-left text-sm">
                        <thead>
                          <tr className="border-b">
                            <th className="p-2">Metric</th>
                            <th>Current</th>
                            <th>Simulated</th>
                            <th>Change</th>
                          </tr>
                        </thead>
                        <tbody>
                          {[
                            ["Income", current.monthlyIncome, sim.monthlyIncome],
                            ["Expenses", current.monthlyExpenses, sim.monthlyExpenses],
                            ["Obligations", current.otherObligations, sim.otherObligations],
                            ["EMI", current.currentEmi, sim.currentEmi],
                            [
                              "Disposable Income",
                              current.metrics.disposableIncome,
                              sim.metrics.disposableIncome
                            ]
                          ].map(([k, a, b]) => (
                            <tr className="border-b" key={String(k)}>
                              <td className="p-2 font-semibold">{String(k)}</td>
                              <td>{money(Number(a))}</td>
                              <td>{money(Number(b))}</td>
                              <td>{money(Number(b) - Number(a))}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>

                    <Button className="mt-4" onClick={() => {}}>
                      <Save />Saved automatically to simulation history
                    </Button>
                    <EstimateNote />
                  </>
                )}
              </Section>
            </div>
          </TabsContent>
        ))}
      </Tabs>

      <SimulationHistory
        items={
          history.map((s: any) => ({
            id: s.id,
            name: s.name || s.scenarioType,
            change: s.changeDescription || s.scenarioType,
            income: s.simulatedState?.income || 0,
            expenses: s.simulatedState?.expenses || 0,
            obligations: s.simulatedState?.obligations || 0,
            emi: s.simulatedState?.emi || 0,
            tenure: s.simulatedState?.tenure || 0,
            rate: s.simulatedState?.rate || 0,
            balance: s.simulatedState?.balance || 0,
            stress: s.impact?.financialStress || "—",
            risk: s.impact?.repaymentRisk || "—",
            total: s.estimatedTotalRepayment || 0
          })) as Simulation[]
        }
        onDelete={async id => {
          if (targetId) {
            await deleteSimulation(targetId, id);
            setHistory(h => h.filter(x => x.id !== id));
          }
        }}
      />
    </div>
  );
}
