import React from 'react';
import { RefreshCw, Play } from 'lucide-react';

export default function TopHeader({ title, subtitle = 'Institutional Liquidity & Capital Management', onRefresh, onRunOptimization }) {
  return (
    <div className="top">
      <div>
        <h1 id="pageTitle">{title}</h1>
        <div className="muted">{subtitle}</div>
      </div>
      <div className="actions">
        {onRefresh && (
          <button className="secondary" onClick={onRefresh}>
            <RefreshCw size={14} />
            <span>Refresh</span>
          </button>
        )}
        {onRunOptimization && (
          <button onClick={onRunOptimization}>
            <Play size={14} />
            <span>Run Optimization</span>
          </button>
        )}
      </div>
    </div>
  );
}
