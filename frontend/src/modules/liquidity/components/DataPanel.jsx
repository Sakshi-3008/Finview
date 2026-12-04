import React from 'react';

export default function DataPanel({ title, subtitle, action, children }) {
  return (
    <div className="panel">
      {(title || action) && (
        <div className="panel-head">
          <div>
            {title && <h2>{title}</h2>}
            {subtitle && <span className="muted">{subtitle}</span>}
          </div>
          {action}
        </div>
      )}
      {children}
    </div>
  );
}
