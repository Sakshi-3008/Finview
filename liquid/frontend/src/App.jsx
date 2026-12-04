import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import ProtectedRoute from './auth/ProtectedRoute';
import DashboardLayout from './layouts/DashboardLayout';
import ControlCenterPage from './pages/ControlCenterPage';
import MonitorPage from './pages/MonitorPage';
import ForecastPage from './pages/ForecastPage';
import OptimizationPage from './pages/OptimizationPage';
import ScenarioLabPage from './pages/ScenarioLabPage';
import FundingPage from './pages/FundingPage';
import DecisionHistoryPage from './pages/DecisionHistoryPage';
import RiskPolicyPage from './pages/RiskPolicyPage';
import { TreasuryProvider } from './context/TreasuryContext';

export default function App() {
  return (
    <TreasuryProvider>
      <Routes>
        <Route
          path="/"
          element={
            <ProtectedRoute>
              <DashboardLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<Navigate to="/control" replace />} />
          <Route path="control" element={<ControlCenterPage />} />
          <Route path="monitor" element={<MonitorPage />} />
          <Route path="forecast" element={<ForecastPage />} />
          <Route path="optimization" element={<OptimizationPage />} />
          <Route path="scenario" element={<ScenarioLabPage />} />
          <Route path="funding" element={<FundingPage />} />
          <Route path="history" element={<DecisionHistoryPage />} />
          <Route path="risk" element={<RiskPolicyPage />} />
          <Route path="*" element={<Navigate to="/control" replace />} />
        </Route>
      </Routes>
    </TreasuryProvider>
  );
}
