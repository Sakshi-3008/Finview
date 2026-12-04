# Optimization Service

This directory contains a lightweight **FastAPI** microservice that wraps the **HiGHS** linear programming solver.

## Prerequisites
- Python **3.9+**
- `pip` (Python package manager)

## Setup
```bash
# Create a virtual environment (optional but recommended)
python -m venv .venv
# Activate the environment
# Windows
\.venv\Scripts\activate
# macOS / Linux
source .venv/bin/activate

# Install dependencies
pip install -r requirements.txt
```

## Run the service
```bash
uvicorn main:app --reload --port 8000
```
The service will be available at `http://127.0.0.1:8000`.

### Endpoints
- **GET `/health`** – simple health check, returns `{"status": "ok"}`.
- **POST `/optimize`** – solve a generic linear‑programming model supplied as JSON.

## Example request
```json
{
  "objective": "MAX",
  "variables": ["Cash", "TBill"],
  "coefficients": [6.0, 6.85],
  "constraints": [
    {
      "coefficients": [1, 1],
      "operator": "<=",
      "rhs": 1000
    }
  ],
  "lower_bounds": [0, 0],
  "upper_bounds": [700, 600]
}
```
You can test it with `curl`:
```bash
curl -X POST http://127.0.0.1:8000/optimize \
     -H "Content-Type: application/json" \
     -d @test_model.json
```
The service will return a JSON response containing the optimisation status, objective value, variable values, solver time, and constraint slacks.

## Test model
A ready‑to‑use example model is provided in **`test_model.json`**.

---
*This microservice is deliberately isolated from the existing React/Spring Boot codebase. It can later be called from the Java services when needed.*
