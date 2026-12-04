import React from "react";

export function Card({ children, className = "", title, subtitle, action, headerIcon: Icon }) {
  return (
    <div className={`card ${className}`}>
      {(title || subtitle || action || Icon) && (
        <div className="card-header">
          <div className="card-header-left">
            {Icon && (
              <div className="card-header-icon-wrap">
                <Icon size={18} className="card-header-icon" />
              </div>
            )}
            <div>
              {title && <h3 className="card-title">{title}</h3>}
              {subtitle && <p className="card-subtitle">{subtitle}</p>}
            </div>
          </div>
          {action && <div className="card-header-action">{action}</div>}
        </div>
      )}
      <div className="card-body">{children}</div>
    </div>
  );
}

export function StatCard({ title, value, subtitle, icon: Icon, badge, change, alert }) {
  return (
    <div className={`stat-card ${alert ? "stat-card-alert" : ""}`}>
      <div className="stat-card-top">
        <span className="stat-card-title">{title}</span>
        {Icon && (
          <div className="stat-card-icon-wrap">
            <Icon size={18} className="stat-card-icon" />
          </div>
        )}
      </div>
      <div className="stat-card-value-wrap">
        <span className="stat-card-value">{value}</span>
        {badge && <span className="stat-card-badge">{badge}</span>}
      </div>
      {(subtitle || change) && (
        <div className="stat-card-footer">
          {change && <span className="stat-card-change">{change}</span>}
          {subtitle && <span className="stat-card-subtitle">{subtitle}</span>}
        </div>
      )}
    </div>
  );
}
