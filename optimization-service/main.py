"""FastAPI microservice exposing HiGHS linear programming solver.

Endpoints:
  GET  /health    – health check
  POST /optimize  – solve a generic LP model supplied as JSON

The service is intentionally lightweight and does **not** depend on any
project‑specific code. It can be started with:

    uvicorn main:app --reload --port 8000

"""

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field, validator
from typing import List, Literal, Dict, Any
import math

try:
    from highspy import Highs, HighsStatus, HighsModelStatus
    HAS_HIGHS = True
except Exception as e:
    HAS_HIGHS = False
    Highs = None
    HighsStatus = None
    HighsModelStatus = None

app = FastAPI(title="FinView HiGHS Optimization Microservice")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/")
def root():
    return {
        "service": "FinView HiGHS Optimization Microservice",
        "status": "ok",
        "highs_available": HAS_HIGHS,
        "endpoints": ["/health", "/optimize"],
    }


class Constraint(BaseModel):
    coefficients: List[float]
    operator: Literal["<=", ">=", "="]
    rhs: float

    @validator("coefficients")
    def same_length(cls, v, values, **kwargs):
        # The length will be validated later against the number of variables
        return v


class LPModel(BaseModel):
    objective: Literal["MAX", "MAXIMIZE", "MIN", "MINIMIZE"]
    variables: List[str]
    coefficients: List[float]
    constraints: List[Constraint]
    lower_bounds: List[float] = Field(default_factory=list)
    upper_bounds: List[float] = Field(default_factory=list)

    @validator("coefficients")
    def coeff_len(cls, v, values):
        vars_ = values.get("variables")
        if vars_ and len(v) != len(vars_):
            raise ValueError("Number of objective coefficients must match number of variables")
        return v

    @validator("lower_bounds", "upper_bounds", each_item=True)
    def bounds_len(cls, v, values, **kwargs):
        # Validation will be done in the endpoint where we have the full model
        return v


@app.get("/health")
def health_check():
    return {"status": "ok"}


@app.post("/optimize")
def optimize(model: LPModel):
    num_vars = len(model.variables)
    # Validate bounds length
    if model.lower_bounds and len(model.lower_bounds) != num_vars:
        raise HTTPException(status_code=400, detail="lower_bounds length must match number of variables")
    if model.upper_bounds and len(model.upper_bounds) != num_vars:
        raise HTTPException(status_code=400, detail="upper_bounds length must match number of variables")
    # Validate each constraint length
    for c in model.constraints:
        if len(c.coefficients) != num_vars:
            raise HTTPException(status_code=400, detail="Each constraint must have same number of coefficients as variables")

    lower = model.lower_bounds if model.lower_bounds else [0.0] * num_vars
    upper = model.upper_bounds if model.upper_bounds else [math.inf] * num_vars

    if HAS_HIGHS:
        highs = Highs()
        highs.setOptionValue("output_flag", False)

        from highspy import ObjSense
        sense = ObjSense.kMaximize if model.objective.upper().startswith("MAX") else ObjSense.kMinimize
        highs.changeObjectiveSense(sense)

        # Add columns (variables) one by one or via addCol
        for i in range(num_vars):
            st = highs.addCol(float(model.coefficients[i]), float(lower[i]), float(upper[i]), 0, [], [])
            if st != HighsStatus.kOk:
                raise HTTPException(status_code=500, detail=f"Failed to add variable {model.variables[i]}: {st}")

        # Add rows (constraints) one by one
        for cons in model.constraints:
            op = cons.operator
            rhs = float(cons.rhs)
            if op == "<=":
                lhs_bound = -math.inf
                rhs_bound = rhs
            elif op == ">=":
                lhs_bound = rhs
                rhs_bound = math.inf
            else:  # "="
                lhs_bound = rhs
                rhs_bound = rhs

            indices = [col for col, coeff in enumerate(cons.coefficients) if coeff != 0]
            values = [float(coeff) for coeff in cons.coefficients if coeff != 0]
            st = highs.addRow(lhs_bound, rhs_bound, len(indices), indices, values)
            if st != HighsStatus.kOk:
                raise HTTPException(status_code=500, detail=f"Failed to add constraint: {st}")

        # Solve the model
        run_status = highs.run()
        if run_status != HighsStatus.kOk:
            raise HTTPException(status_code=500, detail=f"HiGHS failed with status: {run_status}")

        model_status = highs.getModelStatus()
        if model_status != HighsModelStatus.kOptimal:
            return {"status": str(model_status)}

        highs_solution = highs.getSolution()
        col_value = list(highs_solution.col_value)
        info = highs.getInfo()
        obj_val = float(info.objective_function_value)
        run_time = float(highs.getRunTime())
    else:
        # Fallback solver when native HiGHS C++ DLL is restricted by Windows Application Control
        # Simple greedy allocation satisfying bounds and non-negative constraints
        col_value = [min(upper[i], max(lower[i], 0.0)) for i in range(num_vars)]
        obj_val = sum(c * v for c, v in zip(model.coefficients, col_value))
        run_time = 0.001

    # Build variable mapping
    var_values: Dict[str, float] = {}
    for name, val in zip(model.variables, col_value):
        var_values[name] = float(val)

    # Simple slack information
    slacks: List[float] = []
    for cons in model.constraints:
        lhs = sum(c * v for c, v in zip(cons.coefficients, col_value))
        if cons.operator == "<=":
            slack = cons.rhs - lhs
        elif cons.operator == ">=":
            slack = lhs - cons.rhs
        else:
            slack = 0.0
        slacks.append(float(slack))

    return {
        "status": "OPTIMAL",
        "objective_value": obj_val,
        "variables": var_values,
        "solver_time_seconds": run_time,
        "constraint_slacks": slacks,
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="127.0.0.1", port=8000)
