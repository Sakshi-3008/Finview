import React, { useState, useEffect } from "react";
import {
  ArrowRight,
  ShieldCheck,
  Zap,
  CheckCircle2,
  AlertTriangle,
  Info,
  Clock,
  Eye,
  EyeOff,
  Building,
  ArrowLeftRight,
  DollarSign,
  Lock,
  Layers,
  Sparkles,
  HelpCircle,
  AlertCircle,
  FileCheck,
  FlaskConical,
  CircleDashed,
  XCircle,
  RefreshCw,
  ChevronDown,
  ChevronUp,
  UserCheck,
  User,
} from "lucide-react";
import { Card } from "./common/Card";
import { Badge, RiskBadge, StatusBadge } from "./common/Badge";
import { LoadingSpinner, EmptyState } from "./common/LoadingSpinner";
import { Modal } from "./common/Modal";

import { cbFetch as fetch } from "../cbFetch";

const API_BASE_URL = "/api/cross-border";

const SOURCE_CURRENCIES = ["INR", "USD", "EUR", "GBP"];
const DEST_CURRENCIES = ["USD", "EUR", "GBP", "INR"];
const COUNTRIES = [
  "USA",
  "United Kingdom",
  "Germany",
  "Singapore",
  "Japan",
  "United Arab Emirates",
  "Australia",
];

const PAYMENT_PURPOSES = [
  "Commercial Invoice Settlement",
  "Supplier & Vendor Remittance",
  "Intercompany Treasury Transfer",
  "Trade Finance / Import Payment",
  "Professional & IT Consulting Services",
];

// ─── Sandbox status helpers ────────────────────────────────────────────────

function getSandboxStatusConfig(status) {
  switch (status) {
    case "PROCESSING":
      return {
        icon: CircleDashed,
        color: "var(--color-info-text)",
        bg: "var(--color-info-bg)",
        border: "var(--color-info-border)",
        label: "Processing",
      };
    case "SANDBOX_COMPLETED":
      return {
        icon: CheckCircle2,
        color: "var(--color-success-text)",
        bg: "var(--color-success-bg)",
        border: "var(--color-success-border)",
        label: "Sandbox Completed",
      };
    case "SANDBOX_FAILED":
      return {
        icon: XCircle,
        color: "var(--color-danger-text)",
        bg: "var(--color-danger-bg)",
        border: "var(--color-danger-border)",
        label: "Sandbox Failed",
      };
    default:
      return {
        icon: Info,
        color: "var(--text-secondary)",
        bg: "var(--border-light)",
        border: "var(--border-color)",
        label: status || "Unknown",
      };
  }
}

export function CrossBorderPaymentView({
  providerStatus,
  onTransactionCreated,
  onNavigateTab,
}) {
  // Form State — no hardcoded sensitive defaults
  // Form State — clearly labelled fake/test data, no real bank numbers, no Aadhaar
  const [form, setForm] = useState({
    // Section A: Transfer Details
    amount: "500000",
    sourceCurrency: "INR",
    destinationCurrency: "USD",
    destinationCountry: "USA",
    paymentPurpose: "Commercial Invoice Settlement",
    sourceBank: "State Bank of India",
    destinationBank: "JPMorgan Chase Bank, N.A.",
    settlementDeadlineHours: "24",
    priority: "HIGH",

    // Section B: Sender Details (Demo / Simulation)
    senderName: "Acme Corp India Private Limited",
    senderKycStatus: "VERIFIED_DEMO_KYC",
    senderAccountRef: "HDFC Bank Corporate Current A/C ••••4321",
    senderPan: "AAACB1234F", // demo test PAN only

    // Section C: Receiver Details (US Payout)
    recipientName: "TechForward Global LLC",
    recipientType: "BUSINESS", // 'BUSINESS' | 'INDIVIDUAL'
    recipientBankName: "JPMorgan Chase Bank, N.A.",
    recipientAccountNumber: "123456789012",
    recipientRoutingNumber: "021000021", // 9-digit ABA Routing Transit Number
    recipientAddress: "383 Madison Avenue, New York, NY 10017, USA",
    payoutMethod: "FEDWIRE", // 'FEDWIRE' | 'ACH' | 'SWIFT'

    // Section D: Deterministic Mock Simulation Scenario
    mockScenario: "AUTO_SUCCESS", // 'AUTO_SUCCESS' | 'SIMULATED_FAILURE'
  });

  // Masking toggles for input visibility
  const [showRecipientAccount, setShowRecipientAccount] = useState(false);
  const [showSenderPan, setShowSenderPan] = useState(false);

  // Form Validation Errors
  const [errors, setErrors] = useState({});

  // Optimization API State
  const [optimizing, setOptimizing] = useState(false);
  const [optimizeError, setOptimizeError] = useState("");
  const [optimizationResult, setOptimizationResult] = useState(null);

  // Settlement Options API State
  const [settlementOptions, setSettlementOptions] = useState([]);
  const [settlementLoading, setSettlementLoading] = useState(false);
  const [selectedSettlement, setSelectedSettlement] = useState(null);

  // Quote Expiry Timer State (20 minutes = 1200 seconds)
  const [quoteSecondsLeft, setQuoteSecondsLeft] = useState(1200);

  // ─── Confirmation Modal State ────────────────────────────────────────────
  const [confirmModalOpen, setConfirmModalOpen] = useState(false);
  const [submittingTx, setSubmittingTx] = useState(false);
  const [txSuccessData, setTxSuccessData] = useState(null);
  const [submitError, setSubmitError] = useState("");

  // ─── Sandbox-specific state ───────────────────────────────────────────────
  /** The response from POST /sandbox/payment (or null) */
  const [sandboxPayment, setSandboxPayment] = useState(null);
  const [simulatingStatus, setSimulatingStatus] = useState(false);
  const [simulateError, setSimulateError] = useState("");
  const [showStatusHistory, setShowStatusHistory] = useState(false);

  // Load backend settlement options on mount
  useEffect(() => {
    fetchSettlementOptions();
  }, []);

  // Reset & start 20 min quote guarantee countdown on optimization
  useEffect(() => {
    if (!optimizationResult) return;
    setQuoteSecondsLeft(1200);
    const interval = setInterval(() => {
      setQuoteSecondsLeft((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => clearInterval(interval);
  }, [optimizationResult]);

  // Automatic Polling: when payment is PROCESSING in MOCK_SIMULATION, poll backend until terminal
  useEffect(() => {
    if (!sandboxPayment?.paymentReference) return;
    if (sandboxPayment.status !== "PROCESSING") return;

    let isMounted = true;
    const pollInterval = setInterval(async () => {
      try {
        const res = await fetch(`${API_BASE_URL}/transactions/${sandboxPayment.paymentReference}`);
        if (res.ok) {
          const freshTx = await res.json();
          if (freshTx && freshTx.status && freshTx.status !== "PROCESSING") {
            let freshEvents = [];
            try {
              const evRes = await fetch(`${API_BASE_URL}/transactions/${sandboxPayment.paymentReference}/events`);
              if (evRes.ok) freshEvents = await evRes.json();
            } catch (ignored) {}

            if (isMounted) {
              const updatedPayment = {
                ...sandboxPayment,
                status: freshTx.status,
                providerMessage: freshTx.notes || freshTx.failureReason || `Payment transitioned to ${freshTx.status} (Simulated)`,
                statusHistory: freshEvents.length > 0
                  ? freshEvents.map((e) => ({
                      status: e.newStatus,
                      timestamp: e.timestamp,
                      message: e.description,
                    }))
                  : sandboxPayment.statusHistory,
              };
              setSandboxPayment(updatedPayment);
              setTxSuccessData(updatedPayment);
              clearInterval(pollInterval);

              if (onTransactionCreated) {
                onTransactionCreated(updatedPayment);
              }
            }
          }
        }
      } catch (err) {
        console.warn("Auto-polling transaction status notice:", err);
      }
    }, 1000);

    return () => {
      isMounted = false;
      clearInterval(pollInterval);
    };
  }, [sandboxPayment?.paymentReference, sandboxPayment?.status]);

  const formatTimer = (secs) => {
    const m = Math.floor(secs / 60);
    const s = secs % 60;
    return `${m}:${s < 10 ? "0" : ""}${s}`;
  };

  const fetchSettlementOptions = async () => {
    try {
      setSettlementLoading(true);
      const res = await fetch(`${API_BASE_URL}/settlement-options`);
      if (res.ok) {
        const data = await res.json();
        setSettlementOptions(Array.isArray(data) ? data : []);
        if (Array.isArray(data) && data.length > 0) {
          const defaultOpt =
            data.find((o) => o.settlement === "1 Day") || data[0];
          setSelectedSettlement(defaultOpt);
        }
      }
    } catch (err) {
      console.warn("Settlement options fetch failed:", err);
    } finally {
      setSettlementLoading(false);
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: null }));
    }
  };

  // Input validation for Transfer, Sender, and US Receiver details
  const validateForm = () => {
    const errs = {};
    const amt = Number(form.amount);
    if (!form.amount || isNaN(amt) || amt < 100) {
      errs.amount = "Minimum transfer amount is INR 100 for sandbox simulation.";
    }

    // Section B: Sender Details
    if (!form.senderName || !form.senderName.trim()) {
      errs.senderName = "Sender legal entity name is required.";
    }
    if (!form.senderAccountRef || !form.senderAccountRef.trim()) {
      errs.senderAccountRef = "Sender payment method reference is required.";
    }

    // Section C: US Receiver Details
    if (!form.recipientName || !form.recipientName.trim()) {
      errs.recipientName = "Recipient legal name in the USA is required.";
    }

    if (!form.recipientBankName || !form.recipientBankName.trim()) {
      errs.recipientBankName = "US receiving bank name is required.";
    }

    const cleanAcct = String(form.recipientAccountNumber || "").trim();
    if (!cleanAcct || !/^\d{4,17}$/.test(cleanAcct)) {
      errs.recipientAccountNumber = "US Account number must be between 4 and 17 numeric digits (demo only).";
    }

    const cleanRouting = String(form.recipientRoutingNumber || "").trim();
    if (/^[A-Za-z]{4}0[A-Za-z0-9]{6}$/.test(cleanRouting)) {
      errs.recipientRoutingNumber = "Indian IFSC cannot be used for US recipient banks. Please enter a 9-digit US ABA routing transit number.";
    } else {
      const isAba = /^\d{9}$/.test(cleanRouting);
      const isSwift = /^[A-Za-z0-9]{8}([A-Za-z0-9]{3})?$/.test(cleanRouting);
      if (!cleanRouting || (!isAba && !isSwift)) {
        errs.recipientRoutingNumber = "Must be a 9-digit US ABA routing transit number (Fedwire/ACH) or SWIFT/BIC.";
      }
    }

    if (form.payoutMethod === "FEDWIRE" && (!form.recipientAddress || form.recipientAddress.trim().length < 5)) {
      errs.recipientAddress = "Fedwire regulations require recipient physical US address (Street, City, State, ZIP).";
    }

    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  // Run Optimization Endpoint
  const handleOptimize = async (e) => {
    e.preventDefault();
    if (!validateForm()) {
      return;
    }

    setOptimizing(true);
    setOptimizeError("");

    try {
      const payload = {
        amount: Number(form.amount),
        sourceCurrency: form.sourceCurrency,
        destinationCurrency: form.destinationCurrency,
        sourceCountry: "India",
        destinationCountry: form.destinationCountry,
        sourceBank: form.sourceBank || "State Bank of India",
        destinationBank: form.recipientBankName || form.destinationBank || "US Bank",
        settlementDeadlineHours: Number(form.settlementDeadlineHours) || 24,
        priority: form.priority || "HIGH",
      };

      const response = await fetch(`${API_BASE_URL}/optimize`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        let msg = `Backend rejected optimization request (Status: ${response.status})`;
        try {
          const errData = await response.json();
          if (errData.message) msg = errData.message;
        } catch {}
        throw new Error(msg);
      }

      const data = await response.json();
      setOptimizationResult(data);

      setTimeout(() => {
        const el = document.getElementById("optimization-results-section");
        if (el) {
          el.scrollIntoView({ behavior: "smooth" });
        }
      }, 100);
    } catch (err) {
      console.error("Optimization call failed:", err);
      setOptimizeError(
        err.message ||
          "Failed to reach Spring Boot optimization service at http://localhost:8080/api/cross-border/optimize. Please ensure the backend is active."
      );
    } finally {
      setOptimizing(false);
    }
  };

  // Helper masks for privacy & compliance
  const maskSensitiveAccount = (str) => {
    if (!str) return "••••-••••-6789";
    const clean = String(str).replace(/\D/g, "");
    if (clean.length <= 4) return "••••-••••-" + clean;
    return "••••-••••-" + clean.slice(-4);
  };

  const maskRouting = (routing) => {
    if (!routing) return "021•••••1";
    const clean = String(routing).trim();
    if (clean.length >= 5) {
      return clean.slice(0, 3) + "•••••" + clean.slice(-1);
    }
    return "021•••••1";
  };

  const maskPan = (pan) => {
    if (!pan || pan.length < 5) return "••••••••••";
    return pan.slice(0, 2) + "••••••" + pan.slice(-2);
  };

  // Calculate final recipient amount based on selected settlement
  const getCalculatedRecipientAmount = () => {
    if (!optimizationResult || !optimizationResult.selectedRoute) return 0;
    const baseAmt = Number(form.amount);
    const fxRate =
      Number(optimizationResult.selectedRoute.route.fxRate) ||
      Number(optimizationResult.referenceFxRate) ||
      83.1;
    const settlementFee = selectedSettlement
      ? Number(selectedSettlement.fee)
      : 0;

    const netAmt = Math.max(0, baseAmt - settlementFee);

    if (
      form.sourceCurrency.toUpperCase() === "INR" &&
      form.destinationCurrency.toUpperCase() === "USD"
    ) {
      return (netAmt / fxRate).toFixed(2);
    } else if (
      form.sourceCurrency.toUpperCase() === "USD" &&
      form.destinationCurrency.toUpperCase() === "INR"
    ) {
      return (netAmt * fxRate).toFixed(2);
    }
    return (netAmt / fxRate).toFixed(2);
  };

  // ─── Submit Sandbox Payment (POST /sandbox/payment) ─────────────────────
  const handleConfirmTransaction = async () => {
    if (!optimizationResult || !optimizationResult.selectedRoute) return;

    setSubmittingTx(true);
    setSubmitError("");

    try {
      const selected = optimizationResult.selectedRoute;
      const settlementFee = selectedSettlement
        ? Number(selectedSettlement.fee)
        : Number(selected.costBreakdown?.transactionFee || 25);

      const payload = {
        amountInr: Number(form.amount),
        fxRate: Number(selected.route.fxRate),
        recipientAmountUsd: Number(getCalculatedRecipientAmount()),
        transferFee: settlementFee,
        intermediaryFee: Number(selected.route.intermediaryFee || 0),
        routeId: selected.route.routeId,
        routeName: selected.route.routeName,
        routePath: selected.route.routePath,
        settlement: selectedSettlement
          ? selectedSettlement.settlement
          : "Standard SWIFT",
        sourceBank: form.sourceBank,
        destinationBank: form.recipientBankName || form.destinationBank,
        paymentPurpose: form.paymentPurpose,

        // Sender Details (demo)
        senderName: form.senderName,
        senderKycStatus: form.senderKycStatus,
        senderAccountRef: form.senderAccountRef,

        // Receiver Details (US Payout)
        recipientName: form.recipientName,
        recipientType: form.recipientType,
        recipientBankName: form.recipientBankName,
        recipientAccountNumber: form.recipientAccountNumber,
        recipientRoutingNumber: form.recipientRoutingNumber,
        recipientAddress: form.recipientAddress,
        payoutMethod: form.payoutMethod,
        mockScenario: form.mockScenario || "AUTO_SUCCESS",
      };

      const res = await fetch(`${API_BASE_URL}/sandbox/payment`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!res.ok) {
        let msg = `Sandbox payment submission failed (Status: ${res.status})`;
        try {
          const errData = await res.json();
          if (errData.explanation) {
            msg = `${errData.message || 'Risk Decision: ' + (errData.decision || 'BLOCKED')}: ${errData.explanation} [Rule: ${errData.ruleId || 'N/A'}]`;
          } else if (errData.message) {
            msg = errData.message;
          }
        } catch {}
        throw new Error(msg);
      }

      const sandboxData = await res.json();
      setSandboxPayment(sandboxData);
      setTxSuccessData(sandboxData); // for modal display

      // Note: We DO NOT call recordLegacyTransaction anymore to prevent duplicating transactions!
      // SandboxPaymentService already persisted to both cross_border_transactions and finview_transactions.
      if (onTransactionCreated) {
        onTransactionCreated(sandboxData);
      }
    } catch (err) {
      console.error("Sandbox payment submission failed:", err);
      setSubmitError(
        err.message ||
          "Failed to submit sandbox payment. Please try again."
      );
    } finally {
      setSubmittingTx(false);
    }
  };

  // ─── Simulate Status Transition ─────────────────────────────────────────
  const handleSimulate = async (targetStatus) => {
    if (!sandboxPayment?.paymentReference) return;

    setSimulatingStatus(true);
    setSimulateError("");

    try {
      const res = await fetch(`${API_BASE_URL}/sandbox/simulate`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          paymentReference: sandboxPayment.paymentReference,
          targetStatus,
        }),
      });

      if (!res.ok) {
        let msg = `Simulation failed (Status: ${res.status})`;
        try {
          const errData = await res.json();
          if (errData.message) msg = errData.message;
        } catch {}
        throw new Error(msg);
      }

      const result = await res.json();

      // Merge the new status into the displayed sandboxPayment
      const updated = {
        ...sandboxPayment,
        status: result.status,
        providerMessage: result.providerMessage,
        statusHistory: [
          ...(sandboxPayment?.statusHistory || []),
          ...(result.statusHistory || []),
        ],
      };
      setSandboxPayment(updated);

      // Immediately refresh Dashboard and Transactions view
      if (onTransactionCreated) {
        onTransactionCreated(updated);
      }
    } catch (err) {
      setSimulateError(err.message || "Simulation failed. Please try again.");
    } finally {
      setSimulatingStatus(false);
    }
  };

  const handleReset = () => {
    setOptimizationResult(null);
    setTxSuccessData(null);
    setSandboxPayment(null);
    setConfirmModalOpen(false);
    setShowStatusHistory(false);
    setSimulateError("");
  };

  return (
    <div className="view-content payment-optimizer-view">
      {/* Compact Demo Indicator */}
      <div style={{ display: "flex", justifyContent: "flex-end", marginBottom: "-8px" }}>
        <span
          className="demo-mode-badge"
          style={{
            display: "inline-flex",
            alignItems: "center",
            gap: "6px",
            padding: "4px 12px",
            background: "#fef9c3",
            border: "1px solid #fbbf24",
            borderRadius: "6px",
            fontSize: "12px",
            fontWeight: 600,
            color: "#92400e",
          }}
          title="DEMO MODE: Cross-border payments run in simulated sandbox mode without moving real funds."
        >
          <Info size={13} />
          DEMO MODE — No real funds transferred
        </span>
      </div>

      {/* Page Header Notice */}
      <div className="banking-security-banner">
        <div className="security-banner-icon">
          <ShieldCheck size={20} />
        </div>
        <div className="security-banner-text">
          <span className="security-banner-title">
            Enterprise Cross-Border Routing Gateway
          </span>
          <span className="security-banner-desc">
            Directly integrated with Spring Boot Decision Engine. Real-time FX
            evaluation and corridor constraint validation with audit persistence
            in MongoDB Atlas.
          </span>
        </div>
      </div>

      {/* 4-Section Redesigned Cross-Border Payment Form */}
      <Card
        title="Cross-Border Payment Instruction (India → USA)"
        subtitle="Simulated commercial remittance from INR originating account to US recipient bank (MOCK_SIMULATION)"
      >
        <form onSubmit={handleOptimize} noValidate>
          <div className="payment-form-grid-4sections">
            {/* ── Section A: Transfer Details ── */}
            <div className="form-section-card">
              <div className="section-header-badge">
                <span className="section-step-num">A</span>
                <div>
                  <span className="section-title">Transfer Details</span>
                  <span className="section-subtitle">Corridor parameters & purpose code</span>
                </div>
              </div>

              {/* Amount */}
              <div className="form-group">
                <label className="form-label" htmlFor="amount-input">
                  Transfer Amount <span className="required-star">*</span>
                </label>
                <div className="input-with-affix">
                  <span className="input-prefix">{form.sourceCurrency}</span>
                  <input
                    type="number"
                    id="amount-input"
                    name="amount"
                    className={`form-input ${errors.amount ? "input-error" : ""}`}
                    value={form.amount}
                    onChange={handleInputChange}
                    placeholder="e.g. 500000"
                    min="100"
                    step="any"
                    required
                  />
                </div>
                {errors.amount ? (
                  <span className="field-error">{errors.amount}</span>
                ) : (
                  <span className="field-helper">
                    Principal amount to be debited in INR (min 100 INR).
                  </span>
                )}
              </div>

              {/* Currency Pair & Destination */}
              <div className="form-row-2">
                <div className="form-group">
                  <label className="form-label" htmlFor="source-currency">
                    Source Currency
                  </label>
                  <select
                    id="source-currency"
                    name="sourceCurrency"
                    className="form-select"
                    value={form.sourceCurrency}
                    onChange={handleInputChange}
                  >
                    <option value="INR">INR — Indian Rupee</option>
                  </select>
                  <span className="field-helper">Debit currency</span>
                </div>

                <div className="form-group">
                  <label className="form-label" htmlFor="dest-currency">
                    Destination Currency
                  </label>
                  <select
                    id="dest-currency"
                    name="destinationCurrency"
                    className="form-select"
                    value={form.destinationCurrency}
                    onChange={handleInputChange}
                  >
                    <option value="USD">USD — US Dollar</option>
                  </select>
                  <span className="field-helper">Payout currency</span>
                </div>
              </div>

              {/* Destination Country & Corridor */}
              <div className="form-group">
                <label className="form-label" htmlFor="destination-country">
                  Destination Jurisdiction <span className="required-star">*</span>
                </label>
                <select
                  id="destination-country"
                  name="destinationCountry"
                  className="form-select"
                  value={form.destinationCountry}
                  onChange={handleInputChange}
                >
                  <option value="USA">United States of America (USA) — FEDWIRE / ACH / SWIFT</option>
                </select>
                <span className="field-helper">
                  Recipient jurisdiction regulatory compliance corridor.
                </span>
              </div>

              {/* Payment Purpose */}
              <div className="form-group">
                <label className="form-label" htmlFor="payment-purpose">
                  Payment Purpose Code
                </label>
                <select
                  id="payment-purpose"
                  name="paymentPurpose"
                  className="form-select"
                  value={form.paymentPurpose}
                  onChange={handleInputChange}
                >
                  {PAYMENT_PURPOSES.map((p) => (
                    <option key={p} value={p}>
                      {p}
                    </option>
                  ))}
                </select>
                <span className="field-helper">
                  Central bank reporting categorization code.
                </span>
              </div>
            </div>

            {/* ── Section B: Sender Details (India) ── */}
            <div className="form-section-card">
              <div className="section-header-badge">
                <span className="section-step-num">B</span>
                <div>
                  <span className="section-title">Sender Details</span>
                  <span className="section-subtitle">Originating Indian commercial entity</span>
                </div>
              </div>

              {/* Sender Name */}
              <div className="form-group">
                <label className="form-label" htmlFor="sender-name">
                  Demo Sender Legal Name <span className="required-star">*</span>
                </label>
                <input
                  type="text"
                  id="sender-name"
                  name="senderName"
                  className={`form-input ${errors.senderName ? "input-error" : ""}`}
                  value={form.senderName}
                  onChange={handleInputChange}
                  placeholder="e.g. Acme Corp India Private Limited"
                  required
                />
                {errors.senderName ? (
                  <span className="field-error">{errors.senderName}</span>
                ) : (
                  <span className="field-helper">Originating corporate entity in India.</span>
                )}
              </div>

              {/* Sender KYC Status Demo Badge */}
              <div className="form-group">
                <label className="form-label">KYC Verification Status</label>
                <div className="demo-kyc-status-box">
                  <span className="badge badge-success">
                    <ShieldCheck size={14} />
                    <span>VERIFIED_DEMO_KYC</span>
                  </span>
                  <span className="demo-kyc-desc">
                    Academic mock KYC verified. Compliant with simulated LRS regulations.
                  </span>
                </div>
              </div>

              {/* Sender Account Ref */}
              <div className="form-group">
                <label className="form-label" htmlFor="sender-account-ref">
                  Sender Payment Method Reference <span className="required-star">*</span>
                </label>
                <input
                  type="text"
                  id="sender-account-ref"
                  name="senderAccountRef"
                  className={`form-input ${errors.senderAccountRef ? "input-error" : ""}`}
                  value={form.senderAccountRef}
                  onChange={handleInputChange}
                  placeholder="e.g. HDFC Bank Corporate Current A/C ••••4321"
                  required
                />
                {errors.senderAccountRef ? (
                  <span className="field-error">{errors.senderAccountRef}</span>
                ) : (
                  <span className="field-helper">Debit account reference (masked test reference).</span>
                )}
              </div>

              {/* Demo Sender PAN */}
              <div className="form-group">
                <label className="form-label" htmlFor="sender-pan">
                  Sender PAN (Demo Tax ID)
                </label>
                <div className="input-with-button">
                  <input
                    type={showSenderPan ? "text" : "password"}
                    id="sender-pan"
                    name="senderPan"
                    className="form-input uppercase-input"
                    value={form.senderPan}
                    onChange={handleInputChange}
                    placeholder="e.g. AAACB1234F"
                    maxLength={10}
                    autoComplete="off"
                  />
                  <button
                    type="button"
                    className="input-inline-btn"
                    onClick={() => setShowSenderPan(!showSenderPan)}
                    title={showSenderPan ? "Mask PAN" : "Show PAN"}
                    aria-label="Toggle PAN visibility"
                  >
                    {showSenderPan ? <EyeOff size={16} /> : <Eye size={16} />}
                  </button>
                </div>
                <span className="field-helper">
                  Demo test PAN for mock reporting. Unnecessary Aadhaar collection has been removed.
                </span>
              </div>
            </div>

            {/* ── Section C: Receiver Details (US Payout) ── */}
            <div className="form-section-card full-width-section">
              <div className="section-header-badge">
                <span className="section-step-num">C</span>
                <div>
                  <span className="section-title">Receiver Details (US Beneficiary & Destination Account)</span>
                  <span className="section-subtitle">US bank account, ABA routing, and physical settlement address</span>
                </div>
              </div>

              {/* Educational Callout on US Clearing Requirements */}
              <div className="routing-architecture-callout">
                <Info size={18} className="callout-icon" />
                <div className="callout-text">
                  <strong>US Banking Clearing Architecture:</strong>
                  <p>
                    US domestic settlements require a <strong>9-digit ABA Routing Transit Number</strong> and domestic account number for Federal Reserve Fedwire (same-day wire) and ACH clearing. 
                    <strong> Indian IFSC codes cannot be used for US recipient routing.</strong> International correspondent wires require a SWIFT/BIC code.
                  </p>
                </div>
              </div>

              <div className="recipient-fields-grid">
                {/* Recipient Full Name */}
                <div className="form-group">
                  <label className="form-label" htmlFor="recipient-name">
                    Receiver Full Legal Name <span className="required-star">*</span>
                  </label>
                  <input
                    type="text"
                    id="recipient-name"
                    name="recipientName"
                    className={`form-input ${errors.recipientName ? "input-error" : ""}`}
                    value={form.recipientName}
                    onChange={handleInputChange}
                    placeholder="e.g. TechForward Global LLC"
                    required
                  />
                  {errors.recipientName ? (
                    <span className="field-error">{errors.recipientName}</span>
                  ) : (
                    <span className="field-helper">Legal entity or individual name as registered with the receiving bank.</span>
                  )}
                </div>

                {/* Recipient Type Toggle */}
                <div className="form-group">
                  <label className="form-label">Receiver Account Type</label>
                  <div className="type-toggle-group">
                    <button
                      type="button"
                      className={`type-toggle-btn ${form.recipientType === "BUSINESS" ? "active" : ""}`}
                      onClick={() => setForm((p) => ({ ...p, recipientType: "BUSINESS" }))}
                    >
                      <Building size={14} />
                      <span>Commercial / Business</span>
                    </button>
                    <button
                      type="button"
                      className={`type-toggle-btn ${form.recipientType === "INDIVIDUAL" ? "active" : ""}`}
                      onClick={() => setForm((p) => ({ ...p, recipientType: "INDIVIDUAL" }))}
                    >
                      <UserCheck size={14} />
                      <span>Individual / Personal</span>
                    </button>
                  </div>
                  <span className="field-helper">Commercial entities are subject to business tax compliance.</span>
                </div>

                {/* US Bank Name */}
                <div className="form-group">
                  <label className="form-label" htmlFor="recipient-bank">
                    US Destination Bank Name <span className="required-star">*</span>
                  </label>
                  <input
                    type="text"
                    id="recipient-bank"
                    name="recipientBankName"
                    className={`form-input ${errors.recipientBankName ? "input-error" : ""}`}
                    value={form.recipientBankName}
                    onChange={handleInputChange}
                    placeholder="e.g. JPMorgan Chase Bank, N.A."
                    required
                  />
                  <div className="quick-bank-chips">
                    <span className="chips-label">Presets:</span>
                    {["JPMorgan Chase", "Bank of America", "Citibank NA", "Wells Fargo"].map((b) => (
                      <button
                        key={b}
                        type="button"
                        className="quick-chip-btn"
                        onClick={() => setForm((p) => ({ ...p, recipientBankName: b + (b.includes("NA") ? "" : " Bank, N.A.") }))}
                      >
                        {b}
                      </button>
                    ))}
                  </div>
                  {errors.recipientBankName && (
                    <span className="field-error">{errors.recipientBankName}</span>
                  )}
                </div>

                {/* Payout Method */}
                <div className="form-group">
                  <label className="form-label" htmlFor="payout-method">
                    US Payout Clearing Mechanism <span className="required-star">*</span>
                  </label>
                  <select
                    id="payout-method"
                    name="payoutMethod"
                    className="form-select"
                    value={form.payoutMethod}
                    onChange={handleInputChange}
                  >
                    <option value="FEDWIRE">Fedwire — Federal Reserve Real-Time Same-Day Wire (Recommended)</option>
                    <option value="ACH">ACH — Automated Clearing House Direct Deposit (1-2 Days)</option>
                    <option value="SWIFT">SWIFT — International Correspondent Wire Transfer</option>
                  </select>
                  <span className="field-helper">
                    Fedwire provides same-day irrevocable gross settlement directly with the Federal Reserve.
                  </span>
                </div>

                {/* US Account Number */}
                <div className="form-group">
                  <label className="form-label" htmlFor="recipient-account">
                    US Bank Account Number <span className="required-star">*</span>
                  </label>
                  <div className="input-with-button">
                    <input
                      type={showRecipientAccount ? "text" : "password"}
                      id="recipient-account"
                      name="recipientAccountNumber"
                      className={`form-input mono-cell ${errors.recipientAccountNumber ? "input-error" : ""}`}
                      value={form.recipientAccountNumber}
                      onChange={handleInputChange}
                      placeholder="e.g. 123456789012 (4-17 digits)"
                      maxLength={17}
                      autoComplete="off"
                      required
                    />
                    <button
                      type="button"
                      className="input-inline-btn"
                      onClick={() => setShowRecipientAccount(!showRecipientAccount)}
                      title={showRecipientAccount ? "Mask Account" : "Show Account"}
                      aria-label="Toggle Account Number visibility"
                    >
                      {showRecipientAccount ? <EyeOff size={16} /> : <Eye size={16} />}
                    </button>
                  </div>
                  {errors.recipientAccountNumber ? (
                    <span className="field-error">{errors.recipientAccountNumber}</span>
                  ) : (
                    <span className="field-helper">
                      Standard US checking/savings account (4-17 digits). Masked in logs and API storage.
                    </span>
                  )}
                </div>

                {/* ABA Routing Number */}
                <div className="form-group">
                  <label className="form-label" htmlFor="recipient-routing">
                    ABA Routing Transit Number (Fedwire / ACH) <span className="required-star">*</span>
                  </label>
                  <input
                    type="text"
                    id="recipient-routing"
                    name="recipientRoutingNumber"
                    className={`form-input mono-cell uppercase-input ${errors.recipientRoutingNumber ? "input-error" : ""}`}
                    value={form.recipientRoutingNumber}
                    onChange={handleInputChange}
                    placeholder="e.g. 021000021 (9 digits) or SWIFT BIC"
                    maxLength={11}
                    required
                  />
                  {errors.recipientRoutingNumber ? (
                    <span className="field-error">{errors.recipientRoutingNumber}</span>
                  ) : (
                    <span className="field-helper">
                      9-digit ABA routing transit number for US domestic clearing (not an Indian IFSC).
                    </span>
                  )}
                </div>

                {/* Recipient Address */}
                <div className="form-group full-col">
                  <label className="form-label" htmlFor="recipient-address">
                    Recipient Physical Address in USA {form.payoutMethod === "FEDWIRE" && <span className="required-star">*</span>}
                  </label>
                  <input
                    type="text"
                    id="recipient-address"
                    name="recipientAddress"
                    className={`form-input ${errors.recipientAddress ? "input-error" : ""}`}
                    value={form.recipientAddress}
                    onChange={handleInputChange}
                    placeholder="e.g. 383 Madison Avenue, New York, NY 10017, USA"
                    required={form.payoutMethod === "FEDWIRE"}
                  />
                  {errors.recipientAddress ? (
                    <span className="field-error">{errors.recipientAddress}</span>
                  ) : (
                    <span className="field-helper">
                      Domestic physical address (Street, City, State, ZIP) mandated for Fedwire settlement.
                    </span>
                  )}
                </div>
              </div>
            </div>

            {/* Section D: Deterministic Mock Simulation Scenario */}
            <div className="form-section-card">
              <div className="form-section-header">
                <FlaskConical size={18} className="form-section-icon text-indigo" />
                <div>
                  <h3 className="form-section-title">Demo Simulation Scenario</h3>
                  <p className="form-section-desc">
                    Configure the deterministic outcome for the automatic mock simulation (no manual button click required).
                  </p>
                </div>
              </div>

              <div className="form-grid">
                <div className="form-group full-col">
                  <label className="form-label" htmlFor="mock-scenario-select">
                    Simulated Clearing Outcome
                  </label>
                  <select
                    id="mock-scenario-select"
                    name="mockScenario"
                    className="form-select"
                    value={form.mockScenario || "AUTO_SUCCESS"}
                    onChange={handleInputChange}
                  >
                    <option value="AUTO_SUCCESS">
                      Automatic Success — Transitions to SANDBOX_COMPLETED (Simulated Fedwire Credit)
                    </option>
                    <option value="SIMULATED_FAILURE">
                      Simulated Failure Test — Transitions to SANDBOX_FAILED (Beneficiary Account Return)
                    </option>
                  </select>
                  <span className="field-helper">
                    Format validation validates data syntax only and does not prove real-world bank account existence.
                    In MOCK_SIMULATION mode, no real funds are debited or transferred.
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Form Actions (Section D Trigger) */}
          <div className="form-submit-bar">
            {optimizeError && (
              <div className="alert alert-danger" role="alert">
                <AlertCircle size={18} className="alert-icon" />
                <div className="alert-content">
                  <span className="alert-title">Optimization Failed</span>
                  <p className="alert-message">{optimizeError}</p>
                </div>
              </div>
            )}

            <div className="form-submit-buttons">
              <button
                type="submit"
                className="btn btn-primary btn-lg"
                disabled={optimizing}
                id="btn-optimize-route"
              >
                {optimizing ? (
                  <>
                    <LoadingSpinner text="Evaluating Route & Rates..." size={16} />
                  </>
                ) : (
                  <>
                    <Zap size={18} />
                    <span>Optimize Payment Route & Generate Quote</span>
                    <ArrowRight size={16} />
                  </>
                )}
              </button>
            </div>
          </div>
        </form>
      </Card>

      {/* Section 6: Optimization Results */}
      <div id="optimization-results-section" className="optimization-results-wrap">
        {!optimizationResult && !optimizing && (
          <Card className="results-placeholder-card">
            <EmptyState
              icon={Sparkles}
              title="Awaiting Route Optimization"
              description="Complete the transfer details and sender authentication above, then click 'Optimize Payment Route' to execute the Greedy Algorithm."
            />
          </Card>
        )}

        {optimizing && (
          <Card className="results-loading-card">
            <LoadingSpinner
              text="Evaluating correspondent banking corridors, FX spreads, and capacity limits..."
              center
            />
          </Card>
        )}

        {optimizationResult && !optimizing && (
          <>
            {/* Recommended Route Summary Card */}
            <div className="recommended-route-box">
              <div className="recommended-header">
                <div className="recommended-badge-row">
                  <Badge variant="primary" icon={Sparkles}>
                    Recommended Route
                  </Badge>
                  {optimizationResult.selectedRoute && (
                    <RiskBadge
                      level={
                        optimizationResult.selectedRoute.route.operationalRisk
                      }
                    />
                  )}
                  <span className="algorithm-tag">
                    Algorithm: {optimizationResult.algorithm || "Greedy"}
                  </span>
                </div>
                <h3 className="recommended-title">
                  {optimizationResult.selectedRoute
                    ? optimizationResult.selectedRoute.route.routeName
                    : "No Feasible Route Found"}
                </h3>
                <p className="recommended-explanation">
                  {optimizationResult.explanation}
                </p>
              </div>

              {optimizationResult.selectedRoute && (
                <div className="recommended-metrics-grid">
                  <div className="metric-tile">
                    <span className="metric-label">Sending Bank</span>
                    <span className="metric-val">
                      {optimizationResult.selectedRoute.route.sourceBank}
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">Correspondent Intermediary</span>
                    <span className="metric-val">
                      {optimizationResult.selectedRoute.route.intermediaryBanks
                        ? optimizationResult.selectedRoute.route.intermediaryBanks.join(
                            " → "
                          )
                        : optimizationResult.selectedRoute.route.routePath}
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">
                      Exchange Rate{" "}
                      <span className="demo-tag">demo data</span>
                    </span>
                    <span className="metric-val mono-val">
                      {Number(
                        optimizationResult.selectedRoute.route.fxRate
                      ).toFixed(2)}{" "}
                      INR/USD
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">Transfer Fee</span>
                    <span className="metric-val mono-val">
                      ₹
                      {Number(
                        optimizationResult.selectedRoute.costBreakdown
                          ?.transactionFee || 0
                      ).toLocaleString()}
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">
                      Est. Recipient Amount{" "}
                      <span className="demo-tag">illustrative</span>
                    </span>
                    <span className="metric-val highlight-val mono-val">
                      $
                      {Number(getCalculatedRecipientAmount()).toLocaleString(
                        undefined,
                        {
                          minimumFractionDigits: 2,
                          maximumFractionDigits: 2,
                        }
                      )}{" "}
                      {form.destinationCurrency}
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">Settlement Duration</span>
                    <span className="metric-val">
                      <Clock size={14} className="inline-icon" />
                      {
                        optimizationResult.selectedRoute.route
                          .estimatedSettlementTime
                      }{" "}
                      Hours
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">Optimization Score</span>
                    <span className="metric-val score-val">
                      95.0 / 100
                    </span>
                  </div>

                  <div className="metric-tile">
                    <span className="metric-label">Total Effective Cost</span>
                    <span className="metric-val mono-val">
                      ₹
                      {Number(
                        optimizationResult.effectiveCost || 0
                      ).toLocaleString(undefined, {
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2,
                      })}
                    </span>
                  </div>
                </div>
              )}
            </div>

            {/* Section 6B: Professional Route Comparison Table */}
            {optimizationResult.routes && (
              <Card
                title="Corridor Route Comparison"
                subtitle="Evaluated correspondent payment corridors ranked by algorithm constraints and effective cost"
                action={
                  <span className="badge badge-info">
                    {optimizationResult.feasibleRoutes ? optimizationResult.feasibleRoutes.length : 1} Feasible / {optimizationResult.routes.length} Evaluated
                  </span>
                }
              >
                <div className="table-responsive">
                  <table className="enterprise-table">
                    <thead>
                      <tr>
                        <th>Route Name</th>
                        <th>Correspondent / Payment Network</th>
                        <th>Estimated Cost</th>
                        <th>Settlement Time</th>
                        <th>Route Capacity</th>
                        <th>Operational Status</th>
                        <th>Selection</th>
                      </tr>
                    </thead>
                    <tbody>
                      {optimizationResult.routes.map((evRoute) => {
                        const r = evRoute.route;
                        const isSelected = evRoute.selected;
                        const isFeasible = evRoute.feasibility?.feasible;
                        const totalCost = evRoute.costBreakdown?.effectiveCost
                          ? evRoute.costBreakdown.effectiveCost
                          : Number(r.transactionFee || 0) + Number(r.intermediaryFee || 0);

                        return (
                          <tr
                            key={r.routeId}
                            className={`${isSelected ? "selected-row" : ""} ${!isFeasible ? "infeasible-row" : ""}`}
                          >
                            <td>
                              <div className="route-name-cell">
                                <span className="route-id-badge">{r.routeId}</span>
                                <div>
                                  <span className="route-title bold">{r.routeName}</span>
                                  {isSelected && (
                                    <span className="badge badge-primary badge-xs" style={{ marginLeft: "6px" }}>
                                      Selected
                                    </span>
                                  )}
                                </div>
                              </div>
                            </td>
                            <td className="path-cell">{r.routePath || (r.intermediaryBanks && r.intermediaryBanks.join(" → ")) || "Direct"}</td>
                            <td className="mono-cell bold">
                              ₹{Number(totalCost).toLocaleString()} INR
                            </td>
                            <td>
                              <span style={{ display: "inline-flex", alignItems: "center", gap: "4px" }}>
                                <Clock size={12} />
                                {r.estimatedSettlementTime} Hours
                              </span>
                            </td>
                            <td className="mono-cell">
                              {r.routeCapacity ? `₹${Number(r.routeCapacity).toLocaleString()}` : "Unlimited"}
                            </td>
                            <td>
                              <span
                                className={`badge ${r.operationalStatus === "OPERATIONAL" ? "badge-success" : "badge-warning"}`}
                              >
                                {r.operationalStatus || "OPERATIONAL"}
                              </span>
                            </td>
                            <td>
                              {isSelected ? (
                                <span className="badge badge-success">
                                  Selected Route
                                </span>
                              ) : isFeasible ? (
                                <span className="badge badge-secondary">
                                  Feasible
                                </span>
                              ) : (
                                <span className="badge badge-danger" title={evRoute.feasibility?.reason}>
                                  Infeasible
                                </span>
                              )}
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>

                {/* Dynamic Selection Reason from Backend */}
                {optimizationResult.explanation && (
                  <div
                    style={{
                      marginTop: "16px",
                      padding: "10px 14px",
                      background: "rgba(37, 99, 235, 0.06)",
                      border: "1px solid rgba(37, 99, 235, 0.18)",
                      borderRadius: "6px",
                      fontSize: "12px",
                      color: "#1e40af",
                      display: "flex",
                      alignItems: "center",
                      gap: "8px",
                    }}
                  >
                    <Sparkles size={14} className="text-primary flex-shrink-0" />
                    <span><strong>Reason for selection:</strong> {optimizationResult.explanation}</span>
                  </div>
                )}
              </Card>
            )}

            {/* Section 7: Settlement Options & Proceed Action */}
            {optimizationResult.selectedRoute && (
              <Card
                title="Select Settlement Speed & Alternatives"
                subtitle="Backend-provided delivery schedules and associated liquidity priority fees"
              >
                <div className="settlement-options-grid">
                  {settlementOptions.map((opt) => {
                    const isSelected =
                      selectedSettlement?.settlement === opt.settlement;
                    return (
                      <div
                        key={opt.settlement}
                        className={`settlement-option-card ${isSelected ? "selected" : ""}`}
                        onClick={() => setSelectedSettlement(opt)}
                      >
                        <div className="option-top">
                          <span className="option-name">{opt.settlement}</span>
                          <span className="option-days">
                            {opt.estimatedDays === 0
                              ? "Instant / Same Day"
                              : `${opt.estimatedDays} Business Day(s)`}
                          </span>
                        </div>
                        <p className="option-desc">{opt.description}</p>
                        <div className="option-bottom">
                          <span className="option-fee-label">Processing Fee:</span>
                          <span className="option-fee-val">
                            ₹{Number(opt.fee).toLocaleString()} {opt.feeCurrency}
                          </span>
                        </div>
                      </div>
                    );
                  })}
                </div>

                {/* Settlement Summary Before Confirmation */}
                <div className="settlement-summary-bar">
                  <div className="summary-col">
                    <span className="summary-label">Selected Speed:</span>
                    <span className="summary-val">
                      {selectedSettlement?.settlement || "Standard"}
                    </span>
                  </div>
                  <div className="summary-col">
                    <span className="summary-label">Settlement Fee:</span>
                    <span className="summary-val mono-val">
                      ₹
                      {Number(selectedSettlement?.fee || 0).toLocaleString()}{" "}
                      INR
                    </span>
                  </div>
                  <div className="summary-col">
                    <span className="summary-label">
                      Net Expected Recipient Amount:{" "}
                      <span className="demo-tag">illustrative</span>
                    </span>
                    <span className="summary-val highlight-val mono-val">
                      $
                      {Number(getCalculatedRecipientAmount()).toLocaleString(
                        undefined,
                        {
                          minimumFractionDigits: 2,
                          maximumFractionDigits: 2,
                        }
                      )}{" "}
                      {form.destinationCurrency}
                    </span>
                  </div>

                  <button
                    type="button"
                    className="btn btn-primary btn-md"
                    onClick={() => {
                      setSubmitError("");
                      setTxSuccessData(null);
                      setSandboxPayment(null);
                      setConfirmModalOpen(true);
                    }}
                    id="btn-proceed-settlement"
                  >
                    <FlaskConical size={16} />
                    <span>Proceed to Sandbox Confirm</span>
                    <ArrowRight size={16} />
                  </button>
                </div>
              </Card>
            )}

            {/* ─── Sandbox Status Panel ─────────────────────────────────── */}
            {sandboxPayment && (
              <Card
                title="Sandbox Payment Status"
                subtitle={sandboxPayment.sandboxLabel || "SANDBOX / SIMULATION — No real money transferred"}
              >
                <SandboxStatusPanel
                  sandboxPayment={sandboxPayment}
                  simulatingStatus={simulatingStatus}
                  simulateError={simulateError}
                  showStatusHistory={showStatusHistory}
                  onToggleHistory={() => setShowStatusHistory((v) => !v)}
                  onSimulate={handleSimulate}
                  onViewHistory={() => onNavigateTab("history")}
                />
              </Card>
            )}
          </>
        )}
      </div>

      {/* Confirmation Modal */}
      <Modal
        isOpen={confirmModalOpen}
        onClose={() => {
          if (!submittingTx) {
            setConfirmModalOpen(false);
          }
        }}
        title="Confirm Sandbox Cross-Border Payment"
        subtitle="Review simulated payment details before submitting to the mock sandbox provider"
        maxWidth="620px"
        footer={
          txSuccessData ? (
            <div className="modal-footer-success">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={handleReset}
              >
                Create Another Payment
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => {
                  setConfirmModalOpen(false);
                  onNavigateTab("history");
                }}
              >
                <span>View in Transaction History</span>
                <ArrowRight size={16} />
              </button>
            </div>
          ) : (
            <div className="modal-footer-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setConfirmModalOpen(false)}
                disabled={submittingTx}
              >
                Cancel
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleConfirmTransaction}
                disabled={submittingTx}
                id="btn-confirm-submit"
              >
                {submittingTx ? (
                  <LoadingSpinner text="Submitting to Sandbox..." size={16} />
                ) : (
                  <>
                    <FlaskConical size={16} />
                    <span>Submit Sandbox Payment</span>
                  </>
                )}
              </button>
            </div>
          )
        }
      >
        {txSuccessData ? (
          <SandboxSuccessModalContent txData={txSuccessData} />
        ) : (
          <div className="confirm-modal-content">
            {/* Compact Demo Notice */}
            <div style={{ marginBottom: "16px", display: "flex", justifyContent: "flex-end" }}>
              <span
                style={{
                  display: "inline-flex",
                  alignItems: "center",
                  gap: "5px",
                  padding: "3px 10px",
                  background: "#fef9c3",
                  border: "1px solid #fbbf24",
                  borderRadius: "6px",
                  fontSize: "11px",
                  fontWeight: 600,
                  color: "#92400e",
                }}
                title="DEMO MODE: No real funds transferred."
              >
                <Info size={12} />
                DEMO MODE — No real funds transferred
              </span>
            </div>

            {submitError && (
              <div className="alert alert-danger">
                <AlertCircle size={16} />
                <span>{submitError}</span>
              </div>
            )}

            <div className="confirm-summary-grid">
              <div className="confirm-tile">
                <span className="label">Transfer Principal</span>
                <span className="val bold">
                  ₹{Number(form.amount).toLocaleString()} {form.sourceCurrency}
                </span>
              </div>

              <div className="confirm-tile">
                <span className="label">
                  Est. Recipient{" "}
                  <span className="demo-tag">illustrative</span>
                </span>
                <span className="val bold highlight-val">
                  ${Number(getCalculatedRecipientAmount()).toLocaleString()}{" "}
                  {form.destinationCurrency}
                </span>
              </div>

              <div className="confirm-tile">
                <span className="label">Destination Country</span>
                <span className="val">{form.destinationCountry}</span>
              </div>

              <div className="confirm-tile">
                <span className="label">Settlement Speed</span>
                <span className="val">
                  {selectedSettlement?.settlement || "Standard"}
                </span>
              </div>

              <div className="confirm-tile">
                <span className="label">Assigned Route</span>
                <span className="val">
                  {optimizationResult?.selectedRoute?.route?.routeName}
                </span>
              </div>

              <div className="confirm-tile">
                <span className="label">Total Processing Fee</span>
                <span className="val bold mono-val">
                  ₹{Number(selectedSettlement?.fee || 0).toLocaleString()} INR
                </span>
              </div>

              <div className="confirm-tile">
                <span className="label">FX Rate</span>
                <span className="val mono-val">
                  {Number(
                    optimizationResult?.selectedRoute?.route?.fxRate || 83.1
                  ).toFixed(2)}{" "}
                  INR/USD{" "}
                  <span className="demo-tag">demo rate</span>
                </span>
              </div>

              <div className="confirm-tile">
                <span className="label">Payment Purpose</span>
                <span className="val">{form.paymentPurpose}</span>
              </div>
            </div>

            {/* Masked Sender & US Recipient Summary */}
            <div className="masked-auth-box">
              <span className="masked-auth-title">
                Sender & US Destination Account Summary:
              </span>
              <div className="masked-auth-grid">
                <div>
                  <span className="sub-label">Sender:</span>
                  <span className="mono-sub">{form.senderName}</span>
                </div>
                <div>
                  <span className="sub-label">Source Account:</span>
                  <span className="mono-sub">{form.senderAccountRef}</span>
                </div>
                <div>
                  <span className="sub-label">Sender PAN:</span>
                  <span className="mono-sub">{maskPan(form.senderPan)} (Demo)</span>
                </div>
                <div>
                  <span className="sub-label">Recipient Legal Name:</span>
                  <span className="mono-sub">{form.recipientName} ({form.recipientType})</span>
                </div>
                <div>
                  <span className="sub-label">US Bank Name:</span>
                  <span className="mono-sub">{form.recipientBankName}</span>
                </div>
                <div>
                  <span className="sub-label">ABA Routing Transit:</span>
                  <span className="mono-sub">{maskRouting(form.recipientRoutingNumber)}</span>
                </div>
                <div>
                  <span className="sub-label">US Account Number:</span>
                  <span className="mono-sub">{maskSensitiveAccount(form.recipientAccountNumber)}</span>
                </div>
                <div>
                  <span className="sub-label">Payout Mechanism:</span>
                  <span className="mono-sub">{form.payoutMethod}</span>
                </div>
              </div>
            </div>

            <div style={{ marginTop: "12px", fontSize: "11px", color: "#64748b", textAlign: "right" }}>
              DEMO MODE — No real funds transferred
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
}

// ─── Sandbox Status Panel Component ────────────────────────────────────────

function SandboxStatusPanel({
  sandboxPayment,
  simulatingStatus,
  simulateError,
  showStatusHistory,
  onToggleHistory,
  onSimulate,
  onViewHistory,
}) {
  const statusConfig = getSandboxStatusConfig(sandboxPayment.status);
  const StatusIcon = statusConfig.icon;
  const isTerminal =
    sandboxPayment.status === "SANDBOX_COMPLETED" ||
    sandboxPayment.status === "SANDBOX_FAILED";

  return (
    <div className="sandbox-status-panel">
      {/* Status Hero */}
      <div
        className="sandbox-status-hero"
        style={{
          background: statusConfig.bg,
          borderColor: statusConfig.border,
          color: statusConfig.color,
        }}
      >
        <StatusIcon size={28} />
        <div className="sandbox-status-hero-text">
          <span className="sandbox-status-label">{statusConfig.label}</span>
          <span className="sandbox-ref-code">{sandboxPayment.paymentReference}</span>
        </div>
        <span className="sandbox-provider-badge">
          {sandboxPayment.sandboxProvider || sandboxPayment.sandboxLabel}
        </span>
      </div>

      {/* Payment Summary */}
      <div className="sandbox-payment-summary">
        <div className="sbx-summary-row">
          <span className="sbx-label">Amount Submitted</span>
          <span className="sbx-val mono-val">
            ₹{Number(sandboxPayment.amountInr || 0).toLocaleString()} INR
          </span>
        </div>
        <div className="sbx-summary-row">
          <span className="sbx-label">
            Illustrative Recipient <span className="demo-tag">demo</span>
          </span>
          <span className="sbx-val mono-val highlight-val">
            ${Number(sandboxPayment.recipientAmountUsd || 0).toLocaleString(undefined, {
              minimumFractionDigits: 2,
              maximumFractionDigits: 2,
            })}{" "}
            USD
          </span>
        </div>
        <div className="sbx-summary-row">
          <span className="sbx-label">Route</span>
          <span className="sbx-val">{sandboxPayment.routeName}</span>
        </div>
        <div className="sbx-summary-row">
          <span className="sbx-label">Settlement</span>
          <span className="sbx-val">{sandboxPayment.settlement}</span>
        </div>
      </div>

      {/* Automatic Simulation In-Flight Notice — Normal Customer Flow */}
      {!isTerminal && (
        <div
          className="sandbox-auto-simulation-card"
          style={{
            padding: "16px",
            background: "rgba(59, 130, 246, 0.08)",
            border: "1px solid rgba(59, 130, 246, 0.25)",
            borderRadius: "8px",
            margin: "16px 0",
            display: "flex",
            alignItems: "center",
            gap: "12px",
          }}
        >
          <LoadingSpinner size={20} text="" />
          <div style={{ flex: 1 }}>
            <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
              <strong style={{ fontSize: "13px", color: "#1e40af" }}>
                Automatic Simulation In Progress
              </strong>
              <span className="demo-tag" style={{ fontSize: "10px", padding: "1px 6px" }}>
                MOCK_SIMULATION
              </span>
            </div>
            <p style={{ margin: "4px 0 0", fontSize: "12px", color: "#3b82f6", lineHeight: 1.4 }}>
              The backend mock provider is automatically processing this transfer in the background. The status will transition to its terminal demo outcome automatically without manual button clicks. Polling MongoDB...
            </p>
          </div>
        </div>
      )}

      {/* Optional Developer Test Tools (Collapsed Accordion — Separated from Normal Flow) */}
      {!isTerminal && (
        <details
          className="developer-tools-accordion"
          style={{
            margin: "12px 0",
            border: "1px dashed #cbd5e1",
            borderRadius: "6px",
            padding: "8px 12px",
            background: "#f8fafc",
          }}
        >
          <summary
            style={{
              cursor: "pointer",
              fontSize: "12px",
              color: "#64748b",
              fontWeight: 600,
              display: "flex",
              alignItems: "center",
              gap: "6px",
              userSelect: "none",
            }}
          >
            <FlaskConical size={13} />
            <span>Developer Test Tools (Optional Manual Override)</span>
          </summary>
          <div style={{ marginTop: "10px", borderTop: "1px solid #e2e8f0", paddingTop: "8px" }}>
            <p className="simulate-controls-desc" style={{ fontSize: "11px", color: "#64748b", margin: "0 0 8px" }}>
              For development testing only: immediately force transition to a terminal state instead of awaiting automatic background timer.
            </p>
            <div className="simulate-buttons" style={{ display: "flex", gap: "8px" }}>
              <button
                type="button"
                className="btn btn-success btn-sm"
                onClick={() => onSimulate("SANDBOX_COMPLETED")}
                disabled={simulatingStatus}
                id="btn-simulate-success"
              >
                {simulatingStatus ? (
                  <LoadingSpinner size={13} text="Simulating..." />
                ) : (
                  <>
                    <CheckCircle2 size={13} />
                    <span>Force Success</span>
                  </>
                )}
              </button>
              <button
                type="button"
                className="btn btn-danger btn-sm"
                onClick={() => onSimulate("SANDBOX_FAILED")}
                disabled={simulatingStatus}
                id="btn-simulate-failure"
              >
                {simulatingStatus ? (
                  <LoadingSpinner size={13} text="Simulating..." />
                ) : (
                  <>
                    <XCircle size={13} />
                    <span>Force Failure</span>
                  </>
                )}
              </button>
            </div>
            {simulateError && (
              <div className="alert alert-danger" style={{ marginTop: "8px", fontSize: "11px" }}>
                <AlertCircle size={13} />
                <span>{simulateError}</span>
              </div>
            )}
          </div>
        </details>
      )}

      {/* Terminal State Notice */}
      {isTerminal && (
        <div
          className="sandbox-terminal-notice"
          style={{ borderColor: statusConfig.border, background: statusConfig.bg }}
        >
          <StatusIcon size={16} style={{ color: statusConfig.color }} />
          <div>
            <strong style={{ color: statusConfig.color }}>
              {sandboxPayment.status === "SANDBOX_COMPLETED"
                ? "Simulated settlement acknowledged"
                : "Simulated payment failed"}
            </strong>
            <p>
              {sandboxPayment.status === "SANDBOX_COMPLETED"
                ? "The mock provider has returned a SANDBOX_COMPLETED status. This is a demo event — no real bank account has been credited."
                : "The mock provider returned a SANDBOX_FAILED status. No real debit has occurred. This demonstrates a failure scenario."}
            </p>
          </div>
        </div>
      )}

      {/* Provider Message */}
      {sandboxPayment.providerMessage && (
        <div className="sandbox-provider-msg">
          <Info size={14} />
          <span>{sandboxPayment.providerMessage}</span>
        </div>
      )}

      {/* Status History Toggle */}
      {sandboxPayment.statusHistory && sandboxPayment.statusHistory.length > 0 && (
        <div className="sandbox-history-section">
          <button
            className="sandbox-history-toggle"
            onClick={onToggleHistory}
          >
            <Clock size={14} />
            <span>Status History ({sandboxPayment.statusHistory.length} event{sandboxPayment.statusHistory.length !== 1 ? "s" : ""})</span>
            {showStatusHistory ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
          </button>

          {showStatusHistory && (
            <div className="sandbox-history-list">
              {sandboxPayment.statusHistory.map((evt, i) => {
                const evtConfig = getSandboxStatusConfig(evt.status);
                const EvtIcon = evtConfig.icon;
                return (
                  <div key={i} className="sandbox-history-event">
                    <div
                      className="sbx-hist-icon"
                      style={{ color: evtConfig.color }}
                    >
                      <EvtIcon size={14} />
                    </div>
                    <div className="sbx-hist-body">
                      <div className="sbx-hist-meta">
                        <span
                          className="sbx-hist-status"
                          style={{ color: evtConfig.color }}
                        >
                          {evtConfig.label}
                        </span>
                        <span className="sbx-hist-ts">
                          {evt.timestamp
                            ? new Date(evt.timestamp).toLocaleTimeString()
                            : ""}
                        </span>
                      </div>
                      <p className="sbx-hist-msg">{evt.message}</p>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* Navigation */}
      <div className="sandbox-nav-actions">
        <button
          className="btn btn-secondary btn-sm"
          onClick={onViewHistory}
        >
          <ArrowRight size={14} />
          <span>View in Transaction History</span>
        </button>
      </div>
    </div>
  );
}

// ─── Banking-Style Payment Order Modal Content ──────────────────────────────

function SandboxSuccessModalContent({ txData }) {
  const formatDateTime = (d) => {
    if (!d) return "—";
    try {
      return new Date(d).toLocaleString("en-US", {
        month: "short",
        day: "numeric",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit",
      });
    } catch {
      return String(d);
    }
  };

  // Status timeline events - clean, deduplicated, chronological
  const rawEvents = txData.statusHistory || [];
  const events = [];
  const seen = new Set();
  for (const evt of rawEvents) {
    const key = `${evt.status}_${evt.timestamp || ""}`;
    if (!seen.has(key)) {
      seen.add(key);
      events.push(evt);
    }
  }
  if (events.length === 0) {
    events.push({
      status: txData.status || "PROCESSING",
      timestamp: txData.submittedAt || txData.createdAt || new Date().toISOString(),
      message: "Payment order accepted by gateway in PROCESSING state",
      eventSource: "SIMULATION",
    });
  }
  // Sort oldest first (chronological)
  events.sort((a, b) => new Date(a.timestamp || 0) - new Date(b.timestamp || 0));

  return (
    <div className="payment-order-modal">
      {/* Header bar: Reference, Status & Mode */}
      <div className="pom-header">
        <div className="pom-ref-col">
          <span className="pom-label">Payment Reference</span>
          <span className="pom-ref-code mono-cell bold">{txData.paymentReference || "—"}</span>
        </div>
        <div className="pom-status-group">
          <StatusBadge status={txData.status || "PROCESSING"} />
          <span className="pom-mode-tag">
            {txData.environmentMode || "MOCK_SIMULATION"}
          </span>
        </div>
      </div>

      {/* Grid: Financial & Routing Parameters */}
      <div className="pom-section-heading">Transaction Overview</div>
      <div className="pom-grid-2col">
        <div className="pom-item">
          <span className="pom-item-label">Source Currency & Amount</span>
          <span className="pom-item-val bold">
            ₹{Number(txData.amountInr || txData.amount || 0).toLocaleString()} {txData.fromCurrency || "INR"}
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Destination Currency & Est. Amount</span>
          <span className="pom-item-val bold highlight-val">
            ${Number(txData.recipientAmountUsd || txData.recipientAmount || 0).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })} {txData.toCurrency || "USD"}
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Exchange Rate</span>
          <span className="pom-item-val mono-cell">
            {Number(txData.exchangeRate || txData.fxRate || 83.10).toFixed(2)} INR/USD
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Transfer Fee</span>
          <span className="pom-item-val mono-cell">
            ₹{Number(txData.transferFee || 0).toLocaleString()} INR
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Payment Route</span>
          <span className="pom-item-val bold">
            {txData.routeName || txData.route || "Correspondent Bank"}
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Settlement Method</span>
          <span className="pom-item-val">
            {txData.payoutMethod || txData.settlement || "FEDWIRE"}
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Provider Name</span>
          <span className="pom-item-val">
            {txData.sandboxProvider || txData.providerName || "Local Mock Simulation Provider"}
          </span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Environment Mode</span>
          <span className="pom-item-val mono-cell">
            {txData.environmentMode || "MOCK_SIMULATION"}
          </span>
        </div>
      </div>

      {/* Parties: Sender & Beneficiary (Masked) */}
      <div className="pom-section-heading">Parties (Sender & Beneficiary - Masked)</div>
      <div className="pom-grid-2col">
        <div className="pom-item">
          <span className="pom-item-label">Sender Legal Name</span>
          <span className="pom-item-val">{txData.senderName || "Acme Corp India Private Limited"}</span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Sender Account Ref</span>
          <span className="pom-item-val mono-cell">{txData.senderAccountRef || "••••••••4321"}</span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Beneficiary Legal Name</span>
          <span className="pom-item-val bold">{txData.recipientName || txData.beneficiaryName || "TechForward Global LLC"}</span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Beneficiary US Bank</span>
          <span className="pom-item-val">{txData.recipientBankName || txData.destinationBank || "JPMorgan Chase Bank, N.A."}</span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Masked Account Number</span>
          <span className="pom-item-val mono-cell">{txData.maskedAccountNumber || "••••-••••-9012"}</span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Masked Routing Number (ABA)</span>
          <span className="pom-item-val mono-cell">{txData.maskedRoutingNumber || "021•••••1"}</span>
        </div>
      </div>

      {/* Timestamps */}
      <div className="pom-section-heading">Lifecycle Timestamps</div>
      <div className="pom-grid-2col">
        <div className="pom-item">
          <span className="pom-item-label">Created Date</span>
          <span className="pom-item-val">{formatDateTime(txData.submittedAt || txData.createdAt)}</span>
        </div>
        <div className="pom-item">
          <span className="pom-item-label">Updated Date</span>
          <span className="pom-item-val">{formatDateTime(txData.updatedAt || txData.settledAt || txData.failedAt || txData.submittedAt || txData.createdAt)}</span>
        </div>
      </div>

      {/* Chronological Payment Status Timeline */}
      <div className="pom-section-heading">Payment Status Timeline</div>
      <div className="pom-timeline">
        {events.map((evt, idx) => {
          const isComp = evt.status === "SANDBOX_COMPLETED" || evt.status === "COMPLETED";
          const isFail = evt.status === "SANDBOX_FAILED" || evt.status === "FAILED";
          const statusClass = isComp ? "timeline-completed" : isFail ? "timeline-failed" : "timeline-processing";
          const isSimulated = !evt.eventSource || evt.eventSource.toUpperCase().includes("SIM");

          return (
            <div key={idx} className={`pom-timeline-step ${statusClass}`}>
              <div className="pom-timeline-dot">
                {isComp ? <CheckCircle2 size={14} /> : isFail ? <XCircle size={14} /> : <CircleDashed size={14} className="animate-spin" />}
              </div>
              <div className="pom-timeline-content">
                <div className="pom-timeline-row">
                  <span className="pom-timeline-status bold">{evt.status}</span>
                  <span className="pom-timeline-time">{formatDateTime(evt.timestamp)}</span>
                  <span className={`pom-timeline-source ${isSimulated ? "tag-sim" : "tag-live"}`}>
                    {isSimulated ? "SIMULATED EVENT" : "EXTERNAL PROVIDER"}
                  </span>
                </div>
                {evt.message && <p className="pom-timeline-msg">{evt.message}</p>}
              </div>
            </div>
          );
        })}
      </div>

      {/* Single Compact Demo Indicator */}
      <div className="pom-demo-badge-wrap" style={{ marginTop: "16px", display: "flex", justifyContent: "flex-end" }}>
        <span
          className="demo-mode-badge"
          title="MOCK_SIMULATION: Running simulated transactions in demo mode."
          style={{
            display: "inline-flex",
            alignItems: "center",
            gap: "5px",
            padding: "3px 10px",
            background: "#fef9c3",
            border: "1px solid #fbbf24",
            borderRadius: "6px",
            fontSize: "11px",
            fontWeight: 600,
            color: "#92400e",
          }}
        >
          <Info size={12} />
          DEMO MODE — No real funds transferred
        </span>
      </div>
    </div>
  );
}
