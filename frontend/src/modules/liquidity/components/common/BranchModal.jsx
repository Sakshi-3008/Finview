import React, { useState, useEffect } from 'react';
import { X, Check, AlertCircle } from 'lucide-react';

export default function BranchModal({ branch, onSave, onCancel }) {
  const [name, setName] = useState('');
  const [cash, setCash] = useState(1000);
  const [minimum, setMinimum] = useState(1000);
  const [error, setError] = useState('');

  const isEditing = Boolean(branch && (branch.id || branch._id));

  useEffect(() => {
    if (branch) {
      setName(branch.name || '');
      setCash(branch.cash !== undefined ? branch.cash : 1000);
      setMinimum(branch.minimum !== undefined ? branch.minimum : 1000);
    }
  }, [branch]);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!name.trim()) {
      setError('Branch name is required.');
      return;
    }
    if (isNaN(cash) || Number(cash) < 0) {
      setError('Cash balance must be a non-negative number.');
      return;
    }
    if (isNaN(minimum) || Number(minimum) < 0) {
      setError('Minimum liquidity requirement must be a non-negative number.');
      return;
    }

    setError('');
    onSave({
      id: branch?.id || branch?._id,
      name: name.trim(),
      cash: Number(cash),
      minimum: Number(minimum)
    });
  };

  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        background: 'rgba(15, 23, 42, 0.6)',
        backdropFilter: 'blur(3px)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 9999
      }}
    >
      <div
        style={{
          background: '#ffffff',
          borderRadius: '8px',
          width: '420px',
          maxWidth: '90%',
          boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)',
          overflow: 'hidden'
        }}
      >
        <div
          style={{
            padding: '16px 20px',
            background: '#0f172a',
            color: '#ffffff',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center'
          }}
        >
          <h3 style={{ margin: 0, fontSize: '16px', color: '#ffffff' }}>
            {isEditing ? `Edit Branch: ${branch.name}` : 'Add New Branch Liquidity Record'}
          </h3>
          <X size={18} style={{ cursor: 'pointer', opacity: 0.8 }} onClick={onCancel} />
        </div>

        <form onSubmit={handleSubmit} style={{ padding: '20px' }}>
          {error && (
            <div
              style={{
                padding: '10px',
                background: '#fef2f2',
                border: '1px solid #fca5a5',
                color: '#991b1b',
                borderRadius: '6px',
                marginBottom: '16px',
                fontSize: '12px',
                display: 'flex',
                alignItems: 'center',
                gap: '6px'
              }}
            >
              <AlertCircle size={14} />
              <span>{error}</span>
            </div>
          )}

          <div style={{ marginBottom: '14px' }}>
            <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: '#334155', marginBottom: '4px' }}>
              Branch Name <span style={{ color: '#dc2626' }}>*</span>
            </label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g. Hyderabad, Kolkata"
              style={{ width: '100%', padding: '8px 12px', fontSize: '13px' }}
            />
          </div>

          <div style={{ marginBottom: '14px' }}>
            <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: '#334155', marginBottom: '4px' }}>
              Current Cash Balance (₹ Cr) <span style={{ color: '#dc2626' }}>*</span>
            </label>
            <input
              type="number"
              step="0.01"
              value={cash}
              onChange={(e) => setCash(e.target.value)}
              style={{ width: '100%', padding: '8px 12px', fontSize: '13px', fontWeight: 'bold' }}
            />
          </div>

          <div style={{ marginBottom: '20px' }}>
            <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: '#334155', marginBottom: '4px' }}>
              Minimum Required Buffer (₹ Cr) <span style={{ color: '#dc2626' }}>*</span>
            </label>
            <input
              type="number"
              step="0.01"
              value={minimum}
              onChange={(e) => setMinimum(e.target.value)}
              style={{ width: '100%', padding: '8px 12px', fontSize: '13px' }}
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '10px' }}>
            <button type="button" className="secondary" onClick={onCancel}>
              Cancel
            </button>
            <button type="submit">
              <Check size={14} />
              <span>{isEditing ? 'Save Changes' : 'Create Branch'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
