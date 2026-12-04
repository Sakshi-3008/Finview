import React from 'react';
import { NavLink, Route, Routes, Navigate } from 'react-router-dom';
import './liquidity.css';
import { TreasuryProvider } from './context/TreasuryContext';
import ControlCenterPage from './pages/ControlCenterPage';
import MonitorPage from './pages/MonitorPage';
import ForecastPage from './pages/ForecastPage';
import OptimizationPage from './pages/OptimizationPage';
import ScenarioLabPage from './pages/ScenarioLabPage';
import FundingPage from './pages/FundingPage';
import DecisionHistoryPage from './pages/DecisionHistoryPage';
import RiskPolicyPage from './pages/RiskPolicyPage';

const NAV_ITEMS = [
  { path: 'control', label: 'Overview' },
  { path: 'monitor', label: 'Liquidity Monitor' },
  { path: 'forecast', label: 'Cash Flow Forecast' },
  { path: 'optimization', label: 'Optimization Center' },
  { path: 'scenario', label: 'Scenario Lab' },
  { path: 'funding', label: 'Funding & Investments' },
  { path: 'history', label: 'Decision History' },
  { path: 'risk', label: 'Risk & Policy' },
];

export default function LiquidityModule() {
  return (
    <TreasuryProvider>
      <div className="liquidex-scope space-y-4">
        <div className="bg-white border border-slate-200 rounded-xl p-2 flex flex-wrap gap-1.5">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.path}
              to={`/intelligence/liquidity/${item.path}`}
              className={({ isActive }) =>
                `px-3.5 py-2 rounded-lg text-xs font-semibold transition ${
                  isActive
                    ? 'bg-[#16325C] text-white shadow-xs'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </div>

        <div className="liquidex-content">
          <Routes>
            <Route index element={<Navigate to="control" replace />} />
            <Route path="control" element={<ControlCenterPage />} />
            <Route path="monitor" element={<MonitorPage />} />
            <Route path="forecast" element={<ForecastPage />} />
            <Route path="optimization" element={<OptimizationPage />} />
            <Route path="scenario" element={<ScenarioLabPage />} />
            <Route path="funding" element={<FundingPage />} />
            <Route path="history" element={<DecisionHistoryPage />} />
            <Route path="risk" element={<RiskPolicyPage />} />
            <Route path="*" element={<Navigate to="control" replace />} />
          </Routes>
        </div>
      </div>
    </TreasuryProvider>
  );
}

