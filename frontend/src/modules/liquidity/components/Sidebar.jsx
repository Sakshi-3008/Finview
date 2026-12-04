import React from 'react';
import { NavLink } from 'react-router-dom';
import { UserProfileHeader } from '../auth/ClerkAuthProvider';

const NAV_ITEMS = [
  { path: '/control', label: 'Overview' },
  { path: '/monitor', label: 'Liquidity Monitor' },
  { path: '/forecast', label: 'Cash Flow Forecast' },
  { path: '/optimization', label: 'Optimization Center' },
  { path: '/scenario', label: 'Scenario Lab' },
  { path: '/funding', label: 'Funding & Investments' },
  { path: '/history', label: 'Decision History' },
  { path: '/risk', label: 'Risk & Policy' },
];

export default function Sidebar() {
  return (
    <aside>
      <div className="logo">LIQUIDEX</div>
      <div className="subtitle">Treasury Workstation</div>
      
      <div className="nav-group" style={{ marginTop: '12px' }}>
        {NAV_ITEMS.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
            style={({ isActive }) => ({
              padding: '10px 14px',
              borderRadius: '6px',
              fontSize: '13px',
              fontWeight: isActive ? '700' : '500',
              color: isActive ? '#ffffff' : '#94a3b8',
              background: isActive ? '#1e293b' : 'transparent',
              borderLeft: isActive ? '3px solid #38bdf8' : '3px solid transparent',
              textDecoration: 'none',
              transition: 'all 0.15s ease',
              marginBottom: '2px',
              display: 'block'
            })}
          >
            <span>{item.label}</span>
          </NavLink>
        ))}
      </div>

      <div className="user-profile-section">
        <UserProfileHeader />
      </div>
    </aside>
  );
}
