import React from 'react';
import { HelpCircle, ShieldAlert, CheckCircle2, Sliders } from 'lucide-react';
import { formatMoney } from '../../utils/formatters';

export default function XaiExplanationPanel({ solution, model, xaiData }) {
  if (!solution) {
    return (
      <div
        style={{
          padding: '24px',
          background: '#ffffff',
          borderRadius: '8px',
          border: '1px dashed #cbd5e1',
          textAlign: 'center',
          color: '#64748b',
          fontSize: '13px',
        }}
      >
        <HelpCircle size={24} color="#94a3b8" style={{ marginBottom: '8px' }} />
        <p style={{ margin: 0 }}>Optimization explanation will appear here after the analysis is generated.</p>
      </div>
    );
  }

  const allocations = solution.variableAllocations || {};
  const binding = solution.bindingConstraints || [];
  const utilizations = solution.constraintUtilizations || [];
  const slackItems = utilizations.filter((u) => u.slack > 0);

  return (
    <div
      style={{
        background: '#ffffff',
        borderRadius: '8px',
        border: '1px solid #d8e0ea',
        overflow: 'hidden',
      }}
    >
      <div
        style={{
          padding: '12px 18px',
          background: '#f8fafc',
          borderBottom: '1px solid #e2e8f0',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
        }}
      >
        <div style={{ fontWeight: 700, fontSize: '14px', color: '#0f172a' }}>
          Decision Rationale & XAI Analysis
        </div>
        <span className="pill info" style={{ fontSize: '11px' }}>
          EXPLANATION ENGINE
        </span>
      </div>

      <div style={{ padding: '18px', display: 'grid', gap: '16px' }}>
        {/* Dynamic Bullet Points */}
        <div style={{ background: '#f1f5f9', padding: '14px', borderRadius: '6px', fontSize: '13px' }}>
          <b style={{ color: '#0f172a', display: 'block', marginBottom: '8px' }}>Key Decision Drivers:</b>
          <ul style={{ margin: 0, paddingLeft: '20px', color: '#334155', lineHeight: '1.6' }}>
            {Object.entries(allocations).map(([varName, val]) => (
              <li key={varName}>
                <b>{varName} Allocation:</b> {formatMoney(val)}
              </li>
            ))}

            {binding.length > 0 ? (
              binding.map((bName) => (
                <li key={bName} style={{ color: '#991b1b', fontWeight: 600 }}>
                  Binding Constraint: {bName} (Limiting Factor)
                </li>
              ))
            ) : (
              <li style={{ color: '#065f46' }}>No binding limits reached; unconstrained optimal point.</li>
            )}

            {slackItems.map((s) => (
              <li key={s.name} style={{ color: '#475569' }}>
                Available Slack: {formatMoney(s.slack)} in {s.name}
              </li>
            ))}
          </ul>
        </div>

        {/* Why it Matters Dynamic Rationale */}
        <div>
          <b style={{ color: '#0f172a', fontSize: '13px', display: 'block', marginBottom: '4px' }}>
            Why it Matters:
          </b>
          <p style={{ margin: 0, fontSize: '13px', color: '#475569', lineHeight: '1.5' }}>
            {xaiData?.summaryRationale ||
              (binding.length > 0
                ? `The solution is strictly constrained by ${binding.join(
                    ', '
                  )}. Relaxing these policy limits will allow higher capital allocation toward higher-yielding assets.`
                : 'The optimizer achieved the global maximum return while fully satisfying all policy buffer requirements.')}
          </p>
        </div>
      </div>
    </div>
  );
}
