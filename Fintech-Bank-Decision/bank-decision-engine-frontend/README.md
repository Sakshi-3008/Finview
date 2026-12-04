# FinDecision - Dynamic Cross-Border Dashboard

This version keeps the dashboard/sidebar design from the original
CrossBorderDashboard and removes the hard-coded route/market values.

## Files

src/
- App.jsx
- App.css
- CrossBorderDashboard.jsx
- CrossBorderDashboard.css
- main.jsx

## Run

npm install
npm run dev

## Backend

The React frontend expects Spring Boot at:

http://localhost:8080

POST:
http://localhost:8080/api/cross-border/optimize

Request:

{
  "amount": 100000,
  "fromCurrency": "INR",
  "toCurrency": "USD",
  "country": "United States",
  "purpose": "Business Payment"
}

GET:
http://localhost:8080/api/cross-border/market

Expected optimize response:

{
  "route": "Route B",
  "bank": "Example Bank",
  "correspondent": "Example Correspondent",
  "exchangeRate": 83.72,
  "fee": 480,
  "feeCurrency": "INR",
  "recipientAmount": 1187.95,
  "recipientCurrency": "USD",
  "settlement": "1 Day",
  "risk": "Low",
  "score": 91.6,
  "routes": [
    {
      "route": "Route A",
      "bank": "Bank A",
      "correspondent": "Bank X",
      "fxRate": 83.80,
      "fee": 700,
      "feeCurrency": "INR",
      "settlement": "2 Days",
      "risk": "Low",
      "score": 84.2,
      "recommended": false
    }
  ]
}

Expected market response:

{
  "exchangeRate": 83.72,
  "changePercent": 0.18,
  "networkStatus": "Operational",
  "availableRoutes": 5,
  "averageFee": 620,
  "averageFeeCurrency": "INR"
}
