import React, { useState, useEffect } from 'react';

export default function ConstraintModal({ constraint, onSave, onCancel }) {
  const isEditing = Boolean(constraint && constraint.code);
  const [formState, setFormState] = useState({
    code: '',
    name: '',
    type: 'LIQUIDITY',
    variable: '',
    operator: '>=',
    limit: 0,
    unit: 'Cr',
    severity: 'MEDIUM',
    enabled: true,
  });

  useEffect(() => {
    if (constraint) {
      setFormState({
        code: constraint.code || '',
        name: constraint.name || '',
        type: constraint.type || 'LIQUIDITY',
        variable: constraint.variable || '',
        operator: constraint.operator || '>=',
        limit: constraint.limit !== undefined ? constraint.limit : 0,
        unit: constraint.unit || 'Cr',
        severity: constraint.severity || 'MEDIUM',
        enabled: constraint.enabled !== false,
      });
    }
  }, [constraint]);

  const handleChange = (e) => {
    const { id, value } = e.target;
    setFormState((prev) => ({
      ...prev,
      [id]: id === 'limit' ? Number(value) : value,
    }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!formState.code || !formState.name || !formState.variable) {
      alert('Code, Name, and Variable are required');
      return;
    }
    onSave(formState, isEditing);
  };

  return (
    <div className="panel" style={{ marginTop: '16px', border: '2px solid var(--blue)' }}>
      <h3>{isEditing ? 'Edit Constraint' : 'Add Constraint'}</h3>
      <form onSubmit={handleSubmit}>
        <div className="form-grid">
          <div>
            <label>Code</label>
            <input
              id="code"
              value={formState.code}
              onChange={handleChange}
              disabled={isEditing}
              placeholder="e.g. C021"
            />
          </div>
          <div>
            <label>Name</label>
            <input
              id="name"
              value={formState.name}
              onChange={handleChange}
              placeholder="Minimum Cash Buffer"
            />
          </div>
          <div>
            <label>Type</label>
            <input id="type" value={formState.type} onChange={handleChange} />
          </div>
          <div>
            <label>Variable</label>
            <input
              id="variable"
              value={formState.variable}
              onChange={handleChange}
              placeholder="totalLiquidity"
            />
          </div>
          <div>
            <label>Operator</label>
            <select id="operator" value={formState.operator} onChange={handleChange}>
              <option value=">=">&gt;=</option>
              <option value="<=">&lt;=</option>
            </select>
          </div>
          <div>
            <label>Limit</label>
            <input
              id="limit"
              type="number"
              value={formState.limit}
              onChange={handleChange}
            />
          </div>
          <div>
            <label>Unit</label>
            <input id="unit" value={formState.unit} onChange={handleChange} />
          </div>
          <div>
            <label>Severity</label>
            <select id="severity" value={formState.severity} onChange={handleChange}>
              <option value="LOW">LOW</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HIGH">HIGH</option>
              <option value="CRITICAL">CRITICAL</option>
            </select>
          </div>
        </div>
        <br />
        <div className="actions">
          <button type="submit">Save Constraint</button>
          <button type="button" className="secondary" onClick={onCancel}>
            Cancel
          </button>
        </div>
      </form>
    </div>
  );
}
