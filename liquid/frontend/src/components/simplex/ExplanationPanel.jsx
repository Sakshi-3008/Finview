import React from 'react';
import DataPanel from '../DataPanel';
import MetricLine from '../MetricLine';
import { formatMoney } from '../../utils/formatters';

export default function ExplanationPanel({ solution, model }) {
  if (!solution) return null;

  return (
    <div>
      <div className="grid2" style={{ marginBottom: '20px' }}>
        {/* Plain-Language Math Rationale */}
        <DataPanel title="What is Limiting the Bank?" subtitle="Deterministic Mathematical Rationale">
          <ul style={{ paddingLeft: '18px', margin: 0 }}>
            {(solution.explanations || []).map((exp, idx) => (
              <li key={idx} style={{ marginBottom: '8px', fontSize: '13px', lineHeight: '1.5' }}>
                {exp}
              </li>
            ))}
          </ul>
        </DataPanel>

        {/* Binding vs Non-binding Constraints Summary */}
        <DataPanel title="Constraint Utilization & Slack Summary">
          <h3>Binding Constraints (Capacity Limit Reached)</h3>
          {solution.bindingConstraints && solution.bindingConstraints.length > 0 ? (
            solution.bindingConstraints.map((c, idx) => (
              <div key={idx} className="metric-line">
                <span>{c}</span>
                <span className="pill deficit">BINDING (0 Slack)</span>
              </div>
            ))
          ) : (
            <p className="muted">No binding constraints detected.</p>
          )}

          <h3>Non-Binding Constraints (Unused Capacity)</h3>
          {(solution.constraintUtilizations || []).filter(c => !c.binding).map((c, idx) => (
            <MetricLine
              key={idx}
              label={c.name}
              value={`${formatMoney(c.slack)} Slack (${Math.round((c.used / (c.limit || 1)) * 100)}% Used)`}
            />
          ))}
        </DataPanel>
      </div>

      {/* Current vs Recommended Allocation Comparison */}
      <DataPanel title="Current Position vs Simplex Recommendation">
        <table>
          <thead>
            <tr>
              <th>Asset Category</th>
              <th>Current Allocation</th>
              <th>Simplex Recommendation</th>
              <th>Difference</th>
            </tr>
          </thead>
          <tbody>
            {Object.keys(solution.variableAllocations || {}).map((varName) => {
              const recommended = solution.variableAllocations[varName] || 0;
              // Default current position baseline demonstration
              const current = varName === 'Cash' ? 300 : varName === 'T-Bill' ? 300 : 400;
              const diff = recommended - current;

              return (
                <tr key={varName}>
                  <td><b>{varName}</b></td>
                  <td>{formatMoney(current)}</td>
                  <td>{formatMoney(recommended)}</td>
                  <td>
                    <span className={`pill ${diff > 0 ? 'safe' : diff < 0 ? 'deficit' : 'warning'}`}>
                      {diff > 0 ? `+${formatMoney(diff)}` : formatMoney(diff)}
                    </span>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </DataPanel>
    </div>
  );
}
