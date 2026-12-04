import React from 'react';

export default function KpiCard({ label, value, id }) {
  return (
    <div className="card">
      <div className="card-label">{label}</div>
      <div className="card-value" id={id}>{value}</div>
    </div>
  );
}
