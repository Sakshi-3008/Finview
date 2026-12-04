import React from 'react';
import TopHeader from '../components/TopHeader';
import DataPanel from '../components/DataPanel';
import DataTable from '../components/common/DataTable';
import { useTreasury } from '../context/TreasuryContext';
import { formatMoney } from '../utils/formatters';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
} from 'chart.js';
import { Line } from 'react-chartjs-2';

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend);

export default function ForecastPage() {
  const { forecast, refreshAll } = useTreasury();

  const chartData = {
    labels: forecast.map((x) => x.day),
    datasets: [
      {
        label: 'Projected Total Liquidity (Cr)',
        data: forecast.map((x) => x.projected),
        borderColor: '#0f172a',
        backgroundColor: 'rgba(15, 23, 42, 0.08)',
        tension: 0.25,
        fill: true,
      },
      {
        label: 'Required Minimum Buffer (Cr)',
        data: forecast.map((x) => x.minimum),
        borderColor: '#dc2626',
        borderDash: [5, 5],
        tension: 0,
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
      y: { beginAtZero: false },
    },
  };

  const columns = [
    {
      key: 'day',
      title: 'Forecast Period',
      sortable: true,
      render: (row) => <b>{row.day}</b>,
    },
    {
      key: 'projected',
      title: 'Projected Liquidity Position',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.projected),
    },
    {
      key: 'minimum',
      title: 'Required Policy Minimum',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.minimum),
    },
    {
      key: 'variance',
      title: 'Projected Surplus',
      sortable: true,
      align: 'right',
      render: (row) => {
        const diff = row.projected - row.minimum;
        const isSurplus = diff >= 0;
        return <b style={{ color: isSurplus ? '#059669' : '#dc2626' }}>{formatMoney(diff)}</b>;
      },
    },
    {
      key: 'status',
      title: 'Compliance Status',
      sortable: false,
      align: 'center',
      render: (row) => {
        const isOk = row.projected >= row.minimum;
        return (
          <span className={`pill ${isOk ? 'safe' : 'deficit'}`}>
            {isOk ? 'SURPLUS' : 'DEFICIT RISK'}
          </span>
        );
      },
    },
  ];

  return (
    <div>
      <TopHeader title="Cash Flow Forecast" subtitle="14-Day Forward Horizon & Projected Buffers" onRefresh={refreshAll} />

      <div style={{ marginBottom: '20px' }}>
        <DataPanel title="Projected Liquidity Trajectory" subtitle="14-Day rolling outlook vs minimum policy requirement">
          <div className="chart-container" style={{ height: '280px' }}>
            {forecast.length > 0 ? (
              <Line data={chartData} options={chartOptions} />
            ) : (
              <div className="muted">Loading forecast chart...</div>
            )}
          </div>
        </DataPanel>
      </div>

      <DataTable
        columns={columns}
        data={forecast}
        defaultPageSize={5}
        searchPlaceholder="Filter period..."
      />
    </div>
  );
}
