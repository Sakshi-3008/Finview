import React, { useState } from 'react';
import TopHeader from '../components/TopHeader';
import DataTable from '../components/common/DataTable';
import ConstraintModal from '../components/ConstraintModal';
import { useTreasury } from '../context/TreasuryContext';
import { Plus, Edit2, Trash2 } from 'lucide-react';

export default function RiskPolicyPage() {
  const { constraints, addConstraint, editConstraint, removeConstraint, refreshAll } = useTreasury();
  const [showModal, setShowModal] = useState(false);
  const [selectedConstraint, setSelectedConstraint] = useState(null);

  const handleAdd = () => {
    setSelectedConstraint(null);
    setShowModal(true);
  };

  const handleEdit = (item) => {
    setSelectedConstraint(item);
    setShowModal(true);
  };

  const handleDelete = async (code) => {
    if (!window.confirm(`Are you sure you want to delete constraint ${code}?`)) return;
    try {
      await removeConstraint(code);
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete constraint');
    }
  };

  const handleSave = async (formData, isEditing) => {
    try {
      if (isEditing) {
        await editConstraint(formData.code, formData);
      } else {
        await addConstraint(formData);
      }
      setShowModal(false);
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to save constraint');
    }
  };

  const columns = [
    {
      key: 'code',
      title: 'Rule Code',
      sortable: true,
      render: (row) => <b>{row.code}</b>,
    },
    {
      key: 'name',
      title: 'Policy Name',
      sortable: true,
    },
    {
      key: 'type',
      title: 'Category',
      sortable: true,
      render: (row) => <span className="muted">{row.type}</span>,
    },
    {
      key: 'rule',
      title: 'Rule Formula',
      sortable: false,
      render: (row) => <code>{row.variable} {row.operator}</code>,
    },
    {
      key: 'limit',
      title: 'Policy Limit',
      sortable: true,
      align: 'right',
      render: (row) => <b>{row.limit} {row.unit || ''}</b>,
    },
    {
      key: 'severity',
      title: 'Severity Level',
      sortable: true,
      align: 'center',
      render: (row) => {
        const isHigh = row.severity === 'CRITICAL' || row.severity === 'HIGH';
        const isMed = row.severity === 'MEDIUM';
        return (
          <span className={`pill ${isHigh ? 'deficit' : isMed ? 'warning' : 'safe'}`}>
            {row.severity}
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
          <button className="danger" onClick={() => handleDelete(row.code)} style={{ padding: '4px 8px' }}>
            <Trash2 size={12} />
          </button>
        </div>
      ),
    },
  ];

  return (
    <div>
      <TopHeader title="Risk & Policy Management" subtitle="Regulatory Policy Limits & Governance Rules" onRefresh={refreshAll} />

      {showModal && (
        <ConstraintModal
          constraint={selectedConstraint}
          onSave={handleSave}
          onCancel={() => setShowModal(false)}
        />
      )}

      <DataTable
        columns={columns}
        data={constraints}
        defaultPageSize={5}
        searchPlaceholder="Search constraint rules..."
        actionButton={
          <button onClick={handleAdd}>
            <Plus size={14} />
            <span>Add Policy Rule</span>
          </button>
        }
      />
    </div>
  );
}
