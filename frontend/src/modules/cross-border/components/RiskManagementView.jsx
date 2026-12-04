import React, { useState } from "react";
import {
  ShieldAlert,
  AlertTriangle,
  Clock,
  CheckCircle2,
  RefreshCw,
  ArrowRight,
  ShieldCheck,
  AlertCircle,
  HelpCircle,
  Building,
  Layers,
  Send,
  Check,
  XCircle,
  FileCheck,
} from "lucide-react";
import { StatCard, Card } from "./common/Card";
import { Badge, RiskBadge, StatusBadge } from "./common/Badge";
import { LoadingSpinner, EmptyState } from "./common/LoadingSpinner";
import { Modal } from "./common/Modal";

import { cbFetch as fetch } from "../cbFetch";

const API_BASE_URL = "/api/cross-border";

export function RiskManagementView({
  risks = [],
  loading = false,
  error = "",
  onRetry,
}) {
  const [selectedRisk, setSelectedRisk] = useState(null);
  const [resolving, setResolving] = useState(false);
  const [actionSuccessMessage, setActionSuccessMessage] = useState("");

  // Summary Metrics calculated strictly from real persisted risks
  const totalCount = risks.length;
  const highCount = risks.filter(
    (r) => (r.severity || r.riskLevel || "").toUpperCase() === "HIGH"
  ).length;
  const mediumCount = risks.filter(
    (r) => (r.severity || r.riskLevel || "").toUpperCase() === "MEDIUM"
  ).length;
  const underReviewCount = risks.filter(
    (r) => (r.resolutionStatus || r.status || "").toUpperCase() === "UNDER_REVIEW"
  ).length;

  const formatDate = (dateStr) => {
    if (!dateStr) return "—";
    try {
      const d = new Date(dateStr);
      return d.toLocaleDateString("en-US", {
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch {
      return String(dateStr);
    }
  };

  // Resolution Action Handler
  const handleResolveAction = async (assessmentId, action) => {
    try {
      setResolving(true);
      setActionSuccessMessage("");
      const res = await fetch(`${API_BASE_URL}/risk/resolve`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          assessmentId,
          action,
          notes: `Action '${action}' applied by authorized Compliance Officer`,
          reviewer: "Compliance Desk",
        }),
      });

      if (res.ok) {
        setActionSuccessMessage(`Risk assessment successfully updated to '${action}' status.`);
        setSelectedRisk(null);
        if (onRetry) onRetry(); // reload list
      } else {
        const err = await res.json();
        alert("Failed to update risk assessment: " + (err.error || res.statusText));
      }
    } catch (e) {
      alert("Error updating risk assessment: " + e.message);
    } finally {
      setResolving(false);
    }
  };

  if (loading && risks.length === 0) {
    return (
      <div className="view-content">
        <LoadingSpinner text="Fetching persisted risk assessments from MongoDB..." center />
      </div>
    );
  }

  return (
    <div className="view-content risk-management-view">
      {/* Error Alert with Retry */}
      {error && (
        <div className="alert alert-danger" role="alert">
          <AlertCircle size={20} className="alert-icon" />
          <div className="alert-content">
            <span className="alert-title">Unable to Load Risk Feed</span>
            <p className="alert-message">{error}</p>
          </div>
          {onRetry && (
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={onRetry}
            >
              <RefreshCw size={14} />
              <span>Retry</span>
            </button>
          )}
        </div>
      )}

      {actionSuccessMessage && (
        <div className="alert alert-success" role="alert">
          <CheckCircle2 size={18} className="alert-icon" />
          <span>{actionSuccessMessage}</span>
        </div>
      )}

      {/* Summary KPI Cards */}
      <div className="stat-cards-grid">
        <StatCard
          title="Total Risk Assessments"
          value={totalCount.toString()}
          subtitle="Persisted in payment_risk_assessments"
          icon={ShieldCheck}
        />
        <StatCard
          title="High Severity Flags"
          value={highCount.toString()}
          subtitle={highCount > 0 ? "Mandatory compliance blocks active" : "No blocking alerts"}
          icon={ShieldAlert}
          alert={highCount > 0}
        />
        <StatCard
          title="Medium Risk Factors"
          value={mediumCount.toString()}
          subtitle="Corridor latency / intermediary checks"
          icon={AlertTriangle}
          alert={mediumCount > 0}
        />
        <StatCard
          title="Pending Compliance Review"
          value={underReviewCount.toString()}
          subtitle={underReviewCount > 0 ? "Action required to unblock routes" : "All items cleared"}
          icon={Clock}
          alert={underReviewCount > 0}
        />
      </div>

      {/* Documented Rules Policy Card */}
      <div className="risk-policy-banner">
        <div className="policy-banner-icon">
          <ShieldAlert size={24} className="text-warning" />
        </div>
        <div className="policy-banner-text">
          <h4 className="policy-title">Documented Compliance & Risk Evaluation Architecture</h4>
          <p className="policy-desc">
            Mandatory blocking controls take strict precedence over route optimization. If any payment condition
            (e.g., LRS regulatory cap &gt; INR 1,000,000 or sanctions match) triggers a BLOCK decision, the payment submission
            is prevented until verified and approved by a compliance reviewer. Demo risk evaluations are stored as separate
            audit documents in MongoDB.
          </p>
        </div>
      </div>

      {/* Main Risk Table */}
      <Card
        title="Active Risk Evaluations & Remediation Desk"
        subtitle="Audited risk findings from the decision engine"
        action={
          onRetry && (
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={onRetry}
              disabled={loading}
            >
              <RefreshCw size={14} className={loading ? "animate-spin" : ""} />
              <span>Refresh Risk Feed</span>
            </button>
          )
        }
      >
        {risks.length === 0 ? (
          <EmptyState
            icon={ShieldCheck}
            title="No active risk assessments"
            description="The risk engine currently reports no active flags. All corridors are operating within standard parameters."
          />
        ) : (
          <div className="table-responsive">
            <table className="enterprise-table risk-table">
              <thead>
                <tr>
                  <th>Assessment ID</th>
                  <th>Payment Ref</th>
                  <th>Severity</th>
                  <th>Triggered Rule</th>
                  <th>Corridor</th>
                  <th>Explanation</th>
                  <th>Decision</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {risks.map((r, idx) => {
                  const id = r.assessmentId || r.transactionId || `RISK-${idx}`;
                  const ref = r.transactionReference || r.transactionId || "—";
                  const sev = (r.severity || r.riskLevel || "MEDIUM").toUpperCase();
                  const dec = (r.decision || (sev === "HIGH" ? "BLOCK" : "REVIEW")).toUpperCase();
                  const st = (r.resolutionStatus || r.status || "UNDER_REVIEW").toUpperCase();

                  return (
                    <tr key={id} className="risk-row">
                      <td>
                        <span className="mono-cell bold">{id}</span>
                      </td>
                      <td>
                        <span className="mono-cell">{ref}</span>
                      </td>
                      <td>
                        <span
                          className={`badge ${
                            sev === "HIGH"
                              ? "badge-danger"
                              : sev === "MEDIUM"
                              ? "badge-warning"
                              : "badge-info"
                          }`}
                        >
                          {sev}
                        </span>
                      </td>
                      <td>
                        <span className="bold">{r.ruleName || r.stage || "Corridor Rule"}</span>
                        {r.ruleId && <span className="sub-code mono-cell">{r.ruleId}</span>}
                      </td>
                      <td>
                        <span className="currency-pair-pill">
                          {r.countryCorridor || "India-to-USA"}
                        </span>
                      </td>
                      <td className="risk-explanation-cell">
                        <p className="explanation-text">{r.explanation || r.reason || "Review required"}</p>
                      </td>
                      <td>
                        <span
                          className={`badge ${
                            dec === "BLOCK"
                              ? "badge-danger"
                              : dec === "REVIEW"
                              ? "badge-warning"
                              : "badge-success"
                          }`}
                        >
                          {dec}
                        </span>
                      </td>
                      <td>
                        <StatusBadge status={st} />
                      </td>
                      <td>
                        <button
                          type="button"
                          className="btn btn-secondary btn-xs"
                          onClick={() => setSelectedRisk(r)}
                        >
                          <span>Review</span>
                          <ArrowRight size={12} />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {/* Review & Resolution Modal */}
      {selectedRisk && (
        <Modal
          isOpen={Boolean(selectedRisk)}
          onClose={() => setSelectedRisk(null)}
          title={`Remediate Risk Assessment: ${selectedRisk.assessmentId || selectedRisk.transactionId}`}
          subtitle="Authorized review actions for this compliance item"
          maxWidth="640px"
          footer={
            <div className="modal-footer-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setSelectedRisk(null)}
                disabled={resolving}
              >
                Cancel
              </button>
              <button
                type="button"
                className="btn btn-success"
                onClick={() => handleResolveAction(selectedRisk.assessmentId || selectedRisk.transactionId, "APPROVED")}
                disabled={resolving}
              >
                <Check size={14} />
                <span>Approve & Unblock</span>
              </button>
              <button
                type="button"
                className="btn btn-warning"
                onClick={() => handleResolveAction(selectedRisk.assessmentId || selectedRisk.transactionId, "FLAGGED")}
                disabled={resolving}
              >
                <AlertTriangle size={14} />
                <span>Flag for Investigation</span>
              </button>
            </div>
          }
        >
          <div className="risk-modal-body">
            <div className="risk-modal-header-box">
              <div>
                <span className="modal-label">Triggered Rule</span>
                <h4 className="modal-rule-title">
                  {selectedRisk.ruleName || selectedRisk.stage || "Corridor Rule"}
                </h4>
                {selectedRisk.ruleId && (
                  <span className="mono-cell">{selectedRisk.ruleId}</span>
                )}
              </div>
              <span
                className={`badge ${
                  (selectedRisk.severity || "").toUpperCase() === "HIGH"
                    ? "badge-danger"
                    : "badge-warning"
                }`}
              >
                {(selectedRisk.severity || selectedRisk.riskLevel || "MEDIUM").toUpperCase()} SEVERITY
              </span>
            </div>

            <div className="risk-modal-fields-grid">
              <div className="modal-field-box">
                <span className="modal-field-lbl">Associated Payment Reference</span>
                <span className="modal-field-val mono-cell">
                  {selectedRisk.transactionReference || selectedRisk.transactionId || "—"}
                </span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Corridor</span>
                <span className="modal-field-val">
                  {selectedRisk.countryCorridor || "India-to-USA (INR → USD)"}
                </span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Decision</span>
                <span className="modal-field-val bold">
                  {selectedRisk.decision || "BLOCK / REVIEW"}
                </span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Current State</span>
                <span className="modal-field-val">
                  {selectedRisk.resolutionStatus || selectedRisk.status || "UNDER_REVIEW"}
                </span>
              </div>
            </div>

            <div className="risk-modal-notes-box">
              <span className="modal-label">Finding Explanation</span>
              <p className="explanation-paragraph">
                {selectedRisk.explanation || selectedRisk.reason || "Additional verification needed before payment route execution."}
              </p>
            </div>

            <div className="modal-compliance-notice">
              <span className="compliance-notice-title">Compliance Disclaimer:</span>
              <p className="compliance-notice-desc">
                This rule evaluation is part of the FinDecision cross-border routing demonstration.
                It illustrates mandatory risk blocking behavior without connecting to real law-enforcement intelligence networks.
              </p>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}
