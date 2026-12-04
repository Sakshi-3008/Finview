import React from "react";
import { Menu, Plus, RefreshCw, Server, ShieldCheck, Zap, FlaskConical } from "lucide-react";

export function Header({
  activeTab,
  onOpenMobile,
  onNewPayment,
  backendOnline,
  marketData,
  onRefresh,
  refreshing,
  providerStatus,
}) {
  const titles = {
    dashboard: {
      title: "Executive Cross-Border Dashboard",
      subtitle: "Dynamic institutional payment metrics, sandbox processing ledger, and corridor risk tracking.",
    },
    payments: {
      title: "Cross-Border Payout Engine",
      subtitle: "Execute India-to-USA (INR → USD) payout instructions via route decision optimization.",
    },
    risks: {
      title: "Risk Management & Compliance",
      subtitle: "Persisted corridor risk evaluations, sanctions screening rules, and mandatory blocking controls.",
    },
    history: {
      title: "Institutional Transaction Ledger",
      subtitle: "Audited payment history stored across MongoDB collections with verifiable status timelines.",
    },
    settings: {
      title: "System Settings & Provider Config",
      subtitle: "External sandbox adapter connectivity, database status, and corridor compliance rules.",
    },
  };

  const current = titles[activeTab] || titles.dashboard;
  const isExternalSandbox = providerStatus?.activeMode === "EXTERNAL_SANDBOX";

  return (
    <header className="app-header">
      <div className="header-left">
        <button
          type="button"
          className="header-menu-btn"
          onClick={onOpenMobile}
          aria-label="Open navigation menu"
        >
          <Menu size={20} />
        </button>
        <div>
          <h1 className="header-title">{current.title}</h1>
          <p className="header-subtitle">{current.subtitle}</p>
        </div>
      </div>

      <div className="header-right">
        {/* Active Provider Mode Pill */}
        <div
          className={`provider-mode-pill ${
            isExternalSandbox ? "mode-external" : "mode-mock"
          }`}
          title={
            isExternalSandbox
              ? "Operating via Official Wise Sandbox REST APIs"
              : "Operating in Educational Mock Simulation fallback mode"
          }
        >
          {isExternalSandbox ? (
            <>
              <Zap size={13} className="mode-icon" />
              <span>EXTERNAL SANDBOX (WISE)</span>
            </>
          ) : (
            <>
              <FlaskConical size={13} className="mode-icon" />
              <span>MOCK SIMULATION MODE</span>
            </>
          )}
        </div>

        {marketData?.referenceFxRate && (
          <div className="header-ticker">
            <span className="ticker-label">Ref Rate:</span>
            <span className="ticker-value">
              {Number(marketData.referenceFxRate).toFixed(2)} INR/USD
            </span>
          </div>
        )}

        <div className="header-badge-status">
          <span className={`status-dot ${backendOnline ? "online" : "offline"}`} />
          <span className="status-label">
            {backendOnline ? "API Live" : "API Offline"}
          </span>
        </div>

        {onRefresh && (
          <button
            type="button"
            className="btn btn-secondary btn-sm btn-icon"
            onClick={onRefresh}
            disabled={refreshing}
            title="Refresh active view data"
          >
            <RefreshCw size={14} className={refreshing ? "animate-spin" : ""} />
            <span className="header-refresh-text">Refresh</span>
          </button>
        )}

        {activeTab !== "payments" && onNewPayment && (
          <button
            type="button"
            className="btn btn-primary btn-sm"
            onClick={onNewPayment}
          >
            <Plus size={15} />
            <span>New Payment</span>
          </button>
        )}
      </div>
    </header>
  );
}
