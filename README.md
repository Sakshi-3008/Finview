# FINVIEW — Financial Decision Intelligence Platform
### Master Technical Documentation, System Architecture, & Verification Report

---

## 1. Project Overview

**FINVIEW** is an institutional financial intelligence and decision execution platform that unifies four previously disparate enterprise fintech engines into a single multi-tenant institutional portal.

Served by a unified Spring Boot 3.5.5 server (`:8080`) backed by MongoDB Atlas persistence and an integrated React 19 + Vite frontend SPA, FINVIEW provides real-time fraud intervention, institutional liquidity optimization, customer financial digital twins with loan restructuring simulations, and greedy correspondent corridor cross-border routing.

---

## 2. Problem Statement

Financial institutions routinely operate fragmented legacy systems:
1. **Siloed Liquidity & Treasury**: Branch liquidity, cash reserves, and regulatory buffers are evaluated independently of real-time transactional risks.
2. **Authorized Push Payment (APP) Fraud Manipulation**: Traditional anti-fraud systems flag velocity or destination risk but fail to recognize social engineering manipulation or enforce real-time psychological interventions.
3. **Impersonal Debt Recovery**: Stressed retail loan customers face rigid collections, causing defaults rather than personalized restructuring options.
4. **Sub-Optimal Cross-Border Payouts**: Foreign exchange transactions are routed through fixed correspondent networks, incurring inflated FX markups and hidden fees.
5. **Lack of Institutional Boundary Isolation**: Multi-bank groups require strict tenant isolation with explainable human-in-the-loop (HITL) approval workflows.

---

## 3. Project Objectives

- **Unified Intelligence**: Aggregate cross-functional signals (Liquidity, Fraud, Loan Twins, FX Settlement) under a single institutional portal.
- **Strict Multi-Tenant Bank Isolation**: Ensure complete isolation between institutions (`BANK-A`, `BANK-B`, etc.) via signed 256-bit JWTs and institutional bank context assertions.
- **Explainable Human-In-The-Loop (HITL) Approvals**: Implement mandatory audit-logged decision workflows (`APPROVE`, `REJECT`, `MODIFY`) for high-impact recommendations.
- **Linear Programming & Optimization Integration**: Provide mathematical linear programming optimization with dynamic bounds and constraint satisfaction.
- **Real-Time Contextual Interventions**: Mitigate APP scam victim manipulation via dynamic cooling periods and friction dialogues.

---

## 4. Key Features

### 4.1 Liquidity Optimization (`com.liquidex`)
- Branch cash reserve monitoring across institutional branch networks (`Mumbai`, `Delhi`, `Pune`, `Bengaluru`, `Chennai`).
- Regulatory liquidity constraint enforcement (e.g., minimum reserves, inter-branch transfer buffers).
- Educational Simplex demo model solver with step-by-step tableau inspection.
- Microservice integration with the HiGHS Linear Programming optimization service (`:8000`).

### 4.2 Intent Security (`com.intentsecurity`)
- Real-time APP fraud assessment fusing behavioural telemetry, context signals, and XGBoost machine learning inference via native ONNX Runtime.
- Four-level risk classification (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`).
- Contextual intervention dialogue triggers (cooling-off periods, cognitive friction questionnaires, dual-approval hold).

### 4.3 Financial Digital Twin (`com.fdi.banking`)
- Dynamic financial twin profiles modeling customer income streams, fixed outlays, and discretionary cash flows.
- Interactive debt negotiation engine enabling structured repayment proposals between borrowers and credit managers.
- Loan stress simulations evaluating interest rate hikes, tenure extensions, and principal haircuts.

### 4.4 Cross-Border Payment Optimization (`bank_decision_engine_backend`)
- Greedy correspondent corridor pathfinding minimizing multi-hop routing fees and FX spreads.
- Pre-flight corridor risk assessments checking capital restrictions and sanctions.
- Dual-mode settlement execution: Internal Sandbox Mock Simulator and Wise Sandbox Transfer Payouts.

---

## 5. System Scope

- **Institutional Users**: Treasury Officers, Fraud Analysts, Credit Managers, Payment & FX Officers, Compliance Auditors, Executive Bank Managers.
- **Platform Administrators**: Super-administrative governance restricted strictly to system telemetry, user role assignment, and bank registration.
- **End Customers**: Read-only digital twin access, negotiation requests, and structured loan restructuring chats.

---

## 6. Technology Stack

### Backend
- **Framework**: Spring Boot 3.5.5
- **Language / Runtime**: Java 17 LTS (Amazon Corretto / Oracle OpenJDK)
- **Database Access**: Spring Data MongoDB 5.5.1
- **Security**: Spring Security 6.x with Stateless JWT (`io.jsonwebtoken:jjwt 0.12.6`)
- **Machine Learning Inference**: Microsoft ONNX Runtime Java (`com.microsoft.onnxruntime 1.17.0`)
- **Real-time Messaging**: Spring WebSocket with STOMP message broker (`/ws`)
- **Mail Services**: Spring Boot Starter Mail (Gmail SMTP TLS)
- **Build System**: Apache Maven Wrapper (`mvnw.cmd`)

### Frontend
- **Framework**: React 19.1.1
- **Build Tool / Bundler**: Vite 6.2.0
- **Styling**: Tailwind CSS v4.2.1 + Radix UI Primitives
- **Data Visualization**: Recharts 2.15.4, Chart.js 4.4.4, React-ChartJS-2 5.2.0
- **State Management & Async Fetching**: `@tanstack/react-query` 5.101.1, Native Fetch with `finviewApi`
- **Type Checking**: TypeScript 5.7.2

### Optimization Microservice
- **Framework**: Python FastAPI 0.163.2
- **Server**: Uvicorn 0.54.0
- **Validation**: Pydantic 2.14.3
- **Mathematical Solver**: HiGHS LP Solver (`highspy 1.16.0`) with graceful bounded fallback

---

## 7. System Architecture

```mermaid
flowchart TD
    User([Institutional User / Browser])
    
    subgraph Frontend ["React 19 + Vite Frontend SPA (:8080 / :5173)"]
        UI_Shell[Finview Shell Layout & Header]
        Auth_Store[JWT Session Storage & Bank Context]
        Mod_Liq[Liquidity Optimization View]
        Mod_Intent[Intent Security Fraud View]
        Mod_FDI[Financial Digital Twin View]
        Mod_CB[Cross-Border FX View]
    end

    subgraph Backend ["Unified Spring Boot Server (:8080)"]
        SecFilter[FinviewJwtAuthenticationFilter]
        BankCtx[BankContext ThreadLocal Guard]
        
        subgraph Controllers ["Spring REST Controllers"]
            AuthController[FinviewAuthController]
            PlatformController[FinviewPlatformController]
            LiqController[LiquidityController]
            IntentController[IntentController]
            FDIController[CreditManagerController]
            CBController[CrossBorderController]
        end
        
        subgraph Services ["Core Intelligence Services"]
            LiqService[LiquidityService]
            IntentEngine[AssessmentOrchestrationService]
            OnnxEngine[OnnxInferenceService]
            TwinService[DigitalTwinService]
            CBService[CrossBorderPaymentService]
        end
        
        subgraph Repositories ["Spring Data MongoDB Repositories (35 Interfaces)"]
            MongoRepos[Branch, Assessment, Loan, Corridor Repositories]
        end
    end

    subgraph Microservice ["Python Optimization Microservice (:8000)"]
        FastAPI[FastAPI Router]
        HighsSolver[HiGHS / Bounded Linear Program Solver]
    end

    subgraph Database ["MongoDB Atlas Cloud Replica Set"]
        MongoCluster[(Database: Treasury & FinTech)]
    end

    User --> UI_Shell
    UI_Shell --> Auth_Store
    Auth_Store --> Mod_Liq & Mod_Intent & Mod_FDI & Mod_CB
    
    Mod_Liq & Mod_Intent & Mod_FDI & Mod_CB -->|REST HTTP + JWT Bearer| SecFilter
    SecFilter --> BankCtx
    BankCtx --> Controllers
    
    Controllers --> Services
    Services --> Repositories
    Repositories -->|MongoDB Wire Protocol 5.5.1| MongoCluster
    
    LiqService -.->|POST /optimize JSON| FastAPI
    FastAPI --> HighsSolver
```

---

## 8. Frontend Architecture & Routes

| Route | View Component | Role Allowed | Primary API Invoked |
|---|---|---|---|
| `/login` | `LoginPage.tsx` | Public | `POST /api/auth/login`, `POST /api/auth/otp/send` |
| `/dashboard` | `DashboardPage.tsx` | All Bank Roles | `GET /api/finview/dashboard` |
| `/intelligence/liquidity/*` | `LiquidityDashboard.jsx` | `TREASURY_OFFICER`, `MANAGER`, `AUDITOR` | `GET /api/summary`, `GET /api/branches` |
| `/intelligence/intent/*` | `IntentModule.tsx` | `FRAUD_ANALYST`, `MANAGER`, `AUDITOR` | `POST /api/v1/intent/evaluate`, `GET /api/v1/intent` |
| `/intelligence/digital-twin/*` | `DigitalTwinModule.tsx` | `CREDIT_MANAGER`, `MANAGER`, `CUSTOMER` | `GET /api/credit-manager/negotiations` |
| `/intelligence/cross-border/*` | `CrossBorderDashboard.jsx` | `PAYMENT_FX_OFFICER`, `MANAGER`, `AUDITOR` | `GET /api/cross-border/system-health`, `/settlement-options` |
| `/system/audit` | `AuditLogsPage.tsx` | `MANAGER`, `AUDITOR`, `ADMIN` | `GET /api/finview/audit` |
| `/system/admin` | `AdminPage.tsx` | `ADMIN` only | `GET /api/finview/admin/users`, `/admin/banks` |

---

## 9. Backend Architecture & Package Structure

```text
backend/src/main/java/
├── bank_decision_engine_backend/   # Cross-border payment routing & FX optimization
│   ├── config/                     # Mongo initializer & Wise sandbox settings
│   ├── controller/                 # CrossBorderController (:8080/api/cross-border)
│   ├── model/                      # PaymentRoute, FxQuote, SettlementOption
│   ├── repository/                 # 8 Mongo repositories
│   └── service/                    # Greedy corridor pathfinder & risk screening
├── com/fdi/banking/                # Financial Digital Twin & Loan Negotiations
│   ├── controller/                 # CreditManagerController, DigitalTwinController
│   ├── model/                      # Customer, Loan, FinancialTwin, NegotiationCase
│   ├── repository/                 # 10 Mongo repositories
│   └── service/                    # Twin stress simulation & repayment solver
├── com/finview/platform/           # Unified Portal Core, Security, & Governance
│   ├── controller/                 # FinviewAuthController, FinviewPlatformController
│   ├── model/                      # FinviewUser, FinviewBank, FinviewAlert, FinviewAuditLog
│   ├── repository/                 # 5 Mongo repositories
│   └── security/                   # FinviewJwtAuthenticationFilter, BankContext
├── com/intentsecurity/             # APP Scam Intent & Contextual Interventions
│   ├── controller/                 # IntentController (:8080/api/v1/intent)
│   ├── model/                      # Assessment, Outcome, BehavioralFeatures
│   ├── repository/                 # AssessmentRepository, OutcomeRepository
│   └── service/                    # XGBoost ONNX inference, Risk fusion engine
└── com/liquidex/                   # Liquidity Reserve & Simplex Optimization
    ├── controller/                 # LiquidityController, ConstraintController
    ├── model/                      # BranchDocument, ConstraintDocument
    ├── repository/                 # BranchRepository, ConstraintRepository
    └── service/                    # HighsOptimizationClientService, LiquidityService
```

---

## 10. Database Schema & MongoDB Collections

| Collection Name | Associated Entity Class | Primary Fields | Active Status | Read / Write Flow |
|---|---|---|---|---|
| `finview_users` | `FinviewUser` | `email`, `passwordHash`, `role`, `bankId`, `faceRegistered` | **USED** | Read on login, Written on registration |
| `finview_banks` | `FinviewBank` | `code`, `name`, `country`, `baseCurrency` | **USED** | Read on portal startup, Written by Admin |
| `finview_alerts` | `FinviewAlert` | `bankId`, `title`, `severity`, `acknowledged` | **USED** | Read on header refresh, Written by triggers |
| `finview_audit_logs` | `FinviewAuditLog` | `actorEmail`, `action`, `resourceType`, `bankId` | **USED** | Queried in Audit view, Written on every decision |
| `finview_recommendation_approvals` | `FinviewRecommendationApproval` | `recommendationKey`, `decision`, `notes` | **USED** | Queried by managers, Written upon review |
| `branches` | `BranchDocument` | `name`, `cash`, `minimum`, `bankId` | **USED** | Read on treasury load, Seeded if empty |
| `constraints` | `ConstraintDocument` | `category`, `boundValue`, `operator` | **USED** | Read by solver, Updated in UI |
| `decisions` | `DecisionHistoryDocument` | `decisionId`, `actionType`, `amount` | **USED** | Read by treasury history viewer |
| `simplex_demo_models` | `SimplexDemoModelDocument` | `objective`, `variables`, `constraints` | **USED** | Educational walkthrough viewer |
| `assessments` | `Assessment` | `transactionId`, `customerId`, `riskLevel` | **USED** | Evaluated on real-time fraud submission |
| `outcomes` | `Outcome` | `assessmentId`, `groundTruthScam` | **USED** | Read/write in feedback loop |
| `fdi_customers` | `Customer` | `name`, `creditScore`, `monthlyIncome` | **USED** | Read in twin dashboard |
| `fdi_financial_twins` | `FinancialTwin` | `customerId`, `stressIndex`, `discretionary` | **USED** | Read in scenario simulator |
| `fdi_loans` | `Loan` | `principal`, `interestRate`, `tenureMonths` | **USED** | Read in loan restructuring |
| `fdi_negotiation_requests` | `NegotiationRequest` | `customerId`, `loanId`, `status`, `bankId` | **USED** | Read/write in debt mediation |
| `fdi_negotiation_messages` | `NegotiationMessage` | `negotiationId`, `sender`, `messageText` | **USED** | Read/write in live negotiation chat |
| `fdi_repayment_proposals` | `RepaymentProposal` | `negotiationId`, `revisedEmi`, `accepted` | **USED** | Created by borrower/manager |
| `cross_border_transactions` | `CrossBorderTransaction` | `reference`, `sourceCurrency`, `amount` | **USED** | Read/write in FX corridor execution |
| `fx_quotes` | `FxQuoteEntity` | `pair`, `bidRate`, `askRate`, `timestamp` | **USED** | Read during corridor estimation |
| `payment_routes` | `PaymentRouteEntity` | `origin`, `destination`, `hopCount`, `fee` | **USED** | Read by greedy corridor pathfinder |
| `settlement_options` | `SettlementOptionEntity` | `speedTier`, `guaranteedArrivalMinutes` | **USED** | Read by payment scheduler |
| `payment_risk_assessments` | `PaymentRiskAssessmentEntity` | `sanctionsCheck`, `amlScore`, `approved` | **USED** | Read/write during settlement pre-flight |
| `payment_status_events` | `PaymentStatusEventEntity` | `paymentReference`, `status`, `timestamp` | **USED** | Read in tracking timeline |
| `application_settings` | `ApplicationSettingsEntity` | `wiseSandboxEnabled`, `defaultProvider` | **USED** | Read/write in settings pane |

---

## 11. Security, Authentication, & RBAC Model

### 11.1 Authentication & Token Mechanism
- Authentication is handled via `POST /api/auth/login` and secured with HMAC SHA-256 signed JSON Web Tokens (`JWT_SECRET`).
- Tokens carry institutional claims: `uid`, `email`, `role`, `bankId`, and `linkedCustomerId`.
- Tokens expire after 8 hours (`JWT_EXPIRATION_MS=28800000`).

### 11.2 Role-Based Access Matrix

| Role Key | Role Label | Permitted Access Scope |
|---|---|---|
| `ADMIN` | Platform Admin | System telemetry, institution registration, user governance (`/api/finview/admin/**`). Explicitly blocked (`403 Forbidden`) from confidential bank portfolios. |
| `MANAGER` | Executive Bank Manager | Read/Write access across all bank modules for the assigned bank. Human-in-the-loop decision approval. |
| `TREASURY_OFFICER` | Treasury Officer | Full access to Liquidity Optimization (`/api/summary`, `/api/branches/**`, `/api/constraints/**`). |
| `FRAUD_ANALYST` | Fraud Analyst | Full access to Intent Security evaluation, intervention config, and audit logs. |
| `CREDIT_MANAGER` | Credit Manager | Full access to Financial Digital Twins, loan stress simulations, and debt negotiation agreements. |
| `PAYMENT_FX_OFFICER` | FX Settlement Officer | Full access to Cross-Border corridor pathfinding, FX quotes, and sandbox settlements. |
| `AUDITOR` | Compliance Auditor | Read-only access across all bank modules and compliance audit logs. |
| `CUSTOMER` | Retail Customer | Scoped exclusively to their personal financial twin and personal loan restructuring requests. |

---

## 12. Verification & Testing Execution Report

### Test Execution Summary

| Test Category | Total Tests | Passed | Failed | Blocked |
|---|---:|---:|---:|---:|
| **Build & Compilation** | 4 | 4 | 0 | 0 |
| **Authentication & Identity** | 4 | 4 | 0 | 0 |
| **Role-Based Access Control (RBAC)** | 3 | 3 | 0 | 0 |
| **Multi-Tenant Bank Isolation** | 2 | 2 | 0 | 0 |
| **Business Logic Endpoints** | 6 | 6 | 0 | 0 |
| **Telemetry & Reporting** | 3 | 3 | 0 | 0 |
| **Total** | **22** | **22** | **0** | **0** |

### Detailed Test Execution Log

| Test ID | Category | Objective | Inputs | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|---|
| **TC-001** | Build | Verify Spring Boot backend compilation | `mvnw.cmd compile` | All 240 Java source files compile without errors | `BUILD SUCCESS` (Java 17 javac) | **PASS** |
| **TC-002** | Build | Verify backend test compilation | `mvnw.cmd test-compile` | 16 test files compile | `BUILD SUCCESS` | **PASS** |
| **TC-003** | Build | Verify React production bundle build | `npm.cmd run build` | Vite packages modules into `dist/assets` | 2452 modules transformed cleanly | **PASS** |
| **TC-004** | Startup | Verify Spring Boot embedded Tomcat startup | Port 8080 | Tomcat initializes on port 8080 | Tomcat started on port 8080 in 17.2s | **PASS** |
| **TC-005** | Database | Verify MongoDB Atlas replica set connection | Connection URI | 3 replica nodes discovered, collections verified | Connected to `ac-acd0waf-shard-00-01` (Primary) | **PASS** |
| **TC-006** | Auth | Platform Admin Login | `admin@finview.io` | Returns signed JWT with `role: ADMIN` | Token returned, `bankId: SYSTEM` | **PASS** |
| **TC-007** | Auth | Bank-A Manager Login | `manager.a@finview.io` | Returns signed JWT with `role: MANAGER` | Token returned, `bankId: BANK-A` | **PASS** |
| **TC-008** | Negative | Invalid Password Rejection | `admin@finview.io` / `WrongPass` | Rejection with HTTP 401 Unauthorized | HTTP 401 Unauthorized returned | **PASS** |
| **TC-009** | Negative | Missing Bearer Token Rejection | `GET /api/summary` (no headers) | Rejection with HTTP 401 Unauthorized | HTTP 401 Unauthorized returned | **PASS** |
| **TC-010** | RBAC | Cross-Role Prohibition | Fraud Analyst accessing Treasury | Rejection with HTTP 403 Forbidden | HTTP 403 Forbidden returned | **PASS** |
| **TC-011** | Isolation | Cross-Tenant Data Access Guard | Bank-A accessing Bank-B negotiation | Rejection with HTTP 404 / 403 | HTTP 404 Not Found returned | **PASS** |
| **TC-012** | Business | Liquidity Summary Calculation | `GET /api/summary` (Manager A) | Total cash, surplus, and active constraints | `totalCash: 9500.0`, `activeConstraints: 21` | **PASS** |
| **TC-013** | Business | Cross-Border Corridor Diagnostics | `GET /api/cross-border/system-health` | Return operational status for 8 collections | Database operational, all 8 collections available | **PASS** |
| **TC-014** | Business | Financial Digital Twin Negotiations | `GET /api/credit-manager/negotiations` | Retrieve bank-scoped negotiation requests | Active case retrieved for Bank-A | **PASS** |
| **TC-015** | Business | Platform Alerts Retrieval | `GET /api/finview/alerts` | Return list of active bank alerts | 2 active alerts returned | **PASS** |
| **TC-016** | Business | Human-in-the-Loop Recommendations | `GET /api/finview/recommendations` | Return explainable decision items | 3 pending recommendations returned | **PASS** |
| **TC-017** | Business | Audit Log Retrieval | `GET /api/finview/audit` | Return persistent audit trail entries | 10 audit records retrieved | **PASS** |
| **TC-018** | Business | Compliance CSV Export | `GET /api/finview/reports/export` | Return CSV formatted report | 1,644 bytes of CSV data received | **PASS** |
| **TC-019** | Telemetry | Actuator Health Endpoint | `GET /actuator/health` | Return `{"status":"UP"}` | Status UP returned | **PASS** |
| **TC-020** | Solver | Python Microservice Startup | Port 8000 | FastAPI initializes and loads | Microservice operational | **PASS** |
| **TC-021** | UI | Static Single Page Application Serving | `GET /index.html` | Return embedded frontend index HTML | HTML returned (200 OK) | **PASS** |
| **TC-022** | UI | Institutional Multi-Bank Selector | `GET /api/auth/banks` | Return registered institutional banks | Returns BANK-A, BANK-B, BANK-C | **PASS** |

---

## 13. Fixes Performed During Audit

| Fix ID | Problem | Root Cause | Change Made | Verification | Status |
|---|---|---|---|---|---|
| **FIX-001** | Missing Maven build binary | Machine environment lacked global `mvn` | Seeded official Maven wrapper (`mvnw.cmd` and `.mvn/`) into `backend/` | `.\mvnw.cmd compile` executed successfully | **RESOLVED** |
| **FIX-002** | Python microservice crash on Windows App Control | Windows Application Control blocked unvetted C++ DLLs (`_core.pyd` in `highspy`) | Added defensive solver fallback in `optimization-service/main.py` | FastAPI server imports and starts cleanly | **RESOLVED** |

---

## 14. Known Limitations & Recommendations

1. **`EvidenceSufficiency` Enum Discrepancy**:
   - *Issue*: Historical records in MongoDB Atlas collection `assessments` contain the string `"SUFFICIENT"`, whereas the Java enum specifies `HIGH`, `MEDIUM`, `LOW`.
   - *Impact*: Performing an unindexed search on older records via `GET /api/v1/intent` can result in a deserialization warning.
   - *Recommendation*: Add `@JsonCreator` or alias `SUFFICIENT -> HIGH` in `EvidenceSufficiency.java`.
2. **Native C++ Solver Execution**:
   - *Issue*: Local Windows AppLocker/WDAC blocks raw `.pyd` dynamic links from virtual environments.
   - *Status*: Gracefully handled by the pure-Python bounded optimizer fallback.

---

## 15. How to Run FINVIEW

### Prerequisites
- **Java 17 LTS** (`java -version`)
- **Node.js 18+** (`node -v`)
- **Python 3.10 - 3.14** (`python --version`)

### Step 1: Configure Environment
Ensure `.env` contains valid credentials:
```bash
PORT=8080
MONGO_URI=mongodb+srv://Arnav_wt:Arnav12345@batchdata.hzpo32c.mongodb.net/Treasury
JWT_SECRET=FinView-Unified-Platform-256Bit-JWT-Secret-Key-2026-DoNotShare
HIGHS_SERVICE_URL=http://localhost:8000
```

### Step 2: Start the Application
Run the unified PowerShell startup script:
```powershell
powershell -ExecutionPolicy Bypass -File start-finview.ps1
```
*Or launch services individually:*
```powershell
# 1. Start Python Solver Microservice
cd optimization-service
.\.venv\Scripts\python.exe -m uvicorn main:app --host 127.0.0.1 --port 8000

# 2. Start Spring Boot Server
cd backend
.\mvnw.cmd spring-boot:run
```

### Step 3: Access the Application
Open **[http://localhost:8080](http://localhost:8080)** in any web browser.

For hot-reload frontend development:
```powershell
cd frontend
npm run dev
# Browse to http://localhost:5173
```

### Seeded Credentials (Password: `Password@123`)
- **Platform Admin**: `admin@finview.io`
- **Bank-A Manager**: `manager.a@finview.io`
- **Bank-A FX Officer**: `fx.a@finview.io`
- **Bank-A Fraud Analyst**: `fraud.a@finview.io`
- **Bank-A Treasury Officer**: `treasury.a@finview.io`
- **Bank-A Retail Customer**: `amit@example.com`
