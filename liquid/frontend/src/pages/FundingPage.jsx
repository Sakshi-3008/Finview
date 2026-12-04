import React from 'react';
import TopHeader from '../components/TopHeader';
import DataPanel from '../components/DataPanel';
import DataTable from '../components/common/DataTable';
import MetricLine from '../components/MetricLine';
import { useTreasury } from '../context/TreasuryContext';
import { formatMoney } from '../utils/formatters';

export default function FundingPage() {
  const { summary, branches, refreshAll } = useTreasury();

  const totalCash = summary?.totalCash || branches.reduce((sum, b) => sum + (b.cash || 0), 0);
  const tbillAlloc = Number((totalCash * 0.35).toFixed(2));
  const repoAlloc = Number((totalCash * 0.25).toFixed(2));
  const mFAlloc = Number((totalCash * 0.15).toFixed(2));
  const cashBuffer = Number((totalCash * 0.25).toFixed(2));

  const portfolioItems = [
    { instrument: 'Treasury Bills (91-Day)', category: 'Sovereign Debt', yieldRate: '6.85%', amount: tbillAlloc, status: 'Active' },
    { instrument: 'Reverse Repo (RBI)', category: 'Interbank Money Market', yieldRate: '6.52%', amount: repoAlloc, status: 'Active' },
    { instrument: 'Liquid Mutual Funds', category: 'Short-Term Debt', yieldRate: '6.70%', amount: mFAlloc, status: 'Active' },
    { instrument: 'Primary Cash Reserves', category: 'Central Bank Vault', yieldRate: '0.00%', amount: cashBuffer, status: 'Reserve' },
  ];

  const columns = [
    {
      key: 'instrument',
      title: 'Instrument Name',
      sortable: true,
      render: (row) => <b>{row.instrument}</b>,
    },
    {
      key: 'category',
      title: 'Asset Class',
      sortable: true,
    },
    {
      key: 'yieldRate',
      title: 'Yield Rate (%)',
      sortable: true,
      align: 'right',
      render: (row) => <b style={{ color: '#059669' }}>{row.yieldRate}</b>,
    },
    {
      key: 'amount',
      title: 'Allocated Value',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.amount),
    },
    {
      key: 'status',
      title: 'Status',
      sortable: false,
      align: 'center',
      render: (row) => (
        <span className={`pill ${row.status === 'Active' ? 'safe' : 'info'}`}>
          {row.status}
        </span>
      ),
    },
  ];

  return (
    <div>
      <TopHeader title="Funding & Investments" subtitle="Portfolio Allocations, Asset Yields & Liquidity Lines" onRefresh={refreshAll} />

      <div className="grid2" style={{ marginBottom: '20px' }}>
        <DataPanel title="Treasury Funding Lines">
          <MetricLine label="Interbank Borrowing Line A" value="₹400.00 Cr (6.50% Cost)" />
          <MetricLine label="Interbank Borrowing Line B" value="₹400.00 Cr (7.20% Cost)" />
          <MetricLine label="Emergency Liquidity Line" value="₹500.00 Cr Capacity" />
        </DataPanel>

        <DataPanel title="Portfolio Performance Metrics">
          <MetricLine label="Total Cash & Investments" value={formatMoney(totalCash)} />
          <MetricLine label="Weighted Average Portfolio Yield" value="6.58% p.a." />
          <MetricLine label="Unencumbered Liquid Assets Ratio" value="100.00%" />
        </DataPanel>
      </div>

      <DataPanel title="Detailed Investment Portfolio & Asset Breakdown">
        <DataTable
          columns={columns}
          data={portfolioItems}
          defaultPageSize={5}
          showSearch={false}
        />
      </DataPanel>
    </div>
  );
}
