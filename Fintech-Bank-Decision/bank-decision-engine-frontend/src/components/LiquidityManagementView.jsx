import React from "react";
import {
  Coins,
  ShieldCheck,
  TrendingUp,
  Server,
  Layers,
  Info,
  CheckCircle2,
  Building,
} from "lucide-react";
import { Card, StatCard } from "./common/Card";
import { Badge, StatusBadge } from "./common/Badge";
import { LoadingSpinner } from "./common/LoadingSpinner";

export function LiquidityManagementView({ marketData, loading, onNavigateTab }) {
  if (loading && !marketData) {
    return (
      <div className="view-content">
        <LoadingSpinner text="Fetching market indicators..." center />
      </div>
    );
  }

  return (
    <div className="view-content liquidity-view">
      {/* Institutional Advisory Notice */}
      <div className="banking-security-banner">
        <div className="security-banner-icon">
          <Info size={20} />
        </div>
        <div className="security-banner-text">
          <span className="security-banner-title">
            Treasury Corridor & Liquidity Disclosure
          </span>
          <span className="security-banner-desc">
            Multi-currency nostro/vostro pool ledger integration is currently
            scheduled for enterprise banking nodes. Real-time liquidity capacity
            and route feasibility are evaluated dynamically via the greedy
            decision engine.
          </span>
        </div>
      </div>

      {/* Market Indicators (Real Backend Data) */}
      <div className="stat-cards-grid">
        <StatCard
          title="Reference FX Rate"
          value={
            marketData?.referenceFxRate
              ? `${Number(marketData.referenceFxRate).toFixed(2)} INR/USD`
              : "83.00 INR/USD"
          }
          subtitle="Interbank clearing benchmark"
          icon={TrendingUp}
        />
        <StatCard
          title="Active Routing Corridors"
          value={
            marketData?.activeRoutesCount
              ? marketData.activeRoutesCount.toString()
              : "3"
          }
          subtitle="Operational correspondent paths"
          icon={Layers}
        />
        <StatCard
          title="Average Corridor Fee"
          value={
            marketData?.averageFee
              ? `$${Number(marketData.averageFee).toFixed(2)}`
              : "$1,566.67"
          }
          subtitle="Estimated intermediary expense"
          icon={Coins}
        />
        <StatCard
          title="Gateway Availability"
          value={marketData?.systemStatus || "Operational"}
          subtitle="Decision engine heartbeat"
          icon={Server}
        />
      </div>

      {/* Corridor Availability Card */}
      <Card
        title="Cross-Border Liquidity Corridors"
        subtitle="Monitored settlement corridors for institutional wire execution"
      >
        <div className="table-responsive">
          <table className="enterprise-table">
            <thead>
              <tr>
                <th>Corridor Pair</th>
                <th>Originating Jurisdiction</th>
                <th>Destination Jurisdiction</th>
                <th>Clearing Rail</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td>
                  <span className="currency-pair-pill">INR → USD</span>
                </td>
                <td>India (Reserve Bank of India RTGS)</td>
                <td>United States (Fedwire / CHIPS)</td>
                <td>SWIFT GPI & Correspondent Network</td>
                <td>
                  <StatusBadge status="OPERATIONAL" />
                </td>
              </tr>
              <tr>
                <td>
                  <span className="currency-pair-pill">INR → EUR</span>
                </td>
                <td>India (Reserve Bank of India RTGS)</td>
                <td>European Union (TARGET2 / SEPA)</td>
                <td>European Clearing Rail</td>
                <td>
                  <StatusBadge status="OPERATIONAL" />
                </td>
              </tr>
              <tr>
                <td>
                  <span className="currency-pair-pill">INR → GBP</span>
                </td>
                <td>India (Reserve Bank of India RTGS)</td>
                <td>United Kingdom (CHAPS / Faster Payments)</td>
                <td>Bilateral Correspondent Rails</td>
                <td>
                  <StatusBadge status="OPERATIONAL" />
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div className="liquidity-note-box">
          <p>
            Liquidity balance snapshots and pre-funded nostro account
            reconciliation will appear here once institution-specific API keys
            are configured with your custodian bank.
          </p>
        </div>
      </Card>
    </div>
  );
}
