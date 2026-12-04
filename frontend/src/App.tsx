import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from '@/context/AuthContext';
import type { FinviewRoleKey } from '@/types/finview';
import LoginPage from '@/pages/LoginPage';
import FinviewShell from '@/layouts/FinviewShell';
import DashboardPage from '@/pages/DashboardPage';
import RecommendationsPage from '@/pages/RecommendationsPage';
import ApprovalsPage from '@/pages/ApprovalsPage';
import WhatIfPage from '@/pages/WhatIfPage';
import AlertsPage from '@/pages/AlertsPage';
import AuditLogsPage from '@/pages/AuditLogsPage';
import ReportsPage from '@/pages/ReportsPage';
import AdminUsersBanksPage from '@/pages/AdminUsersBanksPage';
import SettingsPage from '@/pages/SettingsPage';
import LiquidityModule from '@/modules/liquidity/LiquidityModule';
import IntentModule from '@/modules/intent/IntentModule';
import DigitalTwinModule from '@/modules/digital-twin/DigitalTwinModule';
import CrossBorderDashboard from '@/modules/cross-border/CrossBorderDashboard';

const ALL_BANK_ROLES: FinviewRoleKey[] = [
  'FRAUD_ANALYST',
  'TREASURY_OFFICER',
  'FINANCIAL_ANALYST',
  'PAYMENT_FX_OFFICER',
  'MANAGER',
  'AUDITOR',
];

function RequireAuth({ children }: { children: React.ReactNode }) {
  const { session } = useAuth();
  if (!session) {
    return <Navigate to="/login" replace />;
  }
  return <>{children}</>;
}

function RequireRole({
  roles,
  children,
}: {
  roles: FinviewRoleKey[];
  children: React.ReactNode;
}) {
  const { session } = useAuth();
  if (!session) {
    return <Navigate to="/login" replace />;
  }
  if (!roles.includes(session.role)) {
    return (
      <div className="bg-white border border-red-200 rounded-xl p-8 text-center max-w-lg mx-auto mt-10">
        <h2 className="text-lg font-bold text-red-700">403 — Access Restricted</h2>
        <p className="text-sm text-slate-600 mt-2">
          Your active role ({session.roleLabel}) is not permitted to access this module or tenant view.
        </p>
      </div>
    );
  }
  return <>{children}</>;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />

          <Route
            path="/"
            element={
              <RequireAuth>
                <FinviewShell />
              </RequireAuth>
            }
          >
            <Route index element={<Navigate to="/dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage />} />

            {/* Intelligence Modules */}
            <Route
              path="intelligence/liquidity/*"
              element={
                <RequireRole roles={['TREASURY_OFFICER', 'MANAGER', 'AUDITOR']}>
                  <LiquidityModule />
                </RequireRole>
              }
            />
            <Route
              path="intelligence/intent/*"
              element={
                <RequireRole roles={['FRAUD_ANALYST', 'MANAGER', 'AUDITOR']}>
                  <IntentModule />
                </RequireRole>
              }
            />
            <Route
              path="intelligence/digital-twin/*"
              element={
                <RequireRole roles={['FINANCIAL_ANALYST', 'MANAGER', 'AUDITOR', 'CUSTOMER']}>
                  <DigitalTwinModule />
                </RequireRole>
              }
            />
            <Route
              path="intelligence/cross-border/*"
              element={
                <RequireRole roles={['PAYMENT_FX_OFFICER', 'MANAGER', 'AUDITOR']}>
                  <CrossBorderDashboard />
                </RequireRole>
              }
            />

            {/* Decision Support */}
            <Route
              path="decision/recommendations"
              element={
                <RequireRole roles={ALL_BANK_ROLES}>
                  <RecommendationsPage />
                </RequireRole>
              }
            />
            <Route
              path="decision/approvals"
              element={
                <RequireRole roles={ALL_BANK_ROLES}>
                  <ApprovalsPage />
                </RequireRole>
              }
            />
            <Route
              path="decision/what-if"
              element={
                <RequireRole
                  roles={[
                    'TREASURY_OFFICER',
                    'FINANCIAL_ANALYST',
                    'PAYMENT_FX_OFFICER',
                    'MANAGER',
                    'AUDITOR',
                  ]}
                >
                  <WhatIfPage />
                </RequireRole>
              }
            />

            {/* Monitoring */}
            <Route
              path="monitoring/alerts"
              element={
                <RequireRole roles={ALL_BANK_ROLES}>
                  <AlertsPage />
                </RequireRole>
              }
            />
            <Route
              path="monitoring/audit"
              element={
                <RequireRole roles={['ADMIN', ...ALL_BANK_ROLES]}>
                  <AuditLogsPage />
                </RequireRole>
              }
            />
            <Route
              path="monitoring/reports"
              element={
                <RequireRole roles={ALL_BANK_ROLES}>
                  <ReportsPage />
                </RequireRole>
              }
            />

            {/* System */}
            <Route
              path="system/admin"
              element={
                <RequireRole roles={['ADMIN']}>
                  <AdminUsersBanksPage />
                </RequireRole>
              }
            />
            <Route path="system/settings" element={<SettingsPage />} />
          </Route>

          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

