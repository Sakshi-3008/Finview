import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  Activity,
  AlertTriangle,
  ArrowLeftRight,
  Bell,
  Building2,
  CheckSquare,
  ChevronDown,
  ChevronRight,
  Cpu,
  Download,
  FileText,
  FlaskConical,
  Landmark,
  LayoutDashboard,
  Lightbulb,
  LogOut,
  Menu,
  Scale,
  Settings,
  ShieldAlert,
  Users,
  Wallet,
  X,
} from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { finviewApi } from '@/services/finviewApi';
import { useFinviewStomp } from '@/hooks/useFinviewStomp';
import type { AlertRecord, FinviewRoleKey } from '@/types/finview';

interface NavSubItem {
  label: string;
  to: string;
  roles: FinviewRoleKey[];
  icon: React.ComponentType<{ className?: string }>;
}

const ALL_BANK_ROLES: FinviewRoleKey[] = [
  'FRAUD_ANALYST',
  'TREASURY_OFFICER',
  'FINANCIAL_ANALYST',
  'PAYMENT_FX_OFFICER',
  'MANAGER',
  'AUDITOR',
];

const INTELLIGENCE_ITEMS: NavSubItem[] = [
  {
    label: 'Liquidity Optimization',
    to: '/intelligence/liquidity',
    roles: ['TREASURY_OFFICER', 'MANAGER', 'AUDITOR'],
    icon: Wallet,
  },
  {
    label: 'Intent Security',
    to: '/intelligence/intent',
    roles: ['FRAUD_ANALYST', 'MANAGER', 'AUDITOR'],
    icon: ShieldAlert,
  },
  {
    label: 'Financial Digital Twin',
    to: '/intelligence/digital-twin',
    roles: ['FINANCIAL_ANALYST', 'MANAGER', 'AUDITOR', 'CUSTOMER'],
    icon: Cpu,
  },
  {
    label: 'Cross-Border Payments',
    to: '/intelligence/cross-border',
    roles: ['PAYMENT_FX_OFFICER', 'MANAGER', 'AUDITOR'],
    icon: ArrowLeftRight,
  },
];

const DECISION_ITEMS: NavSubItem[] = [
  {
    label: 'Recommendations Center',
    to: '/decision/recommendations',
    roles: ALL_BANK_ROLES,
    icon: Lightbulb,
  },
  {
    label: 'Approvals Queue',
    to: '/decision/approvals',
    roles: ALL_BANK_ROLES,
    icon: CheckSquare,
  },
  {
    label: 'What-If Sandbox',
    to: '/decision/what-if',
    roles: ['TREASURY_OFFICER', 'FINANCIAL_ANALYST', 'PAYMENT_FX_OFFICER', 'MANAGER', 'AUDITOR'],
    icon: FlaskConical,
  },
];

const MONITORING_ITEMS: NavSubItem[] = [
  {
    label: 'Live Alerts',
    to: '/monitoring/alerts',
    roles: ALL_BANK_ROLES,
    icon: Bell,
  },
  {
    label: 'Audit Logs',
    to: '/monitoring/audit',
    roles: ['ADMIN', ...ALL_BANK_ROLES],
    icon: FileText,
  },
  {
    label: 'Reports & Export',
    to: '/monitoring/reports',
    roles: ALL_BANK_ROLES,
    icon: Download,
  },
];

const SYSTEM_ITEMS: NavSubItem[] = [
  {
    label: 'Users & Banks Governance',
    to: '/system/admin',
    roles: ['ADMIN'],
    icon: Users,
  },
  {
    label: 'Settings & Health',
    to: '/system/settings',
    roles: ['ADMIN', ...ALL_BANK_ROLES, 'CUSTOMER'],
    icon: Settings,
  },
];

export default function FinviewShell() {
  const { session, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [openGroups, setOpenGroups] = useState<Record<string, boolean>>({
    intelligence: true,
    decision: true,
    monitoring: true,
    system: true,
  });

  const [unreadAlerts, setUnreadAlerts] = useState(0);
  const [health, setHealth] = useState<{ mongodb: string; highsSolverService: string } | null>(null);
  const [toastAlert, setToastAlert] = useState<AlertRecord | null>(null);

  const role = session?.role as FinviewRoleKey;

  const refreshAlertsAndHealth = useCallback(() => {
    if (!session) return;
    finviewApi
      .health()
      .then((h) => setHealth(h))
      .catch(() => {});

    if (session.role !== 'ADMIN' && session.role !== 'CUSTOMER') {
      finviewApi
        .getAlerts()
        .then((list) => setUnreadAlerts((list || []).filter((a) => !a.acknowledged).length))
        .catch(() => {});
    }
  }, [session]);

  useEffect(() => {
    refreshAlertsAndHealth();
  }, [refreshAlertsAndHealth]);

  const handleIncomingAlert = useCallback((alert: AlertRecord) => {
    setUnreadAlerts((c) => c + 1);
    setToastAlert(alert);
    setTimeout(() => setToastAlert(null), 5000);
  }, []);

  const { connected: wsConnected } = useFinviewStomp(
    session && session.role !== 'ADMIN' && session.role !== 'CUSTOMER' ? session.bankId : null,
    handleIncomingAlert,
  );

  const visibleIntelligence = useMemo(
    () => INTELLIGENCE_ITEMS.filter((i) => i.roles.includes(role)),
    [role],
  );
  const visibleDecision = useMemo(
    () => DECISION_ITEMS.filter((i) => i.roles.includes(role)),
    [role],
  );
  const visibleMonitoring = useMemo(
    () => MONITORING_ITEMS.filter((i) => i.roles.includes(role)),
    [role],
  );
  const visibleSystem = useMemo(
    () => SYSTEM_ITEMS.filter((i) => i.roles.includes(role)),
    [role],
  );

  if (!session) return null;

  const toggleGroup = (key: string) =>
    setOpenGroups((prev) => ({ ...prev, [key]: !prev[key] }));

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  const renderGroup = (title: string, key: string, items: NavSubItem[]) => {
    if (!items.length) return null;
    const isOpen = openGroups[key];
    return (
      <div className="mb-2">
        {!collapsed && (
          <button
            type="button"
            onClick={() => toggleGroup(key)}
            className="w-full flex items-center justify-between px-3 py-1.5 text-[11px] font-semibold uppercase tracking-wider text-slate-400 hover:text-slate-200 transition"
          >
            <span>{title}</span>
            {isOpen ? <ChevronDown className="w-3.5 h-3.5" /> : <ChevronRight className="w-3.5 h-3.5" />}
          </button>
        )}
        {(isOpen || collapsed) && (
          <div className="space-y-0.5 mt-0.5">
            {items.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  onClick={() => setMobileOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-2.5 px-3 py-2 rounded-lg text-[13px] font-medium transition ${
                      isActive || location.pathname.startsWith(item.to)
                        ? 'bg-[#2563EB] text-white shadow-sm'
                        : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                    }`
                  }
                  title={item.label}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  {!collapsed && <span className="truncate">{item.label}</span>}
                </NavLink>
              );
            })}
          </div>
        )}
      </div>
    );
  };

  const SidebarContent = (
    <div className="h-full flex flex-col bg-[#0F172A] text-slate-200 select-none">
      {/* Brand Header */}
      <div className="h-16 px-4 flex items-center justify-between border-b border-slate-800 shrink-0">
        <div className="flex items-center gap-2.5 overflow-hidden">
          <div className="w-8 h-8 rounded-lg bg-[#2563EB] flex items-center justify-center shrink-0">
            <Landmark className="w-4 h-4 text-white" />
          </div>
          {!collapsed && (
            <div className="min-w-0">
              <div className="text-sm font-bold text-white tracking-wide">FINVIEW</div>
              <div className="text-[10px] text-slate-400 uppercase tracking-wider truncate">
                Decision Platform
              </div>
            </div>
          )}
        </div>
        <button
          type="button"
          onClick={() => setCollapsed((c) => !c)}
          className="hidden lg:inline-flex p-1.5 rounded-md text-slate-400 hover:text-white hover:bg-slate-800"
          title="Toggle Sidebar"
        >
          <Menu className="w-4 h-4" />
        </button>
        <button
          type="button"
          onClick={() => setMobileOpen(false)}
          className="lg:hidden p-1.5 rounded-md text-slate-400 hover:text-white"
        >
          <X className="w-4 h-4" />
        </button>
      </div>

      {/* Navigation */}
      <nav className="flex-1 overflow-y-auto px-2.5 py-4">
        <div className="mb-3">
          <NavLink
            to="/dashboard"
            onClick={() => setMobileOpen(false)}
            className={({ isActive }) =>
              `flex items-center gap-2.5 px-3 py-2 rounded-lg text-[13px] font-medium transition ${
                isActive
                  ? 'bg-[#2563EB] text-white shadow-sm'
                  : 'text-slate-300 hover:bg-slate-800 hover:text-white'
              }`
            }
          >
            <LayoutDashboard className="w-4 h-4 shrink-0" />
            {!collapsed && <span>Dashboard</span>}
          </NavLink>
        </div>

        {renderGroup('Intelligence', 'intelligence', visibleIntelligence)}
        {renderGroup('Decision Support', 'decision', visibleDecision)}
        {renderGroup('Monitoring', 'monitoring', visibleMonitoring)}
        {renderGroup('System', 'system', visibleSystem)}
      </nav>

      {/* Footer Session Summary */}
      <div className="p-3 border-t border-slate-800 bg-slate-900/60 shrink-0">
        {!collapsed && (
          <div className="mb-2.5 px-1">
            <div className="text-xs font-semibold text-white truncate">{session.displayName || session.email}</div>
            <div className="text-[11px] text-slate-400 truncate">{session.roleLabel}</div>
            <div className="mt-1 inline-flex items-center gap-1 text-[10px] px-2 py-0.5 rounded bg-slate-800 text-blue-300 border border-slate-700 font-medium">
              <Building2 className="w-3 h-3" />
              {session.bankName}
            </div>
          </div>
        )}
        <button
          type="button"
          onClick={handleLogout}
          className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-lg bg-slate-800 hover:bg-red-900/60 text-slate-200 hover:text-white text-xs font-medium transition"
        >
          <LogOut className="w-3.5 h-3.5 shrink-0" />
          {!collapsed && <span>Sign Out</span>}
        </button>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex bg-[#F5F7FA] text-[#0F172A]">
      {/* Desktop Fixed Sidebar */}
      <aside
        className={`hidden lg:block shrink-0 transition-all duration-200 ${
          collapsed ? 'w-[72px]' : 'w-[260px]'
        }`}
      >
        <div className="sticky top-0 h-screen">{SidebarContent}</div>
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div className="w-[260px] h-full shadow-2xl">{SidebarContent}</div>
          <div className="flex-1 bg-slate-900/50" onClick={() => setMobileOpen(false)} />
        </div>
      )}

      {/* Main Column */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Top Bar */}
        <header className="h-16 bg-white border-b border-slate-200 px-4 lg:px-6 flex items-center justify-between sticky top-0 z-30">
          <div className="flex items-center gap-3 min-w-0">
            <button
              type="button"
              onClick={() => setMobileOpen(true)}
              className="lg:hidden p-2 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
            >
              <Menu className="w-4 h-4" />
            </button>
            <div className="flex items-center gap-2 text-xs text-slate-500">
              <Scale className="w-4 h-4 text-[#16325C]" />
              <span className="font-semibold text-[#16325C]">FINVIEW</span>
              <span className="text-slate-300">/</span>
              <span className="font-medium text-slate-700 truncate">
                {session.bankName} ({session.bankId})
              </span>
            </div>
          </div>

          <div className="flex items-center gap-3">
            {/* System Status Chips */}
            {health && (
              <div className="hidden md:flex items-center gap-2 text-[11px]">
                <span
                  className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full font-medium border ${
                    health.mongodb === 'CONNECTED'
                      ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                      : 'bg-red-50 text-red-700 border-red-200'
                  }`}
                >
                  <Activity className="w-3 h-3" />
                  MongoDB: {health.mongodb}
                </span>
                <span
                  className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full font-medium border ${
                    health.highsSolverService === 'UP'
                      ? 'bg-blue-50 text-blue-700 border-blue-200'
                      : 'bg-amber-50 text-amber-700 border-amber-200'
                  }`}
                >
                  HiGHS: {health.highsSolverService}
                </span>
              </div>
            )}

            {/* Alerts Bell */}
            {session.role !== 'ADMIN' && session.role !== 'CUSTOMER' && (
              <button
                type="button"
                onClick={() => navigate('/monitoring/alerts')}
                className="relative p-2 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 text-slate-600 transition"
                title={wsConnected ? 'Live STOMP Alerts Connected' : 'Alerts'}
              >
                <Bell className="w-4 h-4" />
                {unreadAlerts > 0 && (
                  <span className="absolute -top-1 -right-1 min-w-[18px] h-[18px] px-1 rounded-full bg-red-600 text-white text-[10px] font-bold flex items-center justify-center">
                    {unreadAlerts}
                  </span>
                )}
              </button>
            )}

            {/* Role & User Pill */}
            <div className="hidden sm:flex items-center gap-2 pl-3 border-l border-slate-200">
              <div className="text-right">
                <div className="text-xs font-semibold text-slate-900 leading-tight">
                  {session.displayName || session.email}
                </div>
                <div className="text-[11px] text-slate-500 leading-tight">{session.roleLabel}</div>
              </div>
            </div>
          </div>
        </header>

        {/* Live WebSocket Alert Toast */}
        {toastAlert && (
          <div className="fixed bottom-5 right-5 z-50 max-w-sm bg-white border border-amber-300 shadow-xl rounded-xl p-4 flex items-start gap-3">
            <AlertTriangle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
            <div className="flex-1 min-w-0">
              <div className="text-xs font-bold text-slate-900">{toastAlert.title}</div>
              <div className="text-xs text-slate-600 mt-0.5">{toastAlert.message}</div>
            </div>
            <button
              type="button"
              onClick={() => setToastAlert(null)}
              className="text-slate-400 hover:text-slate-700"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        )}

        {/* Active Page Outlet */}
        <main className="flex-1 p-4 lg:p-6 max-w-[1600px] w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

