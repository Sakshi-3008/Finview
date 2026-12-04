import React, { useState } from 'react';
import TopHeader from '../components/TopHeader';
import DataTable from '../components/common/DataTable';
import BranchModal from '../components/common/BranchModal';
import { useTreasury } from '../context/TreasuryContext';
import { formatMoney } from '../utils/formatters';
import { Plus, Edit2, Trash2 } from 'lucide-react';

export default function MonitorPage() {
  const { branches, addBranch, editBranch, removeBranch, refreshAll } = useTreasury();
  const [showModal, setShowModal] = useState(false);
  const [selectedBranch, setSelectedBranch] = useState(null);

  const handleAdd = () => {
    setSelectedBranch(null);
    setShowModal(true);
  };

  const handleEdit = (branch) => {
    setSelectedBranch(branch);
    setShowModal(true);
  };

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Are you sure you want to delete branch "${name}"?`)) return;
    try {
      await removeBranch(id);
    } catch (err) {
      alert('Failed to delete branch');
    }
  };

  const handleSave = async (formData) => {
    try {
      if (formData.id) {
        await editBranch(formData.id, formData);
      } else {
        await addBranch(formData);
      }
      setShowModal(false);
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to save branch');
    }
  };

  const columns = [
    {
      key: 'name',
      title: 'Branch Name',
      sortable: true,
      render: (row) => <b>{row.name}</b>,
    },
    {
      key: 'cash',
      title: 'Current Cash Balance',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.cash),
    },
    {
      key: 'minimum',
      title: 'Minimum Required Buffer',
      sortable: true,
      align: 'right',
      render: (row) => formatMoney(row.minimum),
    },
    {
      key: 'surplus',
      title: 'Surplus / Deficit',
      sortable: true,
      align: 'right',
      render: (row) => {
        const diff = row.cash - row.minimum;
        const color = diff >= 0 ? '#059669' : '#dc2626';
        return <b style={{ color }}>{formatMoney(diff)}</b>;
      },
    },
    {
      key: 'status',
      title: 'Health Status',
      sortable: false,
      align: 'center',
      render: (row) => {
        const isSafe = row.cash >= row.minimum;
        return (
          <span className={`pill ${isSafe ? 'safe' : 'deficit'}`}>
            {isSafe ? 'HEALTHY' : 'DEFICIT BREACH'}
          </span>
        );
      },
    },
    {
      key: 'actions',
      title: 'Actions',
      sortable: false,
      align: 'center',
      render: (row) => (
        <div style={{ display: 'flex', gap: '6px', justifyContent: 'center' }}>
          <button className="secondary" onClick={() => handleEdit(row)} style={{ padding: '4px 8px' }}>
            <Edit2 size={12} />
          </button>
          <button className="danger" onClick={() => handleDelete(row.id || row._id, row.name)} style={{ padding: '4px 8px' }}>
            <Trash2 size={12} />
          </button>
        </div>
      ),
    },
  ];

  return (
    <div>
      <TopHeader title="Branch Liquidity Monitor" subtitle="Network Cash Reserves & Buffer Compliance" onRefresh={refreshAll} />

      {showModal && (
        <BranchModal
          branch={selectedBranch}
          onSave={handleSave}
          onCancel={() => setShowModal(false)}
        />
      )}

      <DataTable
        columns={columns}
        data={branches}
        defaultPageSize={5}
        searchPlaceholder="Search branch by name..."
        actionButton={
          <button onClick={handleAdd}>
            <Plus size={14} />
            <span>Add Branch</span>
          </button>
        }
      />
    </div>
  );
}
