import React from 'react';
import DataPanel from '../DataPanel';
import MetricLine from '../MetricLine';
import { formatMoney } from '../../utils/formatters';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
} from 'chart.js';
import { Bar } from 'react-chartjs-2';

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

export default function BeforeAfterComparison({ solution, model }) {
  if (!solution || !solution.variableAllocations) return null;

  const varNames = Object.keys(solution.variableAllocations);
  const recommendedValues = varNames.map((v) => solution.variableAllocations[v] || 0);

  // Baseline current positions for demonstration
  const currentValues = varNames.map((v) => (v === 'Cash' ? 300 : v === 'T-Bill' ? 300 : 400));

  // Compute returns
  const varMap = new Map((model?.variables || []).map((v) => [v.name, v.objectiveCoefficient]));

  let currentReturn = 0;
  let recommendedReturn = solution.objectiveValue || 0;

  varNames.forEach((name, idx) => {
    const coeff = varMap.get(name) || 0;
    currentReturn += (currentValues[idx] * coeff) / 100;
  });

  const diffReturn = recommendedReturn - currentReturn;

  const barData = {
    labels: varNames,
    datasets: [
      {
        label: 'Current Position (Cr)',
        data: currentValues,
        backgroundColor: '#d8e0ea',
      },
      {
        label: 'Simplex Recommendation (Cr)',
        data: recommendedValues,
        backgroundColor: '#16845b',
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'top' } },
  };

  return (
    <DataPanel title="Before vs After Portfolio Optimization" subtitle="Current Position vs Simplex Recommendation">
      <div className="cards" style={{ gridTemplateColumns: 'repeat(3, 1fr)', marginBottom: '20px' }}>
        <div className="card">
          <div className="card-label">Objective Before</div>
          <div className="card-value">{formatMoney(currentReturn)}</div>
        </div>
        <div className="card">
          <div className="card-label">Objective After</div>
          <div className="card-value" style={{ color: '#16845b' }}>{formatMoney(recommendedReturn)}</div>
        </div>
        <div className="card">
          <div className="card-label">Return Improvement</div>
          <div className="card-value" style={{ color: diffReturn >= 0 ? '#16845b' : '#c0392b' }}>
            {diffReturn >= 0 ? `+${formatMoney(diffReturn)}` : formatMoney(diffReturn)}
          </div>
        </div>
      </div>

      <div className="chart-container">
        <Bar data={barData} options={chartOptions} />
      </div>
    </DataPanel>
  );
}
