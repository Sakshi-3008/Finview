import React from "react";
import { Loader2 } from "lucide-react";

export function LoadingSpinner({ text = "Loading data...", size = 20, center = false }) {
  const content = (
    <div className="loading-spinner-wrap">
      <Loader2 size={size} className="spinner-icon animate-spin" />
      {text && <span className="loading-text">{text}</span>}
    </div>
  );

  if (center) {
    return <div className="loading-spinner-centered">{content}</div>;
  }

  return content;
}

export function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="empty-state">
      {Icon && (
        <div className="empty-state-icon-wrap">
          <Icon size={32} className="empty-state-icon" />
        </div>
      )}
      <h4 className="empty-state-title">{title}</h4>
      {description && <p className="empty-state-description">{description}</p>}
      {action && <div className="empty-state-action">{action}</div>}
    </div>
  );
}
