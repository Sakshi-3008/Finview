import React from 'react';
import { formatMoney } from '../../utils/formatters';
import { CheckCircle2, TrendingUp, Cpu } from 'lucide-react';

export default function OptimizationResultHero({ solution }) {
  if (!solution) return null;

  const allocations = solution.variableAllocations || {};
  const varEntries = Object.entries(allocations);
  const totalAlloc = varEntries.reduce((sum, [_, v]) => sum + v, 0) || 1;

  return (
    <div
      style={{
        background: '#ffffff',
        border: '1px solid #d8e0ea',
        borderRadius: '8px',
        overflow: 'hidden',
        boxShadow: '0 1px 3px rgba(0,0,0,0.05)',
      }}
    >
      <div
        style={{
          padding: '12px 18px',
          background: '#0f172a',
          color: '#ffffff',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '10px',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <CheckCircle2 size={16} color="#34d399" />
          <span style={{ fontWeight: 700, fontSize: '14px' }}>Optimal Allocation Result</span>
        </div>

        <div style={{ display: 'flex', gap: '16px', fontSize: '12px', color: '#94a3b8' }}>
          <span>
            Status: <b style={{ color: '#34d399' }}>{solution.status || 'OPTIMAL'}</b>
          </span>
          <span>
            Iterations: <b style={{ color: '#ffffff' }}>{solution.totalIterations}</b>
          </span>
        </div>
      </div>

      <div
        style={{
          padding: '16px 20px',
          display: 'flex',
          justify: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '20px',
          background: '#f8fafc',
          borderBottom: '1px solid #e2e8f0',
        }}
      >
        {/* Optimal Return Z */}
        <div>
          <span style={{ fontSize: '11px', textTransform: 'uppercase', color: '#64748b', fontWeight: 600 }}>
            Expected Return (Objective Z)
          </span>
          <div style={{ fontSize: '24px', fontWeight: 800, color: '#0f172a', marginTop: '2px' }}>
            {formatMoney(solution.objectiveValue)}
          </div>
        </div>

        {/* Allocations Summary Bar */}
        <div style={{ flex: 1, minWidth: '260px', display: 'flex', gap: '12px', flexWrap: 'wrap', justifyContent: 'flex-end' }}>
          {varEntries.map(([name, val]) => {
            const pct = ((val / totalAlloc) * 100).toFixed(0);
            return (
              <div
                key={name}
                style={{
                  padding: '8px 14px',
                  background: '#ffffff',
                  border: '1px solid #cbd5e1',
                  borderRadius: '6px',
                  textAlign: 'right',
                  minWidth: '110px',
                }}
              >
                <div style={{ fontSize: '11px', color: '#64748b', fontWeight: 600 }}>{name}</div>
                <div style={{ fontSize: '15px', fontWeight: 700, color: '#0f172a' }}>
                  {formatMoney(val)} <span style={{ fontSize: '11px', color: '#059669', fontWeight: 600 }}>({pct}%)</span>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
