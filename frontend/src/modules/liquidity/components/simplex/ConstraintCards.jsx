import React from 'react';
import DataPanel from '../DataPanel';
import MathTooltip from './MathTooltip';
import { formatMoney } from '../../utils/formatters';

export default function ConstraintCards({ solution, model }) {
  if (!solution || !solution.constraintUtilizations) return null;

  return (
    <DataPanel title="Constraint Calculation Cards" subtitle="Dynamic Evaluation & Slack Status">
      <div className="cards" style={{ gridTemplateColumns: 'repeat(2, 1fr)', gap: '16px' }}>
        {(solution.constraintUtilizations || []).map((c, idx) => {
          const isBinding = c.binding;
          const isViolated = c.used > c.limit && c.limit > 0;
          const statusClass = isViolated ? 'deficit' : isBinding ? 'deficit' : 'safe';
          const statusLabel = isViolated ? 'VIOLATED' : isBinding ? '✓ Binding Constraint' : 'Non-binding';

          return (
            <div key={idx} className="card" style={{ borderLeft: `4px solid ${isBinding ? '#c0392b' : '#16845b'}` }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
                <MathTooltip term="Constraint">
                  <span style={{ fontSize: '14px', fontWeight: 'bold', color: '#0b1f3a' }}>{c.name}</span>
                </MathTooltip>
                <span className={`pill ${statusClass}`}>{statusLabel}</span>
              </div>

              {/* Formula & Evaluation */}
              <div style={{ fontSize: '13px', color: '#6b7c93', marginBottom: '6px' }}>
                Used Capacity: <b>{formatMoney(c.used)}</b> / Limit: <b>{formatMoney(c.limit)}</b>
              </div>

              {/* Slack Calculation */}
              <div style={{ fontSize: '12px', background: '#f8fafc', padding: '6px 10px', borderRadius: '4px', border: '1px solid #e6ebf1', display: 'flex', justifyContent: 'space-between' }}>
                <MathTooltip term="Slack">
                  <span>Slack Math:</span>
                </MathTooltip>
                <span>{c.limit} - {c.used} = <b>{formatMoney(c.slack)}</b></span>
              </div>
            </div>
          );
        })}
      </div>
    </DataPanel>
  );
}
