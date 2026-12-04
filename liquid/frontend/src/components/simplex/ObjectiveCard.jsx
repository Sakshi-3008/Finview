import React from 'react';
import DataPanel from '../DataPanel';
import MathTooltip from './MathTooltip';
import { formatMoney } from '../../utils/formatters';

export default function ObjectiveCard({ model, solution }) {
  if (!model || !solution) return null;

  const vars = model.variables || [];
  const allocations = solution.variableAllocations || {};

  // Formulate objective formula
  const formulaStr = vars
    .map((v) => `${v.objectiveCoefficient.toFixed(2)}(${v.name})`)
    .join(' + ');

  // Formulate dynamic substitution string
  const substitutionStr = vars
    .map((v) => {
      const alloc = allocations[v.name] !== undefined ? allocations[v.name] : 0;
      return `${v.objectiveCoefficient.toFixed(2)}(${alloc})`;
    })
    .join(' + ');

  return (
    <DataPanel
      title="Objective Function Visualization"
      subtitle="Dynamic Mathematical Model & Substitution"
    >
      <div style={{ background: '#f8fafc', padding: '16px', borderRadius: '8px', border: '1px solid #d8e0ea' }}>
        <div style={{ marginBottom: '8px' }}>
          <MathTooltip term="Objective Function">
            <span style={{ fontSize: '13px', fontWeight: 'bold', color: '#1e5aa8' }}>
              {model.objectiveType || 'MAXIMIZE'} OBJECTIVE FUNCTION:
            </span>
          </MathTooltip>
        </div>

        {/* Equation Formula */}
        <div style={{ fontSize: '16px', fontWeight: 'bold', color: '#0b1f3a', fontFamily: 'monospace', marginBottom: '12px' }}>
          Z = {formulaStr}
        </div>

        {/* Dynamic Value Substitution */}
        <div style={{ fontSize: '13px', color: '#6b7c93', fontFamily: 'monospace', marginBottom: '12px' }}>
          Z = {substitutionStr}
        </div>

        {/* Result Highlight */}
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderTop: '1px solid #edf1f5', paddingTop: '10px' }}>
          <span style={{ fontSize: '13px', color: '#172b4d' }}>Calculated Objective Return:</span>
          <span style={{ fontSize: '22px', fontWeight: 'bold', color: '#16845b' }}>
            {formatMoney(solution.objectiveValue)}
          </span>
        </div>
      </div>
    </DataPanel>
  );
}
