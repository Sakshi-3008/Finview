import React from 'react';
import DataPanel from '../DataPanel';
import MathTooltip from './MathTooltip';

export default function TableauExplorer({ iterations, selectedIdx, onSelectIdx }) {
  if (!iterations || iterations.length === 0) return null;

  const activeIdx = selectedIdx !== undefined ? selectedIdx : 0;
  const currentIter = iterations[activeIdx] || iterations[0];
  const tableau = currentIter.tableau;

  if (!tableau || !tableau.columnHeaders || !tableau.matrix) return null;

  return (
    <DataPanel
      title="Simplex Iteration Explorer & Tableau Debugger"
      subtitle="Educational step-by-step matrix transformations & pivot calculations"
    >
      {/* Iteration Step Selector */}
      <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', marginBottom: '16px' }}>
        {iterations.map((it, idx) => (
          <button
            key={idx}
            className={activeIdx === idx ? '' : 'secondary'}
            onClick={() => onSelectIdx && onSelectIdx(idx)}
            style={{ padding: '6px 12px', fontSize: '12px' }}
          >
            Iteration {it.iteration}
          </button>
        ))}
      </div>

      {/* Iteration Summary Banner */}
      <div style={{ padding: '14px', background: '#f8fafc', border: '1px solid #d8e0ea', borderRadius: '6px', marginBottom: '16px' }}>
        <p style={{ margin: 0, fontSize: '13px' }}>
          <b>Description:</b> {currentIter.description}
        </p>
        {currentIter.enteringVariable !== 'None' && (
          <div style={{ marginTop: '8px', fontSize: '12px', display: 'flex', gap: '20px', flexWrap: 'wrap' }}>
            <span>
              <MathTooltip term="Entering Variable">Entering Variable:</MathTooltip>{' '}
              <b style={{ color: '#16845b' }}>{currentIter.enteringVariable}</b>
            </span>
            <span>
              <MathTooltip term="Leaving Variable">Leaving Variable:</MathTooltip>{' '}
              <b style={{ color: '#c0392b' }}>{currentIter.leavingVariable}</b>
            </span>
            <span>
              <MathTooltip term="Pivot Element">Pivot Element:</MathTooltip>{' '}
              <b style={{ color: '#1e5aa8' }}>{currentIter.pivotValue}</b>
            </span>
          </div>
        )}
      </div>

      {/* Ratio Test Calculation Table */}
      {currentIter.ratioTests && currentIter.ratioTests.length > 0 && (
        <div style={{ marginBottom: '16px', background: '#ffffff', padding: '12px', border: '1px solid #e6ebf1', borderRadius: '6px' }}>
          <MathTooltip term="Ratio Test">
            <h4 style={{ margin: '0 0 8px', fontSize: '13px', color: '#0b1f3a' }}>
              Minimum Ratio Test Calculations (for Entering Var: {currentIter.enteringVariable})
            </h4>
          </MathTooltip>
          <table>
            <thead>
              <tr>
                <th>Constraint Row</th>
                <th>RHS Limit</th>
                <th>Pivot Column Coeff</th>
                <th>Ratio Test (RHS / Coeff)</th>
                <th>Selection Status</th>
              </tr>
            </thead>
            <tbody>
              {currentIter.ratioTests.map((rt, idx) => (
                <tr key={idx} style={{ backgroundColor: rt.selected ? '#fff3cd' : 'transparent' }}>
                  <td><b>{rt.rowName}</b></td>
                  <td>{rt.rhs}</td>
                  <td>{rt.coefficient}</td>
                  <td><code>{rt.ratioExpression}</code></td>
                  <td>
                    <span className={`pill ${rt.selected ? 'deficit' : rt.valid ? 'safe' : 'warning'}`}>
                      {rt.selected ? '★ Selected Leaving Variable' : rt.valid ? 'Valid Ratio' : 'Invalid (<= 0)'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Gauss-Jordan Row Operations List */}
      {currentIter.rowOperations && currentIter.rowOperations.length > 0 && (
        <div style={{ marginBottom: '16px', background: '#f4f7fa', padding: '10px 14px', borderRadius: '6px', fontSize: '12px', color: '#172b4d' }}>
          <b>Gauss-Jordan Row Operation Steps:</b>
          <ul style={{ margin: '6px 0 0', paddingLeft: '18px', fontFamily: 'monospace' }}>
            {currentIter.rowOperations.map((op, idx) => (
              <li key={idx}>{op}</li>
            ))}
          </ul>
        </div>
      )}

      {/* Simplex Tableau Matrix */}
      <div style={{ overflowX: 'auto' }}>
        <table>
          <thead>
            <tr>
              <th>Basis</th>
              {tableau.columnHeaders.map((hdr, hIdx) => (
                <th
                  key={hIdx}
                  style={{
                    backgroundColor: hIdx === currentIter.pivotColumn ? '#e1f5ec' : 'inherit',
                    color: hIdx === currentIter.pivotColumn ? '#16845b' : 'inherit',
                    fontWeight: hIdx === currentIter.pivotColumn ? 'bold' : 'normal',
                  }}
                >
                  {hdr}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {tableau.matrix.map((row, rIdx) => {
              const isIndicatorRow = rIdx === tableau.matrix.length - 1;
              const isPivotRow = rIdx === currentIter.pivotRow;
              const rowName = isIndicatorRow ? 'Z (Objective)' : tableau.basicVariables[rIdx] || `Row ${rIdx + 1}`;

              return (
                <tr
                  key={rIdx}
                  style={{
                    backgroundColor: isPivotRow ? '#fff3cd' : isIndicatorRow ? '#f3f6fa' : 'transparent',
                    fontWeight: isIndicatorRow ? 'bold' : 'normal',
                  }}
                >
                  <td><b>{rowName}</b></td>
                  {row.map((val, cIdx) => {
                    const isPivotCell = rIdx === currentIter.pivotRow && cIdx === currentIter.pivotColumn;
                    return (
                      <td
                        key={cIdx}
                        style={{
                          backgroundColor: isPivotCell ? '#fde8e6' : 'transparent',
                          color: isPivotCell ? '#c0392b' : 'inherit',
                          fontWeight: isPivotCell ? 'bold' : 'normal',
                        }}
                      >
                        {val}
                      </td>
                    );
                  })}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </DataPanel>
  );
}
