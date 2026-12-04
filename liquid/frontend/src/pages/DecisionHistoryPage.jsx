import React from 'react';
import TopHeader from '../components/TopHeader';
import DataTable from '../components/common/DataTable';
import { useTreasury } from '../context/TreasuryContext';
import { formatMoney } from '../utils/formatters';

export default function DecisionHistoryPage() {
  const { decisionHistory, refreshAll } = useTreasury();

  const columns = [
    {
      key: 'timestamp',
      title: 'Execution Timestamp',
      sortable: true,
      render: (row) => <b>{row.timestamp}</b>,
    },
    {
      key: 'mode',
      title: 'Solver Engine Mode',
      sortable: true,
      render: (row) => (
        <span className="pill info" style={{ fontSize: '11px' }}>
          {row.mode || 'STANDARD_OPTIMIZATION'}
        </span>
      ),
    },
    {
      key: 'transfersCount',
      title: 'Inter-Branch Transfers',
      sortable: true,
      align: 'center',
      render: (row) => row.transfersCount || 0,
    },
    {
      key: 'totalTransferCost',
      title: 'Total Transfer Cost',
      sortable: true,
      align: 'right',
      render: (row) => <b>{formatMoney(row.totalTransferCost)}</b>,
    },
    {
      key: 'scenarioDescription',
      title: 'Execution Context / Scenario',
      sortable: false,
      render: (row) => <span className="muted">{row.scenarioDescription || 'Standard Rebalancing'}</span>,
    },
  ];

  return (
    <div>
      <TopHeader title="Decision History" subtitle="Audit Trail of Rebalancing & Optimization Runs" onRefresh={refreshAll} />

      <DataTable
        columns={columns}
        data={decisionHistory}
        defaultPageSize={5}
        searchPlaceholder="Search history by mode or scenario..."
        emptyMessage="No historical optimization runs recorded."
      />
    </div>
  );
}
