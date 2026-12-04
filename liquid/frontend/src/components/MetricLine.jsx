import React from 'react';

export default function MetricLine({ label, value }) {
  return (
    <div className="metric-line">
      <span>{label}</span>
      <b>{value}</b>
    </div>
  );
}
