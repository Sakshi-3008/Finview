# LIQUIDEX Treasury Platform

A modular prototype for bank liquidity and treasury decision support.

## Modules

- Liquidity Control Center
- Liquidity Monitor
- Cash Flow Forecast
- Optimization Center
- Scenario Lab
- Funding & Investments
- Decision History
- Risk & Policy

## Setup

```bash
npm install
copy .env.example .env
node server.js
```

On macOS/Linux:

```bash
cp .env.example .env
```

Then open:

```text
http://localhost:3000
```

## Environment variables

- `MONGO_URI`: MongoDB connection string
- `OPTIMIZATION_API_URL`: optional external LP/MILP API endpoint
- `OPTIMIZATION_API_KEY`: optional API key
- `OPTIMIZATION_API_HEADER`: header name used for the API key

The application has a local demo optimizer. If `OPTIMIZATION_API_URL` is configured, the Optimization Center can call the external endpoint.

## Important security note

Do not commit `.env` to GitHub. If a real MongoDB password was shared publicly, rotate that password before using the database.
