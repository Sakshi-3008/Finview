import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  ArrowLeftRight,
  Building2,
  CheckCircle2,
  Cpu,
  Lightbulb,
  ShieldAlert,
  Users,
  Wallet,
} from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { finviewApi } from '@/services/finviewApi';

function fmtCurrency(n?: number) {
  if (n === undefined || n === null || Number.isNaN(n)) return '0';
  return new Intl.NumberFormat('en-US', { maximumFractionDigits: 0 }).format(n);
}

export default function DashboardPage() {
  const { session } = useAuth();
  const [data, setData] = useState<any>(null);
  const [adminData, setAdminData] = useState<any>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!session) return;
    setError(null);
    if (session.role === 'ADMIN') {
      finviewApi
        .getAdminDashboard()
        .then(setAdminData)
        .catch((err) => setError(err?.message || 'Failed to load admin overview'));
    } else {
      finviewApi
        .getDashboard()
        .then(setData)
        .catch((err) => setError(err?.message || 'Failed to load bank dashboard'));
    }
  }, [session]);

  if (!session) return null;

  if (session.role === 'ADMIN') {
    const banks = adminData?.banks || [];
    const roleCounts = adminData?.roleDistribution || {};
    return (
      <div className="space-y-6">
        <div className="bg-white border border-slate-200 rounded-xl p-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <span className="inline-flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-[#2563EB]">
              Platform Governance Scope
            </span>
            <h1 className="text-2xl font-bold text-[#0F172A] mt-1">
              FinView System Administration Overview
            </h1>
            <p className="text-sm text-slate-600 mt-1">
              Aggregated, non-confidential platform telemetry across registered banking tenants.
              Confidential financial ledgers remain strictly isolated per bank.
            </p>
          </div>
          <Link
            to="/system/admin"
            className="inline-flex items-center justify-center px-4 py-2 rounded-lg bg-[#16325C] text-white text-xs font-semibold hover:bg-[#0F2444] transition shrink-0"
          >
            Manage Users & Banks
          </Link>
        </div>

        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard
            title="Registered Banks"
            value={adminData?.totalBanks ?? '—'}
            subtitle="Active institutional tenants"
            icon={<Building2 className="w-5 h-5 text-[#2563EB]" />}
          />
          <StatCard
            title="Total Operator Accounts"
            value={adminData?.totalUsers ?? '—'}
            subtitle="Bound via JWT bank lock"
            icon={<Users className="w-5 h-5 text-emerald-600" />}
          />
          <StatCard
            title="Platform Audit Events"
            value={adminData?.totalPlatformAuditEvents ?? '—'}
            subtitle="Authentication & governance trail"
            icon={<Activity className="w-5 h-5 text-amber-600" />}
          />
          <StatCard
            title="Confidential Ledger Access"
            value="BLOCKED (403)"
            subtitle="Enforced for Admin role"
            icon={<ShieldAlert className="w-5 h-5 text-slate-700" />}
          />
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white border border-slate-200 rounded-xl p-5">
            <h2 className="text-sm font-bold text-[#0F172A] mb-3">
              Institution Directory & User Counts
            </h2>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-500 uppercase">
                    <th className="py-2 pr-3">Bank Code</th>
                    <th className="py-2 pr-3">Institution Name</th>
                    <th className="py-2 pr-3">Status</th>
                    <th className="py-2 text-right">Users</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {banks.map((b: any) => (
                    <tr key={b.bankId}>
                      <td className="py-2.5 pr-3 font-mono font-semibold text-slate-900">
                        {b.bankCode || b.bankId}
                      </td>
                      <td className="py-2.5 pr-3 text-slate-700">{b.bankName}</td>
                      <td className="py-2.5 pr-3">
                        <span className="px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 font-medium">
                          {b.status || 'ACTIVE'}
                        </span>
                      </td>
                      <td className="py-2.5 text-right font-semibold text-slate-900">
                        {b.userCount}
                      </td>
                    </tr>
                  ))}
                  {banks.length === 0 && (
                    <tr>
                      <td colSpan={4} className="py-4 text-center text-slate-400">
                        Loading institutional summary...
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>

          <div className="bg-white border border-slate-200 rounded-xl p-5">
            <h2 className="text-sm font-bold text-[#0F172A] mb-3">Role Distribution</h2>
            <div className="space-y-2.5">
              {Object.entries(roleCounts).map(([roleKey, count]) => (
                <div
                  key={roleKey}
                  className="flex items-center justify-between px-3 py-2 rounded-lg bg-slate-50 border border-slate-100 text-xs"
                >
                  <span className="font-semibold text-slate-800">{roleKey}</span>
                  <span className="font-mono font-bold text-[#16325C]">{String(count)}</span>
                </div>
              ))}
              {Object.keys(roleCounts).length === 0 && (
                <div className="text-xs text-slate-400 py-4 text-center">No role counts loaded.</div>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  }

  const liq = data?.liquidity || {};
  const intent = data?.intentSecurity || {};
  const twin = data?.digitalTwin || {};
  const cb = data?.crossBorder || {};
  const plat = data?.platform || {};

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
            <Building2 className="w-3.5 h-3.5" />
            <span>
              {session.bankName} ({session.bankId})
            </span>
          </div>
          <h1 className="text-2xl font-bold text-[#0F172A] mt-1">
            FinView Executive Intelligence Overview
          </h1>
          <p className="text-sm text-slate-600 mt-1">
            Live institutional KPIs aggregated strictly for <strong>{session.bankName}</strong> across all
            four decision engines.
          </p>
        </div>
        {session.role !== 'CUSTOMER' && (
          <Link
            to="/decision/recommendations"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-lg bg-[#16325C] text-white text-xs font-semibold hover:bg-[#0F2444] transition shrink-0"
          >
            <Lightbulb className="w-4 h-4" />
            Review {plat.pendingApprovals ?? 0} Recommendations
          </Link>
        )}
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error}
        </div>
      )}

      {/* Four Intelligence Engine Summary Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <ModuleSummaryCard
          title="Liquidity Optimization"
          to="/intelligence/liquidity"
          allowed={['TREASURY_OFFICER', 'MANAGER', 'AUDITOR'].includes(session.role)}
          icon={<Wallet className="w-5 h-5 text-[#2563EB]" />}
          metrics={[
            { label: 'Total Cash', value: `$${fmtCurrency(liq.totalCash)}` },
            { label: 'Min Reserve Req', value: `$${fmtCurrency(liq.totalMinimumLiquidity)}` },
            { label: 'Branches Tracked', value: `${liq.branchCount ?? 0}` },
            { label: 'Reserve Breaches', value: `${liq.breaches ?? 0}`, danger: (liq.breaches ?? 0) > 0 },
          ]}
        />

        <ModuleSummaryCard
          title="Intent Security"
          to="/intelligence/intent"
          allowed={['FRAUD_ANALYST', 'MANAGER', 'AUDITOR'].includes(session.role)}
          icon={<ShieldAlert className="w-5 h-5 text-red-600" />}
          metrics={[
            { label: 'Assessments', value: `${intent.totalAssessments ?? 0}` },
            {
              label: 'High-Risk Flagged',
              value: `${intent.highRiskCount ?? 0}`,
              danger: (intent.highRiskCount ?? 0) > 0,
            },
            { label: 'Pending Reviews', value: `${intent.pendingVerificationCount ?? 0}` },
          ]}
        />

        <ModuleSummaryCard
          title="Financial Digital Twin"
          to="/intelligence/digital-twin"
          allowed={['FINANCIAL_ANALYST', 'MANAGER', 'AUDITOR', 'CUSTOMER'].includes(session.role)}
          icon={<Cpu className="w-5 h-5 text-emerald-600" />}
          metrics={[
            { label: 'Customers Modeled', value: `${twin.customerCount ?? 0}` },
            { label: 'Negotiations Total', value: `${twin.totalNegotiations ?? 0}` },
            { label: 'Open Negotiations', value: `${twin.openNegotiations ?? 0}` },
          ]}
        />

        <ModuleSummaryCard
          title="Cross-Border Payments"
          to="/intelligence/cross-border"
          allowed={['PAYMENT_FX_OFFICER', 'MANAGER', 'AUDITOR'].includes(session.role)}
          icon={<ArrowLeftRight className="w-5 h-5 text-amber-600" />}
          metrics={[
            { label: 'FX Transactions', value: `${cb.transactionCount ?? 0}` },
            { label: 'Volume (INR)', value: fmtCurrency(cb.totalPrincipalInr) },
            {
              label: 'Pending Risk Reviews',
              value: `${cb.pendingRiskReviews ?? 0}`,
              danger: (cb.pendingRiskReviews ?? 0) > 0,
            },
          ]}
        />
      </div>

      {/* Platform Decision & Monitoring Strip */}
      {session.role !== 'CUSTOMER' && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <Link
            to="/decision/recommendations"
            className="bg-white border border-slate-200 hover:border-blue-300 rounded-xl p-5 transition"
          >
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                Actionable Insights
              </span>
              <Lightbulb className="w-4 h-4 text-[#2563EB]" />
            </div>
            <div className="text-2xl font-bold text-[#0F172A] mt-2">
              {plat.totalRecommendations ?? 0} Recommendations
            </div>
            <div className="text-xs text-slate-600 mt-1">
              {plat.pendingApprovals ?? 0} awaiting human-in-the-loop review
            </div>
          </Link>

          <Link
            to="/monitoring/alerts"
            className="bg-white border border-slate-200 hover:border-blue-300 rounded-xl p-5 transition"
          >
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                Live Risk Feed
              </span>
              <Activity className="w-4 h-4 text-amber-600" />
            </div>
            <div className="text-2xl font-bold text-[#0F172A] mt-2">
              {plat.unreadAlerts ?? 0} Unread Alerts
            </div>
            <div className="text-xs text-slate-600 mt-1">
              Real-time STOMP WebSocket alert routing for {session.bankName || session.bankId}
            </div>
          </Link>

          <Link
            to="/decision/approvals"
            className="bg-white border border-slate-200 hover:border-blue-300 rounded-xl p-5 transition"
          >
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                Governance & Compliance
              </span>
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
            </div>
            <div className="text-2xl font-bold text-[#0F172A] mt-2">Audit Ready</div>
            <div className="text-xs text-slate-600 mt-1">
              Inspect decision trail & export institutional CSV reports
            </div>
          </Link>
        </div>
      )}
    </div>
  );
}

function StatCard({
  title,
  value,
  subtitle,
  icon,
}: {
  title: string;
  value: string | number;
  subtitle: string;
  icon: React.ReactNode;
}) {
  return (
    <div className="bg-white border border-slate-200 rounded-xl p-5">
      <div className="flex items-center justify-between mb-2">
        <span className="text-xs font-semibold text-slate-500 uppercase tracking-wider">
          {title}
        </span>
        {icon}
      </div>
      <div className="text-2xl font-bold text-[#0F172A]">{value}</div>
      <div className="text-xs text-slate-500 mt-1">{subtitle}</div>
    </div>
  );
}

function ModuleSummaryCard({
  title,
  to,
  allowed,
  icon,
  metrics,
}: {
  title: string;
  to: string;
  allowed: boolean;
  icon: React.ReactNode;
  metrics: { label: string; value: string; danger?: boolean }[];
}) {
  return (
    <div className="bg-white border border-slate-200 rounded-xl p-5 flex flex-col justify-between">
      <div>
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            {icon}
            <h3 className="text-sm font-bold text-[#0F172A]">{title}</h3>
          </div>
          {allowed && (
            <Link to={to} className="text-xs font-semibold text-[#2563EB] hover:underline">
              Open →
            </Link>
          )}
        </div>
        <div className="space-y-2">
          {metrics.map((m) => (
            <div key={m.label} className="flex items-center justify-between text-xs">
              <span className="text-slate-500">{m.label}</span>
              <span
                className={`font-mono font-semibold ${
                  m.danger ? 'text-red-600' : 'text-slate-900'
                }`}
              >
                {m.value}
              </span>
            </div>
          ))}
        </div>
      </div>
      {!allowed && (
        <div className="mt-4 pt-3 border-t border-slate-100 text-[11px] text-slate-400">
          Direct module workspace restricted for your role
        </div>
      )}
    </div>
  );
}
