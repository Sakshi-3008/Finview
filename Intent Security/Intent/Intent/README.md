# Intent Security Service --- Backend Specification

## 1. Purpose

Build a simple **B2B Intent Security backend service for banks**.

This is **not a banking application**, payment processor, core-banking
system, or authentication service. A bank/payment system sends an
already-authenticated payment and the available pre-payment evidence to
this service.

The service analyzes whether the **authenticated financial decision
shows evidence consistent with manipulation / Authorized Push Payment
(APP) fraud** and returns:

-   Intent Risk score
-   Risk level
-   Evidence/reasons
-   Recommended intervention when additional evidence is needed
-   Final recommended action
-   Explainable assessment

The bank remains responsible for authentication, payment execution,
blocking/holding funds, and the final operational decision.

------------------------------------------------------------------------

## 2. Technology

Use:

-   **Node.js**
-   **Express.js**
-   **MongoDB**
-   REST APIs
-   JSON request/response format
-   Environment variables for configuration/secrets

Keep the code modular, readable, and easy to demonstrate. Do not add
unnecessary microservices, queues, distributed infrastructure, or
complex frameworks.

The frontend will be a separate HTML/CSS/JavaScript application
consuming these APIs.

------------------------------------------------------------------------

## 3. Core Principle

The service does **not** claim to read psychological intent.

`Intent Risk` means:

> An estimate of how strongly the observable evidence surrounding an
> authenticated financial decision is consistent with manipulation or
> APP-scam circumstances.

The primary flow is:

``` text
Authenticated Payment
        ↓
Validate Input
        ↓
Build Features
        ↓
Statistical Deviation Analysis
        ↓
ML Risk Prediction
        ↓
Context / Recipient / Relationship Evidence
        ↓
Initial Intent Risk
        ↓
 ┌───────────────┬───────────────────┬──────────────┐
 │ LOW           │ UNCERTAIN         │ HIGH         │
 │ Proceed       │ Intervention      │ Hold/Review  │
 └───────────────┴─────────┬─────────┴──────────────┘
                           ↓
                  Customer Response
                           ↓
                      New Evidence
                           ↓
                  Re-evaluate Risk
                           ↓
                 Final Recommendation
                           ↓
                  Explanation + Audit
```

------------------------------------------------------------------------

## 4. Keep the Analytical Design Simple

Use the following final approach.

  -----------------------------------------------------------------------
  Area                                Approach
  ----------------------------------- -----------------------------------
  Customer baseline                   Median, MAD, percentiles

  Transaction deviation               Robust personalized deviation

  Behaviour deviation                 Personalized statistical deviation

  Main learned risk model             XGBoost classifier

  Baseline model for evaluation       Logistic Regression

  Recipient intelligence              Derived recipient features

  Relationship intelligence           Derived/rule-based features

  Network intelligence                Basic graph/network-derived
                                      features; no GNN

  Manipulation context                Explicit scam/context indicators

  Risk fusion                         Simple calibrated hybrid score

  Uncertainty                         Configurable middle-risk band +
                                      evidence sufficiency

  Intervention                        Rule-based targeted intervention

  Sequential update                   Add intervention response as new
                                      evidence and re-evaluate

  Explainability                      Feature contributions + statistical
                                      deviations + triggered rules

  Learning                            Store confirmed outcomes; retrain
                                      offline only
  -----------------------------------------------------------------------

Do **not** introduce additional ML models unless genuinely required.

------------------------------------------------------------------------

## 5. Evidence Groups

Every assessment should organize evidence into these groups.

### A. Sender / Historical

Examples:

-   historical median transaction amount
-   amount percentile
-   amount deviation from personal baseline
-   normal transaction frequency
-   typical transaction times
-   typical balance-transfer behaviour

### B. Current Transaction

Examples:

-   amount
-   available balance ratio
-   new beneficiary
-   transaction velocity
-   amount escalation
-   repeated transfers
-   transaction time deviation

### C. Behaviour

Only use non-secret metadata.

Examples:

-   confirmation duration
-   repeated review
-   corrections
-   amount changes
-   cancellation/re-entry
-   session duration deviation

Never collect or store:

-   passwords
-   PINs
-   OTPs
-   CVVs
-   raw secret keystrokes

Behavioural deviation is supporting evidence, **not proof of
manipulation**.

### D. Beneficiary / Relationship / Network

Examples:

-   first-time beneficiary
-   sender-beneficiary relationship age
-   previous payment count
-   beneficiary unique sender count
-   beneficiary new-sender ratio
-   incoming velocity
-   outgoing velocity
-   rapid onward movement
-   fan-in/fan-out
-   known-risk-account connections

Do not implement a GNN for the initial version.

### E. Manipulation Context

Supported indicators:

``` text
authorityImpersonation
safeAccount
externalInstruction
urgency
secrecy
investmentPromise
remoteInstruction
invoiceRedirection
emergencyStory
otherManipulationIndicator
```

Context indicators are evidence, not automatic proof of fraud.

------------------------------------------------------------------------

## 6. Core Derived Features

Implement a clean feature builder.

Suggested initial feature set:

``` text
amountDeviation
amountPercentile
balanceTransferRatio
newBeneficiary
transactionVelocity
amountEscalation
timeDeviation

confirmationTimeDeviation
correctionDeviation
sessionDurationDeviation

relationshipAge
previousBeneficiaryPayments

beneficiaryIncomingVelocity
beneficiaryOutgoingVelocity
beneficiaryNewSenderRatio
beneficiaryUniqueSenders
beneficiaryNetworkRisk

authorityImpersonation
safeAccount
externalInstruction
urgency
secrecy
investmentPromise
remoteInstruction
invoiceRedirection
emergencyStory
```

Do not invent unavailable values. Missing evidence should be represented
as missing/unavailable and handled explicitly.

------------------------------------------------------------------------

## 7. Statistical Baseline

Maintain a historical profile per customer.

Use robust statistics because financial histories naturally contain
legitimate outliers.

Store/calculable values such as:

``` text
medianAmount
madAmount
p25Amount
p75Amount
p95Amount
medianConfirmationTime
madConfirmationTime
typicalTransactionsPerDay
typicalTransactionHours
```

For continuous variables, use robust deviation where appropriate:

``` text
robustDeviation = abs(currentValue - median) / (MAD + epsilon)
```

Normalize/cap derived deviation values before risk fusion.

Do not use universal rules such as:

``` text
amount > 50000 => fraud
```

The same transaction amount can be normal for one customer and abnormal
for another.

------------------------------------------------------------------------

## 8. Main ML Risk Model

Use **XGBoost** as the main classifier for structured/tabular evidence.

The model should consume the engineered features and return a
probability-like scam-risk output:

``` text
mlRisk: 0.0 - 1.0
```

For academic evaluation, maintain **Logistic Regression** as a simple
comparison baseline.

The production API should expose the model through a clean
adapter/service so the Node.js application does not depend on model
internals.

If the XGBoost model is not available during early development, provide
a clearly labelled development/mock adapter. Do not present mock scores
as trained-model results.

------------------------------------------------------------------------

## 9. Intent Risk Fusion

Combine:

``` text
ML risk
+ personalized statistical evidence
+ explicit context/rule evidence
```

into:

``` text
intentRisk: 0 - 100
```

Keep fusion transparent and configurable.

Do not hard-code arbitrary weights and claim they are scientifically
optimal. Initial development weights may be configuration values; final
weights and thresholds should be selected/calibrated using validation
data.

Return the component scores alongside the final score for
explainability.

Example internal structure:

``` json
{
  "intentRisk": 68,
  "components": {
    "mlRisk": 0.71,
    "statisticalRisk": 62,
    "contextRisk": 70
  }
}
```

------------------------------------------------------------------------

## 10. Decision States

Use four public recommendation states:

``` text
PROCEED
VERIFY
HOLD
HUMAN_REVIEW
```

Also support an internal assessment state:

``` text
NEEDS_VERIFICATION
```

Risk thresholds must be stored in configuration and later calibrated
using validation data.

Conceptually:

``` text
LOW       → PROCEED
UNCERTAIN → NEEDS_VERIFICATION
HIGH      → HOLD or HUMAN_REVIEW
```

Do not initially hard-code a statement such as `risk >= 70 means fraud`.

The score represents risk, not confirmed fraud.

------------------------------------------------------------------------

## 11. Evidence Sufficiency

Before selecting an intervention, determine whether enough evidence
exists.

Track which evidence groups are available:

``` text
sender
transaction
behaviour
beneficiary
network
context
```

Missing optional evidence should not cause the request to fail.

Return an `evidenceSufficiency` value such as:

``` text
HIGH
MEDIUM
LOW
```

This is an operational indicator, not a second ML model.

------------------------------------------------------------------------

## 12. Intervention Engine

The intervention engine is **rule-based**.

Its purpose is to obtain useful additional evidence when the initial
assessment is uncertain.

Supported intervention types:

``` text
NONE
CONTEXTUAL_QUESTION
ADDITIONAL_CONFIRMATION
COOLING_PERIOD_RECOMMENDATION
HOLD_RECOMMENDATION
HUMAN_REVIEW
```

Prefer the least disruptive intervention justified by the available
evidence.

Example mappings:

``` text
authority/impersonation evidence
    → authority verification question

safe-account evidence
    → safe-account verification question

investment evidence
    → investment-context question

new beneficiary + urgency/external instruction
    → external-instruction question

uncertain evidence without a dominant pattern
    → general scam-context verification
```

Questions must be stored as templates/configuration, not scattered
through controller code.

------------------------------------------------------------------------

## 13. Example Intervention Questions

### Authority / Impersonation

``` text
Has anyone claiming to represent your bank, police, government,
or another organization asked you to make this payment?
```

### Safe Account

``` text
Has anyone told you that your current account or money is unsafe
and that you need to transfer it to another account?
```

### External Instruction

``` text
Is another person currently instructing or guiding you to make
this payment?
```

### Investment

``` text
Are you making this payment because someone or a platform recently
promised you an investment opportunity or financial return?
```

These questions are contextual evidence acquisition, not ground truth.

A `NO` response does not automatically prove legitimacy, and a `YES`
response does not by itself prove fraud.

------------------------------------------------------------------------

## 14. Sequential Risk Update

This is a core feature.

Initial assessment:

``` text
Evidence0 → Risk0
```

If verification is required:

``` text
Risk0
  ↓
Targeted Intervention
  ↓
Customer Response
  ↓
New Evidence
  ↓
Evidence1
  ↓
Risk1
```

Preserve both scores:

``` text
initialRisk
updatedRisk
```

Risk must be able to **increase or decrease**.

Never overwrite the initial assessment.

Store what intervention was shown, the response, which new indicators
were derived, and why the risk changed.

------------------------------------------------------------------------

## 15. Explainability

Every assessment should return human-readable reasons.

Example:

``` json
{
  "intentRisk": 86,
  "recommendation": "HUMAN_REVIEW",
  "reasons": [
    {
      "group": "TRANSACTION",
      "code": "HIGH_AMOUNT_DEVIATION",
      "message": "Payment amount is significantly above the customer's historical baseline."
    },
    {
      "group": "RELATIONSHIP",
      "code": "FIRST_TIME_BENEFICIARY",
      "message": "This is the customer's first observed payment to this beneficiary."
    },
    {
      "group": "CONTEXT",
      "code": "EXTERNAL_INSTRUCTION",
      "message": "The customer indicated that another person instructed them to make the payment."
    }
  ]
}
```

Avoid explanations such as:

``` text
AI thinks this is fraud.
```

Explain the observable evidence.

------------------------------------------------------------------------

## 16. Main API Endpoints

### Health

``` http
GET /api/health
```

### Create Initial Intent Assessment

``` http
POST /api/v1/intent/evaluate
```

Responsibilities:

1.  validate request
2.  retrieve/build customer baseline
3.  engineer features
4.  calculate statistical deviations
5.  run ML model
6.  evaluate recipient/relationship/context rules
7.  calculate initial Intent Risk
8.  determine evidence sufficiency
9.  select recommendation/intervention
10. create explanation
11. store assessment
12. return response

### Submit Intervention Response

``` http
POST /api/v1/intent/:assessmentId/response
```

Responsibilities:

1.  retrieve original assessment
2.  validate expected intervention
3.  store customer response
4.  convert response into explicit new evidence
5.  rebuild relevant features
6.  re-evaluate risk
7.  store updated risk
8.  determine final recommendation
9.  return updated explanation

### Get Assessment

``` http
GET /api/v1/intent/:assessmentId
```

### List Assessments

``` http
GET /api/v1/intent
```

Support basic filters:

``` text
riskLevel
recommendation
status
customerId
date range
```

### Submit Final Outcome / Feedback

``` http
POST /api/v1/intent/:assessmentId/outcome
```

Example outcomes:

``` text
CONFIRMED_SCAM
CONFIRMED_LEGITIMATE
CUSTOMER_CANCELLED
FALSE_ALERT
UNKNOWN
```

Feedback is stored for evaluation/offline training. **Do not
automatically retrain the live model from individual feedback.**

------------------------------------------------------------------------

## 17. Example Initial Request

``` json
{
  "transactionId": "TXN-10001",
  "customerId": "CUST-501",
  "timestamp": "2026-09-21T14:30:00Z",
  "transaction": {
    "amount": 120000,
    "currency": "INR",
    "availableBalance": 145000,
    "beneficiaryId": "BEN-9001"
  },
  "behaviour": {
    "confirmationTimeSeconds": 31,
    "correctionCount": 2,
    "sessionDurationSeconds": 145
  },
  "context": {
    "authorityImpersonation": false,
    "safeAccount": false,
    "externalInstruction": false,
    "urgency": false,
    "secrecy": false,
    "investmentPromise": false,
    "remoteInstruction": false,
    "invoiceRedirection": false,
    "emergencyStory": false
  }
}
```

In a real integration, do not trust client-supplied derived risk
features when they can be calculated from authoritative bank/history
data.

------------------------------------------------------------------------

## 18. Example Initial Response

``` json
{
  "assessmentId": "IAS-20260921-001",
  "transactionId": "TXN-10001",
  "assessmentStatus": "NEEDS_VERIFICATION",
  "intentRisk": 58,
  "riskLevel": "MEDIUM",
  "evidenceSufficiency": "MEDIUM",
  "recommendation": "VERIFY",
  "reasons": [
    {
      "group": "TRANSACTION",
      "code": "HIGH_AMOUNT_DEVIATION",
      "message": "The payment amount is significantly above the customer's historical baseline."
    },
    {
      "group": "RELATIONSHIP",
      "code": "FIRST_TIME_BENEFICIARY",
      "message": "This is the first observed payment to this beneficiary."
    },
    {
      "group": "TRANSACTION",
      "code": "HIGH_BALANCE_RATIO",
      "message": "The payment represents a large portion of the available balance."
    }
  ],
  "intervention": {
    "required": true,
    "type": "CONTEXTUAL_QUESTION",
    "code": "EXTERNAL_INSTRUCTION_CHECK",
    "question": "Is another person currently instructing or guiding you to make this payment?"
  }
}
```

Values above are examples for API shape only; they are not fixed
production thresholds or model outputs.

------------------------------------------------------------------------

## 19. Example Intervention Response Request

``` json
{
  "interventionCode": "EXTERNAL_INSTRUCTION_CHECK",
  "answer": "YES"
}
```

The backend may derive:

``` text
externalInstruction = true
```

and re-evaluate the assessment.

------------------------------------------------------------------------

## 20. Example Updated Response

``` json
{
  "assessmentId": "IAS-20260921-001",
  "assessmentStatus": "COMPLETED",
  "initialRisk": 58,
  "updatedRisk": 84,
  "riskLevel": "HIGH",
  "recommendation": "HUMAN_REVIEW",
  "riskChangeReasons": [
    "Customer indicated that another person is directing the payment."
  ],
  "reasons": [
    {
      "group": "TRANSACTION",
      "code": "HIGH_AMOUNT_DEVIATION",
      "message": "The payment amount is significantly above the customer's historical baseline."
    },
    {
      "group": "RELATIONSHIP",
      "code": "FIRST_TIME_BENEFICIARY",
      "message": "This is the first observed payment to this beneficiary."
    },
    {
      "group": "CONTEXT",
      "code": "EXTERNAL_INSTRUCTION",
      "message": "The customer indicated that another person is instructing or guiding the payment."
    }
  ]
}
```

Again, the numerical values are illustrative.

------------------------------------------------------------------------

## 21. Suggested MongoDB Collections

Keep the schema small.

### `customers`

``` text
customerId
createdAt
```

### `customer_profiles`

``` text
customerId
statisticalBaseline
lastCalculatedAt
```

### `transactions`

``` text
transactionId
customerId
beneficiaryId
amount
currency
timestamp
availableBalance
```

### `beneficiaries`

``` text
beneficiaryId
aggregateStatistics
riskMetadata
updatedAt
```

### `assessments`

Store:

``` text
assessmentId
transactionId
customerId
featuresUsed
availableEvidenceGroups
initialRisk
updatedRisk
riskLevel
recommendation
reasons
intervention
interventionResponse
modelVersion
ruleVersion
createdAt
updatedAt
```

### `outcomes`

``` text
assessmentId
transactionId
outcome
reportedAt
notes
```

Avoid storing duplicate sensitive data when an identifier/reference is
sufficient.

------------------------------------------------------------------------

## 22. Suggested Node.js Structure

``` text
src/
│
├── app.js
├── server.js
│
├── config/
│   ├── env.js
│   ├── risk.config.js
│   └── intervention.config.js
│
├── routes/
│   ├── intent.routes.js
│   └── health.routes.js
│
├── controllers/
│   └── intent.controller.js
│
├── services/
│   ├── assessment.service.js
│   ├── feature.service.js
│   ├── baseline.service.js
│   ├── model.service.js
│   ├── risk.service.js
│   ├── intervention.service.js
│   ├── explanation.service.js
│   └── outcome.service.js
│
├── models/
│   ├── Customer.js
│   ├── CustomerProfile.js
│   ├── Transaction.js
│   ├── Beneficiary.js
│   ├── Assessment.js
│   └── Outcome.js
│
├── rules/
│   ├── context.rules.js
│   ├── recipient.rules.js
│   └── intervention.rules.js
│
├── adapters/
│   └── riskModel.adapter.js
│
├── middleware/
│   ├── error.middleware.js
│   ├── auth.middleware.js
│   └── validation.middleware.js
│
├── utils/
│   ├── statistics.js
│   ├── normalize.js
│   └── logger.js
│
└── tests/
```

Keep controllers thin. Business logic belongs in services.

------------------------------------------------------------------------

## 23. Security Requirements

Because this is designed as a bank-facing service:

-   authenticate API clients
-   validate every request
-   use HTTPS in deployed environments
-   keep secrets in environment variables
-   never log passwords, OTPs, PINs, CVVs, access tokens, or full
    sensitive payloads
-   minimize stored customer data
-   use pseudonymous/internal customer IDs where possible
-   sanitize errors returned to clients
-   rate-limit APIs
-   keep assessment/audit records
-   record model/rule versions used for every decision
-   do not expose internal thresholds/weights unnecessarily through
    public API responses

For the academic prototype, implement reasonable equivalents without
overengineering enterprise infrastructure.

------------------------------------------------------------------------

## 24. Data Leakage Rule

For a pre-payment assessment, prediction features must only use
information available at or before the decision time.

Conceptually:

``` text
feature.timestamp <= assessment.timestamp
```

Do not use:

-   future transactions
-   later scam complaints
-   investigation results
-   reimbursement outcomes
-   final fraud labels

as pre-payment prediction features.

Those belong to evaluation/ground truth.

------------------------------------------------------------------------

## 25. Outcome Labels

Do not force every historical transaction into only `fraud` or
`legitimate`.

Support:

``` text
CONFIRMED_SCAM
PROBABLE_SCAM
CUSTOMER_REPORTED_SCAM
CONFIRMED_LEGITIMATE
CIVIL_OR_PAYMENT_DISPUTE
UNKNOWN
```

The API-facing simplified outcome list may be smaller, but the data
model should not assume that every case has perfect ground truth.

------------------------------------------------------------------------

## 26. Auditability

For every assessment, preserve:

``` text
assessmentId
timestamp
input/evidence references
derived features
initial risk
updated risk
risk components
triggered rules
intervention selected
customer response
recommendation
explanation
model version
rule/config version
final outcome when available
```

The goal is to reconstruct **why** a recommendation was produced.

------------------------------------------------------------------------

## 27. Development Dataset / Simulator

Because direct bank data may not be available, create a simple
seed/simulation dataset containing both APP scams and legitimate
behaviour.

Include legitimate unusual transactions such as:

-   house/property payment
-   medical emergency
-   college fees
-   wedding expense
-   vehicle purchase
-   investment
-   tax payment
-   first overseas/large transfer
-   new business supplier

Include scam scenarios such as:

-   bank impersonation
-   safe-account scam
-   investment scam
-   romance scam
-   purchase scam
-   invoice redirection
-   emergency/family impersonation

The dataset must not teach the system that:

``` text
unusual = scam
```

Include:

``` text
normal-looking legitimate
unusual legitimate
normal-looking manipulated
unusual manipulated
```

This is important for meaningful evaluation.

------------------------------------------------------------------------

## 28. Evaluation

At minimum report:

``` text
Precision
Recall
F1 Score
PR-AUC
False Positive Rate
```

Also separately evaluate:

``` text
unusual-but-legitimate cases
normal-looking manipulated cases
```

Compare:

``` text
Logistic Regression baseline
vs
XGBoost main model
```

For the sequential intervention research, also compare:

``` text
Initial assessment performance
vs
Assessment after additional contextual evidence
```

Measure how many legitimate payments receive unnecessary interventions.

Do not judge the project only by raw accuracy because fraud datasets may
be highly imbalanced.

------------------------------------------------------------------------

## 29. Error Handling

Use consistent errors.

Example:

``` json
{
  "error": {
    "code": "INVALID_REQUEST",
    "message": "transaction.amount must be a positive number"
  }
}
```

Suggested status codes:

``` text
200 successful request
201 assessment created
400 invalid request
401 unauthenticated
403 unauthorized
404 assessment not found
409 invalid assessment state
429 rate limit
500 internal error
```

Never leak stack traces in production responses.

------------------------------------------------------------------------

## 30. Important Implementation Rules

1.  **Keep it simple.**
2.  Do not build a core banking system.
3.  Do not execute payments.
4.  Do not automatically block customer accounts.
5.  Do not claim to know the customer's true psychological intent.
6.  Treat behaviour/context as evidence, not proof.
7.  Do not collect authentication secrets.
8.  Do not add a GNN initially.
9.  Do not add multiple unnecessary ML models.
10. Do not retrain the production model after every transaction.
11. Preserve initial and updated risk separately.
12. Risk must be capable of increasing or decreasing after intervention.
13. Keep thresholds and fusion weights configurable.
14. Keep rule/intervention definitions configurable.
15. Every recommendation must have an explanation.
16. Missing optional evidence must be handled gracefully.
17. The bank makes the final operational decision.
18. Prefer deterministic, testable backend logic around the ML
    component.

------------------------------------------------------------------------

## 31. MVP Completion Criteria

The backend MVP is complete when it can:

-   accept a bank transaction assessment request
-   retrieve/use customer historical profile
-   derive statistical deviation features
-   derive transaction, behaviour, beneficiary and relationship features
-   consume available context indicators
-   run the main risk-model adapter
-   calculate an initial Intent Risk
-   produce evidence/reasons
-   classify the assessment into low/uncertain/high risk
-   recommend a targeted intervention for uncertain cases
-   accept the customer's intervention response
-   derive new evidence from that response
-   re-evaluate Intent Risk
-   preserve initial and updated risk
-   return an explainable final recommendation
-   store the full assessment/audit trail
-   accept a later outcome for offline evaluation
-   expose assessment/history endpoints for the frontend

------------------------------------------------------------------------

## 32. Development Priority

Implement in this order:

``` text
1. Express project + MongoDB connection
2. Schemas/models
3. Request validation
4. Feature builder
5. Statistical baseline/deviation utilities
6. Risk-model adapter
7. Hybrid risk service
8. Explanation service
9. Intervention rules
10. Initial assessment endpoint
11. Intervention-response / sequential update endpoint
12. History/detail endpoints
13. Outcome feedback endpoint
14. Seed/simulation data
15. Tests
16. Frontend integration
```

------------------------------------------------------------------------

## 33. Final Product Behaviour

The final backend should behave conceptually like this:

``` text
BANK
 │
 │ Authenticated transaction + permitted evidence
 ▼
INTENT SECURITY SERVICE
 │
 ├─ What is unusual for this customer?
 ├─ What is unusual about this transaction?
 ├─ What do we know about the beneficiary/relationship?
 ├─ Is behaviour unusually different?
 ├─ Is manipulation context available?
 │
 ▼
INITIAL INTENT RISK
 │
 ├─ Low → Recommend PROCEED
 │
 ├─ Uncertain → Request targeted verification
 │                 │
 │                 ▼
 │           Customer response
 │                 │
 │                 ▼
 │           UPDATED INTENT RISK
 │
 └─ High → Recommend HOLD / HUMAN_REVIEW
                  │
                  ▼
        Explanation + Audit Trail
                  │
                  ▼
                BANK
```

The central development principle is:

> **Do not build another generic fraud detector. Build a simple
> bank-facing service that evaluates manipulation-related intent risk,
> handles uncertainty through targeted evidence acquisition, updates the
> assessment sequentially, and returns an explainable recommendation.**
