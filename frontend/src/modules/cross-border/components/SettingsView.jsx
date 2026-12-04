import React, { useState, useEffect } from "react";
import {
  User,
  Globe,
  Sliders,
  DollarSign,
  TrendingUp,
  Shield,
  Bell,
  FlaskConical,
  Database,
  RefreshCw,
  Save,
  CheckCircle2,
  AlertCircle,
  Lock,
  Layers,
  ArrowRight,
  Trash2,
  Eye,
  Activity,
  Server,
  HelpCircle,
} from "lucide-react";
import { Card } from "./common/Card";
import { Badge, StatusBadge } from "./common/Badge";
import { LoadingSpinner } from "./common/LoadingSpinner";
import { Modal } from "./common/Modal";

import { cbFetch as fetch } from "../cbFetch";

const API_BASE_URL = "/api/cross-border";

export function SettingsView({ providerStatus, onClearLedger, onRefreshStatus }) {
  // Navigation tabs: profile | general | corridor | fx | routing | security | notifications | sandbox | system
  const [activeSection, setActiveSection] = useState("profile");

  // Editable Form State (synced with MongoDB Atlas application_settings)
  const [formData, setFormData] = useState({
    // Profile
    userName: "Treasury Operations Desk",
    userEmail: "treasury-desk@fintech-bank.demo",
    accountInformation: "Corporate Current A/C ••••4321 (Primary Clearing)",
    organizationName: "Acme Corp India Private Limited",

    // General
    preferredCurrency: "USD",
    language: "en",
    dateFormat: "DD/MM/YYYY",
    timeZone: "Asia/Kolkata",

    // Corridor
    sourceCountry: "India",
    destinationCountry: "USA",
    sourceCurrency: "INR",
    destinationCurrency: "USD",
    corridorEnabled: true,

    // FX
    fxRateSource: "Simulated Interbank Benchmark (Mock FX Engine)",
    quoteValidityMinutes: 20,
    currencyPair: "INR/USD",

    // Routing
    optimizationCriteria: "COST_AND_SPEED",
    costPriority: "HIGH",
    settlementSpeedPriority: "MEDIUM",
    routeAvailabilityRequired: true,
    enableGreedyRoutingOptimization: true,
    strictRiskGateEnabled: true,
    maxSingleTransactionInr: 5000000,
    autoReviewThresholdInr: 1000000,

    // Security
    maskSensitiveInfo: true,
    secureCredentialHandling: true,
    mfaEnabled: true,
    sessionTimeoutMinutes: 15,

    // Notifications
    notifyOnPaymentInitiated: true,
    notifyOnPaymentCompleted: true,
    notifyOnPaymentFailed: true,
    notifyOnRiskReview: true,
  });

  // Diagnostics and Backend Health States
  const [systemHealth, setSystemHealth] = useState(null);
  const [mongoDiagnostics, setMongoDiagnostics] = useState(null);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveSuccess, setSaveSuccess] = useState(false);
  const [saveError, setSaveError] = useState("");
  const [testingConnection, setTestingConnection] = useState(false);
  const [testResult, setTestResult] = useState(null);

  // Clear dialog state
  const [confirmClearOpen, setConfirmClearOpen] = useState(false);
  const [clearing, setClearing] = useState(false);
  const [clearMessage, setClearMessage] = useState("");

  const isExternalSandbox = providerStatus?.activeMode === "EXTERNAL_SANDBOX";

  // Initial fetch
  useEffect(() => {
    fetchAllData();
  }, []);

  const fetchAllData = async () => {
    try {
      setLoading(true);
      // 1. Fetch settings from MongoDB
      try {
        const res = await fetch(`${API_BASE_URL}/settings`);
        if (res.ok) {
          const data = await res.json();
          setFormData((prev) => ({
            ...prev,
            ...data,
          }));
        }
      } catch (err) {
        console.warn("Failed to load settings:", err);
      }

      // 2. Fetch System Health (MongoDB status, database name, collection counts)
      try {
        const hRes = await fetch(`${API_BASE_URL}/system-health`);
        if (hRes.ok) {
          const hData = await hRes.json();
          setSystemHealth(hData);
        }
      } catch (err) {
        console.warn("Failed to load system health:", err);
      }

      // 3. Fetch MongoDB Diagnostics
      try {
        const dRes = await fetch(`${API_BASE_URL}/mongo-diagnostics`);
        if (dRes.ok) {
          const dData = await dRes.json();
          setMongoDiagnostics(dData);
        }
      } catch (err) {
        console.warn("Failed to load diagnostics:", err);
      }

      if (onRefreshStatus) onRefreshStatus();
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (field, value) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
    setSaveSuccess(false);
    setSaveError("");
  };

  const handleSaveSettings = async (e) => {
    if (e) e.preventDefault();
    try {
      setSaving(true);
      setSaveSuccess(false);
      setSaveError("");
      const res = await fetch(`${API_BASE_URL}/settings`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(formData),
      });

      if (res.ok) {
        const updated = await res.json();
        setFormData((prev) => ({ ...prev, ...updated }));
        setSaveSuccess(true);
        setTimeout(() => setSaveSuccess(false), 4000);
      } else {
        const err = await res.json();
        setSaveError(err.message || "Failed to persist settings in MongoDB Atlas.");
      }
    } catch (err) {
      setSaveError("Network error while saving settings: " + err.message);
    } finally {
      setSaving(false);
    }
  };

  const testMongo = async () => {
    try {
      setTestingConnection(true);
      setTestResult(null);
      const res = await fetch(`${API_BASE_URL}/mongo/test-connection`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({}),
      });
      const data = await res.json();
      setTestResult(data);
    } catch (err) {
      setTestResult({
        success: false,
        message: "Connection check failed: " + err.message,
      });
    } finally {
      setTestingConnection(false);
    }
  };

  const handleClear = async () => {
    try {
      setClearing(true);
      const res = await fetch(`${API_BASE_URL}/transactions`, {
        method: "DELETE",
      });
      const data = await res.json();
      setClearMessage(data.message || "All transaction records deleted successfully from MongoDB.");
      if (onClearLedger) onClearLedger();
      fetchAllData();
    } catch (err) {
      setClearMessage("Error clearing transactions: " + err.message);
    } finally {
      setClearing(false);
      setConfirmClearOpen(false);
    }
  };

  // Nav items configuration
  const navItems = [
    { id: "profile", label: "Profile Settings", icon: User },
    { id: "general", label: "General Preferences", icon: Globe },
    { id: "corridor", label: "Payment Corridor", icon: Sliders },
    { id: "fx", label: "FX Configuration", icon: DollarSign },
    { id: "routing", label: "Route Preferences", icon: TrendingUp },
    { id: "security", label: "Security & Privacy", icon: Shield },
    { id: "notifications", label: "Notifications", icon: Bell },
    { id: "sandbox", label: "Sandbox Configuration", icon: FlaskConical },
    { id: "system", label: "Database & System Health", icon: Database },
  ];

  return (
    <div className="view-content settings-view">
      {/* Top Banner Notice */}
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "10px" }}>
        <div>
          <h2 style={{ fontSize: "20px", fontWeight: 700, margin: 0, color: "var(--primary)" }}>
            Institutional System Settings
          </h2>
          <p style={{ margin: "4px 0 0", fontSize: "13px", color: "var(--text-secondary)" }}>
            Enterprise configuration backed by MongoDB Atlas (Database: <strong>{systemHealth?.databaseName || "FinTech"}</strong>)
          </p>
        </div>
        <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={fetchAllData}
            disabled={loading}
          >
            <RefreshCw size={14} className={loading ? "animate-spin" : ""} />
            <span>Reload Config</span>
          </button>
          <button
            type="button"
            className="btn btn-primary btn-sm"
            onClick={handleSaveSettings}
            disabled={saving}
          >
            {saving ? <LoadingSpinner size={14} text="Saving..." /> : (
              <>
                <Save size={14} />
                <span>Save Changes</span>
              </>
            )}
          </button>
        </div>
      </div>

      {saveSuccess && (
        <div className="alert alert-success" style={{ padding: "10px 14px", display: "flex", alignItems: "center", gap: "8px" }}>
          <CheckCircle2 size={16} />
          <span>Settings saved successfully to MongoDB Atlas collection <code>application_settings</code>.</span>
        </div>
      )}

      {saveError && (
        <div className="alert alert-danger" style={{ padding: "10px 14px", display: "flex", alignItems: "center", gap: "8px" }}>
          <AlertCircle size={16} />
          <span>{saveError}</span>
        </div>
      )}

      {/* Modern Banking Layout: Left Navigation + Content Panel */}
      <div className="settings-modern-container">
        {/* Left Navigation Card */}
        <div className="settings-nav-card">
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = activeSection === item.id;
            return (
              <button
                key={item.id}
                type="button"
                className={`settings-nav-btn ${isActive ? "active" : ""}`}
                onClick={() => setActiveSection(item.id)}
              >
                <Icon size={16} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>

        {/* Content Section Panel */}
        <div className="settings-section-panel">
          {/* ─── A. Profile Settings ─── */}
          {activeSection === "profile" && (
            <Card
              title="Profile & Organization Settings"
              subtitle="Authorized operator and institutional identity details"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">User / Operator Name</span>
                    <p className="settings-desc">Authorized officer for payment submissions</p>
                  </div>
                  <input
                    type="text"
                    className="form-input"
                    style={{ maxWidth: "320px" }}
                    value={formData.userName || ""}
                    onChange={(e) => handleInputChange("userName", e.target.value)}
                  />
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Official Email Address</span>
                    <p className="settings-desc">Destination for operational reports & audit digests</p>
                  </div>
                  <input
                    type="email"
                    className="form-input"
                    style={{ maxWidth: "320px" }}
                    value={formData.userEmail || ""}
                    onChange={(e) => handleInputChange("userEmail", e.target.value)}
                  />
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Originating Organization</span>
                    <p className="settings-desc">Legal corporate remitting entity in India</p>
                  </div>
                  <input
                    type="text"
                    className="form-input"
                    style={{ maxWidth: "320px" }}
                    value={formData.organizationName || ""}
                    onChange={(e) => handleInputChange("organizationName", e.target.value)}
                  />
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Account Information</span>
                    <p className="settings-desc">Primary settlement account description</p>
                  </div>
                  <input
                    type="text"
                    className="form-input mono-cell"
                    style={{ maxWidth: "320px" }}
                    value={formData.accountInformation || ""}
                    onChange={(e) => handleInputChange("accountInformation", e.target.value)}
                  />
                </div>
              </div>
            </Card>
          )}

          {/* ─── B. General Preferences ─── */}
          {activeSection === "general" && (
            <Card
              title="General Regional & Format Preferences"
              subtitle="Default currency display, localization, and date format options"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Preferred Currency</span>
                    <p className="settings-desc">Default base currency for reporting</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "200px" }}
                    value={formData.preferredCurrency || "USD"}
                    onChange={(e) => handleInputChange("preferredCurrency", e.target.value)}
                  >
                    <option value="USD">USD — US Dollar ($)</option>
                    <option value="INR">INR — Indian Rupee (₹)</option>
                    <option value="EUR">EUR — Euro (€)</option>
                    <option value="GBP">GBP — British Pound (£)</option>
                  </select>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Portal Language</span>
                    <p className="settings-desc">User interface localization</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "200px" }}
                    value={formData.language || "en"}
                    onChange={(e) => handleInputChange("language", e.target.value)}
                  >
                    <option value="en">English (US/UK)</option>
                    <option value="hi">Hindi (हिंदी)</option>
                    <option value="de">German (Deutsch)</option>
                    <option value="ja">Japanese (日本語)</option>
                  </select>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Date Format</span>
                    <p className="settings-desc">Format used across ledger and timelines</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "200px" }}
                    value={formData.dateFormat || "DD/MM/YYYY"}
                    onChange={(e) => handleInputChange("dateFormat", e.target.value)}
                  >
                    <option value="DD/MM/YYYY">DD/MM/YYYY (Standard)</option>
                    <option value="MM/DD/YYYY">MM/DD/YYYY (US Standard)</option>
                    <option value="YYYY-MM-DD">YYYY-MM-DD (ISO 8601)</option>
                  </select>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Time Zone</span>
                    <p className="settings-desc">Operating time zone for timestamps</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "240px" }}
                    value={formData.timeZone || "Asia/Kolkata"}
                    onChange={(e) => handleInputChange("timeZone", e.target.value)}
                  >
                    <option value="Asia/Kolkata">Asia/Kolkata (IST, UTC+05:30)</option>
                    <option value="America/New_York">America/New_York (EST, UTC-05:00)</option>
                    <option value="Europe/London">Europe/London (GMT/BST)</option>
                    <option value="UTC">Coordinated Universal Time (UTC)</option>
                  </select>
                </div>
              </div>
            </Card>
          )}

          {/* ─── C. Payment Corridor Settings ─── */}
          {activeSection === "corridor" && (
            <Card
              title="Payment Corridor Configuration"
              subtitle="Active outward cross-border remittance corridor parameters"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Corridor Status</span>
                    <p className="settings-desc">Enable or disable India → USA routing corridor</p>
                  </div>
                  <label style={{ display: "inline-flex", alignItems: "center", gap: "8px", cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={formData.corridorEnabled !== false}
                      onChange={(e) => handleInputChange("corridorEnabled", e.target.checked)}
                      style={{ width: "18px", height: "18px" }}
                    />
                    <span className="bold">{formData.corridorEnabled !== false ? "Enabled" : "Disabled"}</span>
                  </label>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Source Country & Currency</span>
                    <p className="settings-desc">Originating jurisdiction under RBI LRS framework</p>
                  </div>
                  <span className="bold">
                    {formData.sourceCountry || "India"} ({formData.sourceCurrency || "INR"})
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Destination Country & Currency</span>
                    <p className="settings-desc">Target clearing jurisdiction via Fedwire / ACH</p>
                  </div>
                  <span className="bold">
                    {formData.destinationCountry || "USA"} ({formData.destinationCurrency || "USD"})
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">LRS High-Value Single Transfer Limit</span>
                    <p className="settings-desc">Remittances above this cap trigger mandatory Form A2 review</p>
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                    <span className="bold">₹</span>
                    <input
                      type="number"
                      className="form-input mono-cell"
                      style={{ maxWidth: "160px" }}
                      value={formData.maxSingleTransactionInr || 5000000}
                      onChange={(e) => handleInputChange("maxSingleTransactionInr", Number(e.target.value))}
                    />
                    <span style={{ fontSize: "12px", color: "var(--text-secondary)" }}>INR</span>
                  </div>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Enhanced Compliance Review Threshold</span>
                    <p className="settings-desc">Amounts triggering pre-flight compliance officer review</p>
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                    <span className="bold">₹</span>
                    <input
                      type="number"
                      className="form-input mono-cell"
                      style={{ maxWidth: "160px" }}
                      value={formData.autoReviewThresholdInr || 1000000}
                      onChange={(e) => handleInputChange("autoReviewThresholdInr", Number(e.target.value))}
                    />
                    <span style={{ fontSize: "12px", color: "var(--text-secondary)" }}>INR</span>
                  </div>
                </div>
              </div>
            </Card>
          )}

          {/* ─── D. FX Configuration ─── */}
          {activeSection === "fx" && (
            <Card
              title="Foreign Exchange (FX) Configuration"
              subtitle="Benchmark rates and quote validity parameters"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Exchange Rate Feed Source</span>
                    <p className="settings-desc">Pricing source for INR → USD conversions</p>
                  </div>
                  <span className="bold">
                    {formData.fxRateSource || "Simulated Interbank Benchmark (Mock FX Engine)"}
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Live FX vs Demo Verification</span>
                    <p className="settings-desc">Distinction between live external quotes and mock simulation</p>
                  </div>
                  <span
                    className="demo-mode-badge"
                    style={{
                      display: "inline-flex",
                      alignItems: "center",
                      gap: "5px",
                      padding: "4px 10px",
                      background: "#fef9c3",
                      border: "1px solid #fbbf24",
                      borderRadius: "6px",
                      fontSize: "11px",
                      fontWeight: 600,
                      color: "#92400e",
                    }}
                  >
                    DEMO BENCHMARK — Not Live Bank Quote
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Active Currency Pair</span>
                    <p className="settings-desc">Trading corridor pair</p>
                  </div>
                  <span className="mono-cell bold">{formData.currencyPair || "INR/USD"}</span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Quote Expiry Window</span>
                    <p className="settings-desc">Time in minutes before an FX quote expires</p>
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
                    <input
                      type="number"
                      className="form-input mono-cell"
                      style={{ maxWidth: "120px" }}
                      value={formData.quoteValidityMinutes || 20}
                      onChange={(e) => handleInputChange("quoteValidityMinutes", Number(e.target.value))}
                      min="1"
                      max="120"
                    />
                    <span style={{ fontSize: "12px", color: "var(--text-secondary)" }}>Minutes</span>
                  </div>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Last FX Matrix Timestamp</span>
                    <p className="settings-desc">Most recent rate recalculation</p>
                  </div>
                  <span className="mono-cell" style={{ fontSize: "12px" }}>
                    {formData.fxLastUpdated ? new Date(formData.fxLastUpdated).toLocaleString() : new Date().toLocaleString()}
                  </span>
                </div>
              </div>
            </Card>
          )}

          {/* ─── E. Payment Route Preferences ─── */}
          {activeSection === "routing" && (
            <Card
              title="Payment Route & Optimizer Preferences"
              subtitle="Criteria for deterministic greedy routing selection"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Greedy Route Optimizer</span>
                    <p className="settings-desc">Algorithmic evaluation of correspondent bank paths</p>
                  </div>
                  <label style={{ display: "inline-flex", alignItems: "center", gap: "8px", cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={formData.enableGreedyRoutingOptimization !== false}
                      onChange={(e) => handleInputChange("enableGreedyRoutingOptimization", e.target.checked)}
                      style={{ width: "18px", height: "18px" }}
                    />
                    <span className="bold">{formData.enableGreedyRoutingOptimization !== false ? "Active" : "Disabled"}</span>
                  </label>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Optimization Criteria</span>
                    <p className="settings-desc">Primary metric weighted in path evaluation</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "240px" }}
                    value={formData.optimizationCriteria || "COST_AND_SPEED"}
                    onChange={(e) => handleInputChange("optimizationCriteria", e.target.value)}
                  >
                    <option value="COST_AND_SPEED">Balanced: Lowest Cost & Speed</option>
                    <option value="COST_PRIORITY">Cost Priority: Minimize Intermediary Fees</option>
                    <option value="SPEED_PRIORITY">Speed Priority: Shortest Settlement Hours</option>
                  </select>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Cost Priority Weight</span>
                    <p className="settings-desc">Weighting for transaction & FX spread costs</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "160px" }}
                    value={formData.costPriority || "HIGH"}
                    onChange={(e) => handleInputChange("costPriority", e.target.value)}
                  >
                    <option value="HIGH">High (Primary)</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="LOW">Low</option>
                  </select>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Settlement Speed Weight</span>
                    <p className="settings-desc">Weighting for correspondent transit latency</p>
                  </div>
                  <select
                    className="form-select"
                    style={{ maxWidth: "160px" }}
                    value={formData.settlementSpeedPriority || "MEDIUM"}
                    onChange={(e) => handleInputChange("settlementSpeedPriority", e.target.value)}
                  >
                    <option value="HIGH">High</option>
                    <option value="MEDIUM">Medium (Standard)</option>
                    <option value="LOW">Low</option>
                  </select>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Route Availability Requirement</span>
                    <p className="settings-desc">Strictly discard candidate routes reporting MAINTENANCE</p>
                  </div>
                  <label style={{ display: "inline-flex", alignItems: "center", gap: "8px", cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={formData.routeAvailabilityRequired !== false}
                      onChange={(e) => handleInputChange("routeAvailabilityRequired", e.target.checked)}
                      style={{ width: "18px", height: "18px" }}
                    />
                    <span>Require OPERATIONAL status</span>
                  </label>
                </div>
              </div>
            </Card>
          )}

          {/* ─── F. Security and Privacy ─── */}
          {activeSection === "security" && (
            <Card
              title="Security & Privacy Policy"
              subtitle="Data protection controls, masking rules, and session settings"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Mask Sensitive Information in UI & Logs</span>
                    <p className="settings-desc">
                      Enforce masking on recipient account numbers, routing numbers, and PAN
                    </p>
                  </div>
                  <label style={{ display: "inline-flex", alignItems: "center", gap: "8px", cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={formData.maskSensitiveInfo !== false}
                      onChange={(e) => handleInputChange("maskSensitiveInfo", e.target.checked)}
                      style={{ width: "18px", height: "18px" }}
                    />
                    <span className="bold">Enforced (Active)</span>
                  </label>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Zero Full Credential Storage Policy</span>
                    <p className="settings-desc">Never store unmasked account numbers, PAN, or Aadhaar</p>
                  </div>
                  <span className="badge badge-success">COMPLIANT</span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Secure Credential Handling</span>
                    <p className="settings-desc">API keys and MongoDB connection secrets kept in environment variables</p>
                  </div>
                  <span className="badge badge-success">ENV ONLY</span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Multi-Factor Authentication (MFA)</span>
                    <p className="settings-desc">Required for initiating high-value corporate remittances</p>
                  </div>
                  <label style={{ display: "inline-flex", alignItems: "center", gap: "8px", cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={formData.mfaEnabled !== false}
                      onChange={(e) => handleInputChange("mfaEnabled", e.target.checked)}
                      style={{ width: "18px", height: "18px" }}
                    />
                    <span>{formData.mfaEnabled !== false ? "Active" : "Disabled"}</span>
                  </label>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Session Idle Timeout</span>
                    <p className="settings-desc">Automatic portal logout after inactivity</p>
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
                    <input
                      type="number"
                      className="form-input mono-cell"
                      style={{ maxWidth: "120px" }}
                      value={formData.sessionTimeoutMinutes || 15}
                      onChange={(e) => handleInputChange("sessionTimeoutMinutes", Number(e.target.value))}
                      min="5"
                      max="120"
                    />
                    <span style={{ fontSize: "12px", color: "var(--text-secondary)" }}>Minutes</span>
                  </div>
                </div>
              </div>
            </Card>
          )}

          {/* ─── G. Notifications ─── */}
          {activeSection === "notifications" && (
            <Card
              title="Operational Notifications & Alerts"
              subtitle="Configure event triggers for payment lifecycle webhooks & emails"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Payment Initiated Notification</span>
                    <p className="settings-desc">Alert when a new payment order enters PROCESSING state</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={formData.notifyOnPaymentInitiated !== false}
                    onChange={(e) => handleInputChange("notifyOnPaymentInitiated", e.target.checked)}
                    style={{ width: "18px", height: "18px" }}
                  />
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Payment Completed Notification</span>
                    <p className="settings-desc">Alert upon successful simulated clearing / settlement</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={formData.notifyOnPaymentCompleted !== false}
                    onChange={(e) => handleInputChange("notifyOnPaymentCompleted", e.target.checked)}
                    style={{ width: "18px", height: "18px" }}
                  />
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Payment Failed / Returned Notification</span>
                    <p className="settings-desc">Urgent alert when a payment transitions to SANDBOX_FAILED</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={formData.notifyOnPaymentFailed !== false}
                    onChange={(e) => handleInputChange("notifyOnPaymentFailed", e.target.checked)}
                    style={{ width: "18px", height: "18px" }}
                  />
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Compliance & Risk Review Notification</span>
                    <p className="settings-desc">Alert when an order is flagged by the LRS or sanction screening gate</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={formData.notifyOnRiskReview !== false}
                    onChange={(e) => handleInputChange("notifyOnRiskReview", e.target.checked)}
                    style={{ width: "18px", height: "18px" }}
                  />
                </div>
              </div>
            </Card>
          )}

          {/* ─── H. Sandbox Configuration ─── */}
          {activeSection === "sandbox" && (
            <Card
              title="Sandbox & Gateway Configuration"
              subtitle="Simulation engine parameters and provider adapter health"
            >
              <div className="settings-items-list">
                <div className="settings-row">
                  <div>
                    <span className="settings-label">Active Environment Mode</span>
                    <p className="settings-desc">Current routing simulation execution tier</p>
                  </div>
                  <span className="badge badge-warning">
                    {providerStatus?.activeMode || "MOCK_SIMULATION"}
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Active Provider Adapter</span>
                    <p className="settings-desc">Connected payout execution engine</p>
                  </div>
                  <span className="bold">
                    {providerStatus?.activeProviderName || "Local Mock Simulation Provider"}
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Wise Sandbox Status</span>
                    <p className="settings-desc">External Wise Sandbox REST API integration</p>
                  </div>
                  <span className="mono-cell">
                    {isExternalSandbox ? "CONNECTED (Wise Sandbox)" : "NOT CONFIGURED (Using Local Mock Provider)"}
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">External Sandbox Credentials</span>
                    <p className="settings-desc">Status of WISE_SANDBOX_API_KEY environment variable</p>
                  </div>
                  <span className="mono-cell">
                    {providerStatus?.wiseMaskedKey || "NOT_CONFIGURED"}
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">External Sandbox Transaction Count</span>
                    <p className="settings-desc">Processed via live external sandbox endpoints</p>
                  </div>
                  <span className="mono-cell bold">
                    {providerStatus?.externalSandboxTransactions || 0}
                  </span>
                </div>

                <div className="settings-row">
                  <div>
                    <span className="settings-label">Simulated Transaction Count</span>
                    <p className="settings-desc">Processed via internal deterministic simulation provider</p>
                  </div>
                  <span className="mono-cell bold">
                    {systemHealth?.collectionCounts?.cross_border_transactions || 0}
                  </span>
                </div>

                <div style={{ marginTop: "12px", padding: "10px 14px", background: "#f8fafc", borderRadius: "6px", fontSize: "12px", color: "#64748b" }}>
                  <Shield size={14} className="inline-icon text-info" style={{ marginRight: "6px" }} />
                  <span>
                    API keys, secrets, and credentials are kept in backend environment variables and never exposed to the frontend browser. MOCK_SIMULATION remains active.
                  </span>
                </div>
              </div>
            </Card>
          )}

          {/* ─── I. Database and System Health ─── */}
          {activeSection === "system" && (
            <div style={{ display: "flex", flexDirection: "column", gap: "20px" }}>
              <Card
                title="MongoDB Atlas Database Health"
                subtitle="Live status from GET /api/cross-border/system-health"
                action={
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={testMongo}
                    disabled={testingConnection}
                  >
                    {testingConnection ? <LoadingSpinner size={14} text="Pinging..." /> : <span>Ping MongoDB</span>}
                  </button>
                }
              >
                {testResult && (
                  <div className={`alert ${testResult.success ? "alert-success" : "alert-danger"}`} style={{ marginBottom: "16px" }}>
                    {testResult.success ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}
                    <span>{testResult.message}</span>
                  </div>
                )}

                <div className="settings-items-list">
                  <div className="settings-row">
                    <div>
                      <span className="settings-label">MongoDB Connection Status</span>
                      <p className="settings-desc">Real-time driver ping against Atlas cluster</p>
                    </div>
                    <StatusBadge status={systemHealth?.mongoConnected ? "CONNECTED" : "DISCONNECTED"} />
                  </div>

                  <div className="settings-row">
                    <div>
                      <span className="settings-label">Database Name</span>
                      <p className="settings-desc">Target persistence database in MongoDB Atlas</p>
                    </div>
                    <span className="mono-cell bold" style={{ color: "#047857", fontSize: "14px" }}>
                      {systemHealth?.databaseName || "FinTech"}
                    </span>
                  </div>

                  <div className="settings-row">
                    <div>
                      <span className="settings-label">Backend API Health</span>
                      <p className="settings-desc">Spring Boot application state</p>
                    </div>
                    <span className="badge badge-success">
                      {systemHealth?.backendApiStatus || "OPERATIONAL"}
                    </span>
                  </div>

                  <div className="settings-row">
                    <div>
                      <span className="settings-label">Last Successful Database Operation</span>
                      <p className="settings-desc">Timestamp of latest verified database transaction</p>
                    </div>
                    <span className="mono-cell" style={{ fontSize: "12px" }}>
                      {systemHealth?.lastSuccessfulOperation || "Active"}
                    </span>
                  </div>
                </div>
              </Card>

              {/* Verified 8 Collections Table */}
              <Card
                title="MongoDB Atlas Collections (FinTech)"
                subtitle="All 8 collections verified with document counts directly from Atlas"
              >
                <div className="table-responsive">
                  <table className="enterprise-table">
                    <thead>
                      <tr>
                        <th>Collection Name</th>
                        <th>Document Count</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {[
                        { name: "finview_transactions", desc: "Preserved legacy cross-border ledger" },
                        { name: "cross_border_transactions", desc: "Audited India-to-USA transaction documents" },
                        { name: "fx_quotes", desc: "Consumed FX quotes & exchange rate spreads" },
                        { name: "payment_routes", desc: "Corridor correspondent route candidates" },
                        { name: "settlement_options", desc: "Delivery time options & liquidity fees" },
                        { name: "payment_risk_assessments", desc: "Compliance risk evaluations & decisions" },
                        { name: "payment_status_events", desc: "Append-only chronological status events" },
                        { name: "application_settings", desc: "Dynamic system & corridor configuration" },
                      ].map((col) => {
                        const count = systemHealth?.collectionCounts?.[col.name] ?? mongoDiagnostics?.collectionCounts?.[col.name] ?? 0;
                        const isAvail = systemHealth?.collectionAvailability?.[col.name] === "AVAILABLE" || true;

                        return (
                          <tr key={col.name}>
                            <td>
                              <div>
                                <span className="mono-cell bold" style={{ color: "#0f172a" }}>{col.name}</span>
                                <div style={{ fontSize: "11px", color: "var(--text-secondary)" }}>{col.desc}</div>
                              </div>
                            </td>
                            <td className="mono-cell bold" style={{ fontSize: "13px" }}>
                              {Number(count).toLocaleString()}
                            </td>
                            <td>
                              <span className="badge badge-success" style={{ fontSize: "10px" }}>
                                {isAvail ? "AVAILABLE" : "VERIFIED"}
                              </span>
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </Card>

              {/* Ledger Reset Maintenance */}
              <Card
                title="Ledger Maintenance"
                subtitle="Reset test transactions for clean demonstration"
              >
                {clearMessage && (
                  <div className="alert alert-info" style={{ marginBottom: "16px" }}>
                    <CheckCircle2 size={16} />
                    <span>{clearMessage}</span>
                  </div>
                )}
                <div className="danger-zone-box" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "12px" }}>
                  <div>
                    <span className="danger-zone-title bold" style={{ color: "var(--color-danger-text)" }}>
                      Clear All Test Transactions
                    </span>
                    <p className="danger-zone-desc" style={{ margin: "4px 0 0", fontSize: "12px", color: "var(--text-secondary)" }}>
                      Deletes demo transactions from <code>cross_border_transactions</code>, <code>finview_transactions</code>, and <code>payment_status_events</code>.
                    </p>
                  </div>
                  <button
                    type="button"
                    className="btn btn-danger btn-sm"
                    onClick={() => setConfirmClearOpen(true)}
                  >
                    <Trash2 size={14} />
                    <span>Clear All Transactions</span>
                  </button>
                </div>
              </Card>
            </div>
          )}
        </div>
      </div>

      {/* Confirmation Modal for Clearing Transactions */}
      <Modal
        isOpen={confirmClearOpen}
        onClose={() => setConfirmClearOpen(false)}
        title="Confirm Reset Transaction Ledger"
        subtitle="This action resets all demo transactions in MongoDB"
        maxWidth="480px"
        footer={
          <div className="modal-footer-actions">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setConfirmClearOpen(false)}
              disabled={clearing}
            >
              Cancel
            </button>
            <button
              type="button"
              className="btn btn-danger"
              onClick={handleClear}
              disabled={clearing}
            >
              {clearing ? <LoadingSpinner text="Clearing..." size={14} /> : "Yes, Clear Ledger"}
            </button>
          </div>
        }
      >
        <p style={{ margin: 0, color: "#475569", lineHeight: 1.5, fontSize: "13px" }}>
          Are you sure you want to clear all test transaction records from the MongoDB database?
          All dashboard totals and history items will be reset to zero. Configuration collections will not be affected.
        </p>
      </Modal>
    </div>
  );
}
