import React, { useState } from 'react';
import TopHeader from '../components/TopHeader';
import DataPanel from '../components/DataPanel';
import DataTable from '../components/common/DataTable';
import { runOptimization } from '../services/optimizationService';
import { useTreasury } from '../context/TreasuryContext';
import { formatMoney } from '../utils/formatters';
import { Zap, CheckCircle, AlertTriangle } from 'lucide-react';

export default function ScenarioLabPage() {
  const { refreshAll } = useTreasury();
  const [withdrawalShock, setWithdrawalShock] = useState(200);
  const [fundingCostChange, setFundingCostChange] = useState(0.5);
  const [fxShock, setFxShock] = useState(50);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);

  const handleRunScenario = async () => {
    try {
      setLoading(true);
      const res = await runOptimization({
        withdrawalShock: Number(withdrawalShock),
        fundingCostChange: Number(fundingCostChange),
        fxShock: Number(fxShock),
      });
      setResult(res);
      await refreshAll();
    } catch (err) {
      console.error('Scenario execution failed:', err);
    } finally {
      setLoading(false);
    }
  };

  const transferColumns = [
    {
      key: 'from',
      title: 'Source (From)',
      sortable: true,
      render: (row) => <b>{row.from}</b>,
    },
    {
      key: 'to',
      title: 'Destination (To)',
      sortable: true,
      render: (row) => <b>{row.to}</b>,
    },
    {
      key: 'amount',
      title: 'Transfer Amount',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.amount),
    },
    {
      key: 'cost',
      title: 'Transfer Fee / Cost',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.cost),
    },
    {
      key: 'reason',
      title: 'Rationale / Driver',
      sortable: false,
      render: (row) => <span className="muted">{row.reason}</span>,
    },
  ];

  return (
    <div>
      <TopHeader title="Scenario Lab" subtitle="Liquidity Stress Testing & What-If Simulation" onRefresh={refreshAll} />

      <DataPanel title="Scenario Stress Test Parameters">
        <div className="form-grid" style={{ marginBottom: '16px' }}>
          <div>
            <label style={{ fontWeight: 600 }}>Deposit Withdrawal Shock (₹ Cr)</label>
            <input
              type="number"
              value={withdrawalShock}
              onChange={(e) => setWithdrawalShock(e.target.value)}
              style={{ padding: '8px', fontSize: '13px' }}
            />
          </div>
          <div>
            <label style={{ fontWeight: 600 }}>Funding Rate Change (%)</label>
            <input
              type="number"
              step="0.1"
              value={fundingCostChange}
              onChange={(e) => setFundingCostChange(e.target.value)}
              style={{ padding: '8px', fontSize: '13px' }}
            />
          </div>
          <div>
            <label style={{ fontWeight: 600 }}>FX Currency Outflow (₹ Cr)</label>
            <input
              type="number"
              value={fxShock}
              onChange={(e) => setFxShock(e.target.value)}
              style={{ padding: '8px', fontSize: '13px' }}
            />
          </div>
        </div>

        <button onClick={handleRunScenario} disabled={loading}>
          <Zap size={14} />
          <span>{loading ? 'Simulating Stress Shock...' : 'Execute Stress Scenario'}</span>
        </button>
      </DataPanel>

      {result && (
        <div style={{ marginTop: '20px', display: 'grid', gap: '20px' }}>
          <div className="cards">
            <div className="card">
              <div className="card-label">Execution Mode</div>
              <div className="card-value" style={{ fontSize: '18px', color: '#1e40af' }}>{result.mode || 'SIMULATION'}</div>
            </div>
            <div className="card">
              <div className="card-label">Total Transfer Cost</div>
              <div className="card-value">{formatMoney(result.totalTransferCost)}</div>
            </div>
            <div className="card">
              <div className="card-label">Recommended Transfers</div>
              <div className="card-value">{result.recommendations?.length || 0}</div>
            </div>
            <div className="card">
              <div className="card-label">Breached Constraints</div>
              <div className="card-value" style={{ color: (result.evaluatedConstraints?.filter(c => c.status === 'BREACH').length || 0) > 0 ? '#dc2626' : '#059669' }}>
                {result.evaluatedConstraints?.filter(c => c.status === 'BREACH').length || 0}
              </div>
            </div>
          </div>

          {result.recommendations && result.recommendations.length > 0 && (
            <DataPanel title="Optimal Inter-Branch Transfer Schedule">
              <DataTable
                columns={transferColumns}
                data={result.recommendations}
                defaultPageSize={5}
                showSearch={false}
              />
            </DataPanel>
          )}
        </div>
      )}
    </div>
  );
}
