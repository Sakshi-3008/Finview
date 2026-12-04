import React from 'react';
import { useNavigate } from 'react-router-dom';
import TopHeader from '../components/TopHeader';
import KpiCard from '../components/KpiCard';
import DataPanel from '../components/DataPanel';
import MetricLine from '../components/MetricLine';
import { useTreasury } from '../context/TreasuryContext';
import { formatMoney } from '../utils/formatters';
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

export default function ControlCenterPage() {
  const navigate = useNavigate();
  const { summary, branches, refreshAll, loading } = useTreasury();

  const totalCash = summary?.totalCash || branches.reduce((sum, b) => sum + (b.cash || 0), 0);
  const totalMin = summary?.totalMinimumLiquidity || branches.reduce((sum, b) => sum + (b.minimum || 0), 0);
  const surplus = totalCash - totalMin;
  const breachesCount = branches.filter((b) => (b.cash || 0) < (b.minimum || 0)).length;

  const chartData = {
    labels: branches.map((b) => b.name),
    datasets: [
      {
        label: 'Current Cash Position (Cr)',
        data: branches.map((b) => b.cash),
        backgroundColor: '#0f172a',
        borderRadius: 4,
      },
      {
        label: 'Minimum Liquidity Buffer (Cr)',
        data: branches.map((b) => b.minimum),
        backgroundColor: '#94a3b8',
        borderRadius: 4,
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { position: 'top' },
    },
    scales: {
      y: { beginAtZero: true },
    },
  };

  return (
    <div>
      <TopHeader
        title="Liquidity Control Center"
        subtitle="Executive Treasury Position & Risk Status"
        onRefresh={refreshAll}
        onRunOptimization={() => navigate('/optimization')}
      />

      {/* KPI Cards */}
      <div className="cards">
        <KpiCard label="Total Cash & Equivalents" value={formatMoney(totalCash)} />
        <KpiCard label="Required Buffer" value={formatMoney(totalMin)} />
        <KpiCard
          label="Projected Surplus / Deficit"
          value={formatMoney(surplus)}
        />
        <KpiCard
          label="Branch Policy Breaches"
          value={breachesCount}
        />
      </div>

      <div className="grid2">
        <DataPanel title="Branch Liquidity Positions & Buffer Limits" subtitle="Real-time comparison across bank network">
          <div className="chart-container" style={{ height: '300px' }}>
            {branches.length > 0 ? (
              <Bar data={chartData} options={chartOptions} />
            ) : (
              <div className="muted">Loading branch position chart...</div>
            )}
          </div>
        </DataPanel>

        <DataPanel title="Operational Status & Governance" subtitle="Key systemic compliance metrics">
          <MetricLine label="Active Treasury Constraints" value={summary?.activeConstraints || '5 Rules'} />
          <MetricLine label="Network Branch Coverage" value={`${branches.length} Branches`} />
          <MetricLine
            label="Compliance Status"
            value={breachesCount === 0 ? 'COMPLIANT' : `${breachesCount} BREACH(ES)`}
          />
          <MetricLine label="System Status" value="OPERATIONAL" />
          <MetricLine label="Last Position Sync" value="Just now" />
        </DataPanel>
      </div>
    </div>
  );
}
