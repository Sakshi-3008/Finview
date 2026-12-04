import React from "react";
import {
  LayoutDashboard,
  ArrowLeftRight,
  ShieldAlert,
  History,
  Settings,
  Building2,
  CheckCircle2,
  AlertCircle,
  X,
} from "lucide-react";

export function Sidebar({
  activeTab,
  onSelectTab,
  backendOnline,
  mobileOpen,
  onCloseMobile,
}) {
  const navItems = [
    {
      id: "dashboard",
      label: "Dashboard",
      icon: LayoutDashboard,
      badge: null,
    },
    {
      id: "payments",
      label: "Cross-Border Payments",
      icon: ArrowLeftRight,
      badge: "Core",
    },
    {
      id: "risks",
      label: "Risk Management",
      icon: ShieldAlert,
      badge: null,
    },
    {
      id: "history",
      label: "Transaction History",
      icon: History,
      badge: null,
    },
    {
      id: "settings",
      label: "Settings",
      icon: Settings,
      badge: null,
    },
  ];

  return (
    <>
      {/* Mobile backdrop */}
      {mobileOpen && (
        <div
          className="sidebar-backdrop"
          onClick={onCloseMobile}
          aria-hidden="true"
        />
      )}

      <aside className={`sidebar ${mobileOpen ? "sidebar-mobile-open" : ""}`}>
        {/* Brand / Logo */}
        <div className="sidebar-brand">
          <div className="brand-logo-container">
            <div className="brand-emblem">
              <Building2 size={20} className="brand-emblem-icon" />
            </div>
            <div className="brand-text">
              <span className="brand-name">FinDecision</span>
              <span className="brand-tagline">Institutional Banking</span>
            </div>
          </div>
          {mobileOpen && (
            <button
              type="button"
              className="sidebar-mobile-close"
              onClick={onCloseMobile}
              aria-label="Close sidebar"
            >
              <X size={20} />
            </button>
          )}
        </div>

        {/* Section label */}
        <div className="sidebar-section-label">Enterprise Navigation</div>

        {/* Navigation list */}
        <nav className="sidebar-nav">
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                className={`sidebar-nav-item ${isActive ? "active" : ""}`}
                onClick={() => {
                  onSelectTab(item.id);
                  if (onCloseMobile) onCloseMobile();
                }}
                id={`nav-${item.id}`}
              >
                <span className="nav-item-icon-wrap">
                  <Icon size={18} className="nav-item-icon" />
                </span>
                <span className="nav-item-label">{item.label}</span>
                {item.badge && (
                  <span className="nav-item-badge">{item.badge}</span>
                )}
              </button>
            );
          })}
        </nav>

        {/* System Health / Footer Card */}
        <div className="sidebar-footer">
          <div className="system-status-card">
            <div className="system-status-indicator">
              <span
                className={`status-dot ${backendOnline ? "online" : "offline"}`}
              />
              <span className="status-title">
                {backendOnline ? "Gateway Live" : "Connecting..."}
              </span>
            </div>
            <p className="system-status-detail">
              {backendOnline
                ? "Spring Boot :8080 Active"
                : "Checking backend connectivity"}
            </p>
          </div>

          <div className="user-profile-widget">
            <div className="profile-avatar">FD</div>
            <div className="profile-info">
              <div className="profile-name">Global Settlement Desk</div>
              <div className="profile-role">Bank Tier-1 Operator</div>
            </div>
          </div>
        </div>
      </aside>
    </>
  );
}
