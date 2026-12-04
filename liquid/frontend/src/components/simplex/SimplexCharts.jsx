import React from 'react';
import DataPanel from '../DataPanel';
import { formatMoney } from '../../utils/formatters';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
} from 'chart.js';
import { Bar } from 'react-chartjs-2';

ChartJS.register(CategoryScale, LinearScale, BarElement, ArcElement, Title, Tooltip, Legend);

export default function SimplexCharts({ solution, model, mode }) {
  if (!solution || !solution.variableAllocations) return null;

  const varNames = Object.keys(solution.variableAllocations);
  const varValues = Object.values(solution.variableAllocations);
  const totalAlloc = varValues.reduce((sum, v) => sum + v, 0) || 1;

  const colors = ['#0f172a', '#059669', '#d97706', '#7c3aed', '#dc2626', '#475569'];

  const allocBarData = {
    labels: varNames,
    datasets: [
      {
        label: 'Optimal Value (Cr)',
        data: varValues,
        backgroundColor: colors.slice(0, varNames.length),
        borderRadius: 4,
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false },
    },
    scales: {
      y: { beginAtZero: true },
    },
  };

  const renderAllocation = () => (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '20px', alignItems: 'center' }}>
      <div style={{ height: '220px' }}>
        <Bar data={allocBarData} options={chartOptions} />
      </div>

      <div style={{ background: '#f8fafc', padding: '16px', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
        <h4 style={{ margin: '0 0 12px', fontSize: '12px', color: '#0f172a', textTransform: 'uppercase' }}>Portfolio Shares</h4>
        {varNames.map((name, idx) => {
          const val = solution.variableAllocations[name] || 0;
          const pct = ((val / totalAlloc) * 100).toFixed(1);
          const color = colors[idx % colors.length];
          return (
            <div key={name} style={{ marginBottom: '10px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', fontWeight: 600, marginBottom: '4px' }}>
                <span style={{ color }}>{name}</span>
                <span>{formatMoney(val)} ({pct}%)</span>
              </div>
              <div style={{ width: '100%', height: '6px', background: '#e2e8f0', borderRadius: '3px', overflow: 'hidden' }}>
                <div style={{ width: `${pct}%`, height: '100%', background: color, borderRadius: '3px' }} />
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );

  const renderUtilization = () => (
    <div style={{ display: 'grid', gap: '10px' }}>
      {(solution.constraintUtilizations || []).map((cu, idx) => {
        const utilPct = cu.limit > 0 ? Math.min(100, Number(((cu.used / cu.limit) * 100).toFixed(1))) : 0;
        const barColor = cu.binding ? '#991b1b' : utilPct > 75 ? '#d97706' : '#059669';

        return (
          <div key={idx} style={{ padding: '12px', background: '#f8fafc', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '6px', fontSize: '12px' }}>
              <span style={{ fontWeight: 'bold', color: '#0f172a' }}>{cu.name}</span>
              <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
                <span style={{ color: '#64748b' }}>
                  Used: <b>{formatMoney(cu.used)}</b> / Limit: <b>{formatMoney(cu.limit)}</b> (Slack: <b>{formatMoney(cu.slack)}</b>)
                </span>
                <span className={`pill ${cu.binding ? 'deficit' : 'safe'}`} style={{ fontSize: '10px', padding: '2px 6px' }}>
                  {cu.binding ? 'BINDING' : `${utilPct}% UTILIZED`}
                </span>
              </div>
            </div>

            <div style={{ width: '100%', height: '8px', background: '#e2e8f0', borderRadius: '4px', overflow: 'hidden' }}>
              <div
                style={{
                  width: `${utilPct}%`,
                  height: '100%',
                  background: barColor,
                  borderRadius: '4px',
                  transition: 'width 0.3s ease',
                }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );

  if (mode === 'allocation') return renderAllocation();
  if (mode === 'utilization') return renderUtilization();

  return (
    <div style={{ display: 'grid', gap: '16px' }}>
      {renderAllocation()}
      {renderUtilization()}
    </div>
  );
}
