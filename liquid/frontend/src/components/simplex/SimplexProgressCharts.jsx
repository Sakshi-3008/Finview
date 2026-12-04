import React from 'react';
import DataPanel from '../DataPanel';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
} from 'chart.js';
import { Line, Bar } from 'react-chartjs-2';

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, BarElement, Title, Tooltip, Legend);

export default function SimplexProgressCharts({ solution }) {
  if (!solution || !solution.iterations || solution.iterations.length === 0) return null;

  const iterations = solution.iterations;
  const iterLabels = iterations.map((it) => `Iter ${it.iteration}`);

  // 1. Objective Value vs Iteration Line Chart
  const objValues = iterations.map((it) => it.currentObjectiveValue);
  const objLineData = {
    labels: iterLabels,
    datasets: [
      {
        label: 'Objective Return Z (Cr)',
        data: objValues,
        borderColor: '#16845b',
        backgroundColor: 'rgba(22, 132, 91, 0.1)',
        tension: 0.2,
        fill: true,
      },
    ],
  };

  // 2. Variable Values vs Iteration Line Chart
  const varNames = Object.keys(iterations[iterations.length - 1].currentVariables || {});
  const COLORS = ['#1e5aa8', '#b7791f', '#8e44ad', '#16a085', '#d35400'];

  const varDatasets = varNames.map((vName, idx) => ({
    label: vName,
    data: iterations.map((it) => (it.currentVariables ? it.currentVariables[vName] || 0 : 0)),
    borderColor: COLORS[idx % COLORS.length],
    tension: 0.2,
  }));

  const varsLineData = {
    labels: iterLabels,
    datasets: varDatasets,
  };

  // 3. Constraint Utilization Percentage Bar Chart
  const utilizations = solution.constraintUtilizations || [];
  const cNames = utilizations.map((c) => c.name);
  const pctValues = utilizations.map((c) => (c.limit > 0 ? Math.min(100, Math.round((c.used / c.limit) * 100)) : 0));

  const utilBarData = {
    labels: cNames,
    datasets: [
      {
        label: 'Utilization %',
        data: pctValues,
        backgroundColor: pctValues.map((p) => (p >= 99 ? '#c0392b' : p >= 75 ? '#b7791f' : '#16845b')),
      },
    ],
  };

  // 4. Slack & Capacity Comparison Chart
  const usedValues = utilizations.map((c) => c.used);
  const slackValues = utilizations.map((c) => c.slack);

  const capacityData = {
    labels: cNames,
    datasets: [
      {
        label: 'Used Capacity (Cr)',
        data: usedValues,
        backgroundColor: '#1e5aa8',
      },
      {
        label: 'Unused Slack (Cr)',
        data: slackValues,
        backgroundColor: '#d8e0ea',
      },
    ],
  };

  const options = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'top' } },
  };

  return (
    <div>
      <div className="grid2" style={{ marginBottom: '20px' }}>
        <DataPanel title="Objective Value vs Iteration" subtitle="Algorithm return convergence curve">
          <div className="chart-container">
            <Line data={objLineData} options={options} />
          </div>
        </DataPanel>

        <DataPanel title="Decision Variable Progression" subtitle="Variable path across iterations">
          <div className="chart-container">
            <Line data={varsLineData} options={options} />
          </div>
        </DataPanel>
      </div>

      <div className="grid2">
        <DataPanel title="Constraint Utilization %" subtitle="Horizontal utilization bars">
          <div className="chart-container">
            <Bar data={utilBarData} options={{ ...options, indexAxis: 'y' }} />
          </div>
        </DataPanel>

        <DataPanel title="Used Capacity vs Unused Slack" subtitle="Capacity comparison">
          <div className="chart-container">
            <Bar data={capacityData} options={options} />
          </div>
        </DataPanel>
      </div>
    </div>
  );
}
