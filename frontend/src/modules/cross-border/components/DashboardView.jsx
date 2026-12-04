import React from "react";
import {
  TrendingUp,
  Clock,
  ShieldAlert,
  ArrowRight,
  CreditCard,
  CheckCircle2,
  XCircle,
  Zap,
  FlaskConical,
  Activity,
  Layers,
  ArrowUpRight,
  AlertTriangle,
  RefreshCw,
} from "lucide-react";
import { StatCard, Card } from "./common/Card";
import { StatusBadge, RiskBadge } from "./common/Badge";
import { LoadingSpinner, EmptyState } from "./common/LoadingSpinner";

export function DashboardView({
  transactions = [],
  risks = [],
  metrics = null,
  providerStatus = null,
  loading = false,
  onNavigateTab,
  onViewTransaction,
  onRefresh,
}) {
  // Derive metrics primarily from backend-derived metrics object; fallback to client calculation
  const totalCount = metrics?.totalTransactions ?? transactions.length;
  const processingCount =
    metrics?.processingTransactions ??
    transactions.filter((t) => {
      const s = (t.status || "").toUpperCase();
      return s.includes("PROCESSING") || s.includes("PENDING") || s.includes("ACCEPTED");
    }).length;

  const completedCount =
    metrics?.sandboxCompletedTransactions ??
    transactions.filter((t) => {
      const s = (t.status || "").toUpperCase();
      return s.includes("COMPLETED") || s.includes("SETTLED") || s.includes("CONFIRMED") || s.includes("CREDITED");
    }).length;

  const failedCount =
    metrics?.failedTransactions ??
    transactions.filter((t) => {
      const s = (t.status || "").toUpperCase();
      return s.includes("FAILED") || s.includes("BLOCKED") || s.includes("REJECTED");
    }).length;

  const totalPrincipalInr = metrics?.totalPrincipalInr ??
    transactions.reduce((sum, t) => sum + (Number(t.amount) || 0), 0);

  const totalFeesInr = metrics?.totalFeesInr ??
    transactions.reduce((sum, t) => sum + (Number(t.effectiveCost) || Number(t.transferFee) || 0), 0);

  const avgSettlementHours = metrics?.averageSettlementHours ?? 24;
  const settlementCalculationExplained =
    metrics?.settlementCalculationExplained ||
    "Weighted mean estimated clearing timeline across active routes";

  const unresolvedHighRisks = metrics?.highSeverityUnresolvedRisks ??
    risks.filter(
      (r) =>
        (r.severity || r.riskLevel || "").toUpperCase() === "HIGH" &&
        (r.resolutionStatus || r.status || "").toUpperCase() === "UNDER_REVIEW"
    ).length;

  const externalSandboxTxCount = metrics?.externalSandboxTransactions ?? 0;
  const mockSimulationTxCount = metrics?.mockSimulationTransactions ?? totalCount;

  const isExternalMode = providerStatus?.activeMode === "EXTERNAL_SANDBOX";

  const formatCurrency = (val, currency = "INR") => {
    const num = Number(val) || 0;
    if (num >= 10000000) {
      return `${(num / 10000000).toFixed(2)} Cr ${currency}`;
    }
    if (num >= 100000) {
      return `${(num / 100000).toFixed(2)} Lakh ${currency}`;
    }
    return `${currency} ${num.toLocaleString(undefined, {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    })}`;
  };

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

  const recentTransactions = transactions.slice(0, 7);
  const recentEvents = metrics?.recentEvents || [];

  if (loading && transactions.length === 0 && !metrics) {
    return (
      <div className="view-content">
        <LoadingSpinner text="Aggregating live banking metrics from MongoDB..." center />
      </div>
    );
  }

  return (
    <div className="view-content dashboard-view">
      {/* Provider Mode & Environment Banner */}
      <div className={`environment-status-banner ${isExternalMode ? "banner-external" : "banner-mock"}`}>
        <div className="env-banner-left">
          {isExternalMode ? (
            <Zap size={20} className="env-icon external" />
          ) : (
            <FlaskConical size={20} className="env-icon mock" />
          )}
          <div>
            <div className="env-title-row" style={{ display: "flex", alignItems: "center", gap: "12px", flexWrap: "wrap" }}>
              <span className="env-title">
                {isExternalMode
                  ? "External Sandbox Gateway: Wise Provider"
                  : "Payment Corridor Gateway: India → USA (INR → USD)"}
              </span>
              <span
                className="demo-mode-badge"
                title="DEMO MODE: Running in MOCK_SIMULATION without live funds transfer."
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
                <FlaskConical size={12} />
                DEMO MODE — No real funds transferred
              </span>
            </div>
          </div>
        </div>
        <div className="env-stats-pill">
          <div className="env-stat-item">
            <span className="env-stat-val">{externalSandboxTxCount}</span>
            <span className="env-stat-lbl">External Sandbox Tx</span>
          </div>
          <div className="env-stat-divider" />
          <div className="env-stat-item">
            <span className="env-stat-val">{mockSimulationTxCount}</span>
            <span className="env-stat-lbl">Simulated Demo Tx</span>
          </div>
        </div>
      </div>

      {/* Primary KPI Metrics Grid */}
      <div className="stat-cards-grid">
        <StatCard
          title="Total Transactions"
          value={totalCount.toLocaleString()}
          subtitle="Persisted in cross_border_transactions"
          icon={CreditCard}
        />
        <StatCard
          title="Total Principal (INR)"
          value={formatCurrency(totalPrincipalInr, "INR")}
          subtitle="Aggregate source payment volume"
          icon={TrendingUp}
        />
        <StatCard
          title="Total Recorded Fees"
          value={formatCurrency(totalFeesInr, "INR")}
          subtitle="Clearing, FX & intermediary fees"
          icon={Layers}
        />
        <StatCard
          title="Avg Settlement Latency"
          value={`${avgSettlementHours} hrs`}
          subtitle={settlementCalculationExplained}
          icon={Clock}
        />
      </div>

      {/* Secondary Status Breakdown Row */}
      <div className="status-kpi-row">
        <div className="status-kpi-card processing">
          <div className="status-kpi-header">
            <span className="status-kpi-label">Processing</span>
            <span className="status-kpi-dot processing" />
          </div>
          <span className="status-kpi-value">{processingCount}</span>
          <span className="status-kpi-sub">Accepted / In Transit</span>
        </div>

        <div className="status-kpi-card completed">
          <div className="status-kpi-header">
            <span className="status-kpi-label">Sandbox Completed</span>
            <CheckCircle2 size={16} className="text-success" />
          </div>
          <span className="status-kpi-value">{completedCount}</span>
          <span className="status-kpi-sub">Simulated Settled</span>
        </div>

        <div className="status-kpi-card failed">
          <div className="status-kpi-header">
            <span className="status-kpi-label">Failed / Blocked</span>
            <XCircle size={16} className="text-danger" />
          </div>
          <span className="status-kpi-value">{failedCount}</span>
          <span className="status-kpi-sub">Rejected / Failed</span>
        </div>

        <div className="status-kpi-card risks">
          <div className="status-kpi-header">
            <span className="status-kpi-label">High Risk Blocks</span>
            <ShieldAlert size={16} className="text-warning" />
          </div>
          <span className="status-kpi-value">{unresolvedHighRisks}</span>
          <span className="status-kpi-sub">Under Compliance Review</span>
        </div>
      </div>

      {/* Payment Status Distribution */}
      {totalCount > 0 && (
        <div className="status-distribution-box" style={{ margin: "0 0 24px", padding: "16px 20px", background: "rgba(255, 255, 255, 0.03)", borderRadius: "10px", border: "1px solid rgba(255, 255, 255, 0.08)" }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "8px" }}>
            <span style={{ fontSize: "13px", fontWeight: "600", color: "#94a3b8" }}>Payment Status Distribution (MongoDB Audit Ledger)</span>
            <div style={{ display: "flex", gap: "16px", fontSize: "12px", color: "#cbd5e1" }}>
              <span style={{ display: "flex", alignItems: "center", gap: "5px" }}><span style={{ width: "8px", height: "8px", borderRadius: "50%", background: "#6366f1" }} /> Processing ({Math.round((processingCount / totalCount) * 100)}%)</span>
              <span style={{ display: "flex", alignItems: "center", gap: "5px" }}><span style={{ width: "8px", height: "8px", borderRadius: "50%", background: "#10b981" }} /> Completed ({Math.round((completedCount / totalCount) * 100)}%)</span>
              <span style={{ display: "flex", alignItems: "center", gap: "5px" }}><span style={{ width: "8px", height: "8px", borderRadius: "50%", background: "#ef4444" }} /> Failed/Blocked ({Math.round((failedCount / totalCount) * 100)}%)</span>
            </div>
          </div>
          <div style={{ width: "100%", height: "8px", background: "rgba(255, 255, 255, 0.08)", borderRadius: "4px", overflow: "hidden", display: "flex" }}>
            <div style={{ width: `${(processingCount / totalCount) * 100}%`, background: "#6366f1", transition: "width 0.4s ease" }} />
            <div style={{ width: `${(completedCount / totalCount) * 100}%`, background: "#10b981", transition: "width 0.4s ease" }} />
            <div style={{ width: `${(failedCount / totalCount) * 100}%`, background: "#ef4444", transition: "width 0.4s ease" }} />
          </div>
        </div>
      )}

      {/* Action Banner */}
      <div className="quick-action-banner">
        <div className="banner-text">
          <h4 className="banner-title">
            Execute Institutional Payment Optimization (INR → USD)
          </h4>
          <p className="banner-desc">
            Evaluate correspondent banks across latency, intermediary charges,
            and FX rate spreads using the deterministic Greedy Routing engine with MongoDB audit persistence.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => onNavigateTab("payments")}
        >
          <span>Initiate Payout Instruction</span>
          <ArrowRight size={16} />
        </button>
      </div>

      {/* Grid: Recent Transactions (Left) + Activity Timeline & Risk Summary (Right) */}
      <div className="dashboard-columns-grid">
        {/* Left Column: Recent Transactions Table */}
        <div className="dashboard-main-col">
          <Card
            title="Recent Cross-Border Transactions"
            subtitle="Live records from cross_border_transactions collection"
            action={
              totalCount > 0 ? (
                <button
                  type="button"
                  className="btn-link"
                  onClick={() => onNavigateTab("history")}
                >
                  <span>View ledger ({totalCount})</span>
                  <ArrowRight size={14} />
                </button>
              ) : null
            }
          >
            {totalCount === 0 ? (
              <EmptyState
                icon={CreditCard}
                title="No transactions recorded yet"
                description="Submit an India-to-USA payment through the routing engine to create real audit records."
                action={
                  <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    onClick={() => onNavigateTab("payments")}
                  >
                    <span>Create First Payment</span>
                    <ArrowRight size={14} />
                  </button>
                }
              />
            ) : (
              <div className="table-responsive">
                <table className="enterprise-table">
                  <thead>
                    <tr>
                      <th>Payment Ref</th>
                      <th>Principal</th>
                      <th>Corridor</th>
                      <th>Route / Bank</th>
                      <th>Status</th>
                      <th>Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentTransactions.map((tx) => {
                      const amt = Number(tx.amount || tx.principalAmount || 0);
                      const fromCurr = tx.fromCurrency || tx.sourceCurrency || "INR";
                      const toCurr = tx.toCurrency || tx.destinationCurrency || "USD";
                      const ref = tx.paymentReference || tx.transactionId || "SBX-";
                      const isMock = !tx.environmentMode || tx.environmentMode === "MOCK_SIMULATION";

                      return (
                        <tr
                          key={ref}
                          onClick={() => onViewTransaction && onViewTransaction(tx)}
                          className="clickable-row"
                        >
                          <td>
                            <div className="ref-cell-group">
                              <span className="mono-cell">{ref}</span>
                              <span className={`tag-mode-mini ${isMock ? "tag-mock" : "tag-external"}`}>
                                {isMock ? "MOCK" : "WISE"}
                              </span>
                            </div>
                          </td>
                          <td className="amount-cell">
                            <span className="amount-val">
                              {amt.toLocaleString(undefined, {
                                minimumFractionDigits: 2,
                                maximumFractionDigits: 2,
                              })}{" "}
                              {fromCurr}
                            </span>
                          </td>
                          <td>
                            <span className="currency-pair-pill">
                              {fromCurr} → {toCurr}
                            </span>
                          </td>
                          <td>
                            <span className="settlement-text">
                              {tx.routeName || tx.route || tx.destinationBank || "Direct Clearing"}
                            </span>
                          </td>
                          <td>
                            <StatusBadge status={tx.status || tx.paymentStatus} />
                          </td>
                          <td className="date-cell">
                            {formatDate(tx.transactionDate || tx.createdAt)}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </div>

        {/* Right Column: Recent Activity Timeline & Corridor Risk */}
        <div className="dashboard-side-col">
          {/* Status Events Timeline */}
          <Card
            title="Payment Activity Timeline"
            subtitle="Append-only log from payment_status_events"
          >
            {recentEvents.length === 0 ? (
              <p className="empty-subtext">No status events logged yet.</p>
            ) : (
              <div className="activity-timeline">
                {recentEvents.slice(0, 5).map((evt, idx) => (
                  <div key={evt.eventId || idx} className="timeline-item">
                    <div className="timeline-marker" />
                    <div className="timeline-body">
                      <div className="timeline-header">
                        <span className="timeline-ref">{evt.transactionReference}</span>
                        <span className="timeline-status-pill">{evt.newStatus}</span>
                      </div>
                      <p className="timeline-desc">{evt.description}</p>
                      <span className="timeline-time">{formatDate(evt.timestamp)}</span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </Card>

          {/* Active Corridor Compliance Alerts */}
          <Card
            title="Corridor Compliance Rules"
            subtitle="Active screening policies"
            action={
              <button
                type="button"
                className="btn-link"
                onClick={() => onNavigateTab("risks")}
              >
                <span>Manage risks</span>
                <ArrowRight size={14} />
              </button>
            }
          >
            <div className="compliance-alerts-list">
              <div className="compliance-alert-item warning">
                <AlertTriangle size={16} className="text-warning flex-shrink-0" />
                <div>
                  <span className="compliance-rule-title">LRS High-Value Cap: INR 1,000,000</span>
                  <p className="compliance-rule-desc">
                    Single remittances exceeding this cap automatically trigger compliance documentation check.
                  </p>
                </div>
              </div>

              <div className="compliance-alert-item info">
                <CheckCircle2 size={16} className="text-info flex-shrink-0" />
                <div>
                  <span className="compliance-rule-title">Mandatory Risk Blocking</span>
                  <p className="compliance-rule-desc">
                    Transactions with unresolved high-severity flags cannot be processed by the routing gateway.
                  </p>
                </div>
              </div>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}
