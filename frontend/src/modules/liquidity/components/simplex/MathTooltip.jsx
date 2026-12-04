import React, { useState } from 'react';

const GLOSSARY = {
  'Decision Variable': 'Quantifiable decision choices representing bank asset allocations (e.g. Cash, T-Bills, Repo).',
  'Objective Function': 'Mathematical expression to maximize (e.g., total expected interest return) or minimize (e.g., funding cost).',
  'Constraint': 'Linear inequality or equation representing regulatory, operational, or policy bounds (e.g., Minimum Cash Buffer).',
  'Slack': 'Unused capacity remaining in a constraint inequality ($Limit - Used$). Zero slack indicates a binding constraint.',
  'Binding Constraint': 'An active constraint whose available limit is 100% utilized at the optimal solution, directly restricting further objective gain.',
  'Pivot Element': 'The intersection cell of the entering column and leaving row in the Simplex tableau used for Gauss-Jordan elimination.',
  'Ratio Test': 'Minimum Ratio Test ($RHS / a_{i, j}$) used to select the leaving variable row while maintaining feasibility.',
  'Entering Variable': 'Non-basic variable with the largest potential to improve the objective function value.',
  'Leaving Variable': 'Basic variable that hits 0 first during pivot operations and leaves the basis.',
  'Feasible Region': 'Convex polygon formed by the intersection of all linear constraint inequalities.',
  'Corner Point': 'A vertex of the feasible region polygon where constraint lines intersect. The optimal solution always lies at a corner point.',
};

export default function MathTooltip({ term, children }) {
  const [show, setShow] = useState(false);
  const definition = GLOSSARY[term] || 'Mathematical Optimization Term.';

  return (
    <span
      style={{ position: 'relative', display: 'inline-flex', alignItems: 'center', cursor: 'pointer' }}
      onMouseEnter={() => setShow(true)}
      onMouseLeave={() => setShow(false)}
    >
      {children || <span>{term}</span>}
      <span
        style={{
          marginLeft: '4px',
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          width: '14px',
          height: '14px',
          borderRadius: '50%',
          background: '#1e5aa8',
          color: '#ffffff',
          fontSize: '10px',
          fontWeight: 'bold',
        }}
      >
        ?
      </span>

      {show && (
        <div
          style={{
            position: 'absolute',
            bottom: '125%',
            left: '50%',
            transform: 'translateX(-50%)',
            width: '240px',
            padding: '8px 12px',
            background: '#0b1f3a',
            color: '#ffffff',
            borderRadius: '6px',
            fontSize: '11px',
            lineHeight: '1.4',
            boxShadow: '0 4px 12px rgba(0,0,0,0.2)',
            zIndex: 999,
            pointerEvents: 'none',
          }}
        >
          <b>{term}:</b> {definition}
        </div>
      )}
    </span>
  );
}
