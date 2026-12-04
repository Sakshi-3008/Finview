import React, { useState } from 'react';
import { Plus, Edit2, Trash2, FolderOpen, Play } from 'lucide-react';
import ConfirmModal from '../common/ConfirmModal';

export default function LpModelBuilder({
  model,
  setModel,
  onSolve,
  demoModels = [],
  onSelectDemoModel,
  loading,
}) {
  const [deleteTarget, setDeleteTarget] = useState(null); // { type: 'var' | 'constraint', index, name }
  const [errorMessage, setErrorMessage] = useState('');

  if (!model) return null;

  const vars = model.variables || [];
  const constraints = model.constraints || [];

  const handleObjectiveTypeChange = (e) => {
    setModel({ ...model, objectiveType: e.target.value });
  };

  const handleVarChange = (index, field, value) => {
    const updated = [...vars];
    updated[index] = {
      ...updated[index],
      [field]: field === 'objectiveCoefficient' || field === 'minValue' || field === 'maxValue'
        ? (value === '' ? null : Number(value))
        : value,
    };
    setModel({ ...model, variables: updated });
  };

  const handleAddVar = () => {
    if (vars.length >= 3) {
      setErrorMessage('Simplex Visualization supports a maximum of 3 decision variables.');
      return;
    }
    setErrorMessage('');
    const newName = `Asset_${vars.length + 1}`;
    const updatedVars = [...vars, { name: newName, objectiveCoefficient: 5.0, description: '', minValue: 0, maxValue: 1000 }];
    const updatedConstraints = constraints.map((c) => ({
      ...c,
      coefficients: [...(c.coefficients || []), 1.0],
    }));
    setModel({ ...model, variables: updatedVars, constraints: updatedConstraints });
  };

  const confirmDeleteVar = (index) => {
    if (vars.length <= 1) {
      setErrorMessage('Model requires at least 1 decision variable.');
      return;
    }
    setErrorMessage('');
    setDeleteTarget({ type: 'var', index, name: vars[index].name });
  };

  const handleConstraintChange = (cIndex, field, value) => {
    const updated = [...constraints];
    if (field === 'rhs') {
      updated[cIndex].rhs = Number(value);
    } else {
      updated[cIndex][field] = value;
    }
    setModel({ ...model, constraints: updated });
  };

  const handleCoefChange = (cIndex, vIndex, value) => {
    const updated = [...constraints];
    const coefs = [...(updated[cIndex].coefficients || [])];
    coefs[vIndex] = Number(value);
    updated[cIndex].coefficients = coefs;
    setModel({ ...model, constraints: updated });
  };

  const handleAddConstraint = () => {
    const newConstraint = {
      name: `Constraint_${constraints.length + 1}`,
      coefficients: vars.map(() => 1.0),
      operator: '<=',
      rhs: 500.0,
    };
    setModel({ ...model, constraints: [...constraints, newConstraint] });
  };

  const confirmDeleteConstraint = (index) => {
    if (constraints.length <= 1) {
      setErrorMessage('Model requires at least 1 constraint.');
      return;
    }
    setErrorMessage('');
    setDeleteTarget({ type: 'constraint', index, name: constraints[index].name });
  };

  const executeDelete = () => {
    if (!deleteTarget) return;
    if (deleteTarget.type === 'var') {
      const updatedVars = vars.filter((_, i) => i !== deleteTarget.index);
      const updatedConstraints = constraints.map((c) => ({
        ...c,
        coefficients: (c.coefficients || []).filter((_, i) => i !== deleteTarget.index),
      }));
      setModel({ ...model, variables: updatedVars, constraints: updatedConstraints });
    } else if (deleteTarget.type === 'constraint') {
      const updatedConstraints = constraints.filter((_, i) => i !== deleteTarget.index);
      setModel({ ...model, constraints: updatedConstraints });
    }
    setDeleteTarget(null);
  };

  return (
    <div style={{ background: '#ffffff', border: '1px solid #d8e0ea', borderRadius: '8px', overflow: 'hidden' }}>
      {deleteTarget && (
        <ConfirmModal
          title={`Delete ${deleteTarget.type === 'var' ? 'Decision Variable' : 'Constraint'}`}
          message={`Are you sure you want to remove "${deleteTarget.name}" from the optimization model?`}
          onConfirm={executeDelete}
          onCancel={() => setDeleteTarget(null)}
        />
      )}

      {/* Header bar */}
      <div
        style={{
          padding: '12px 18px',
          background: '#f8fafc',
          borderBottom: '1px solid #e2e8f0',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '12px',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px', flexWrap: 'wrap' }}>
          <div>
            <label style={{ margin: 0, fontSize: '11px', color: '#64748b' }}>Model Objective</label>
            <select
              value={model.objectiveType || 'MAXIMIZE'}
              onChange={handleObjectiveTypeChange}
              style={{ width: '130px', padding: '4px 8px', fontSize: '12px', fontWeight: 700 }}
            >
              <option value="MAXIMIZE">MAXIMIZE Z</option>
              <option value="MINIMIZE">MINIMIZE Z</option>
            </select>
          </div>

          <div style={{ fontSize: '12px', color: '#475569' }}>
            Variables: <b style={{ color: vars.length >= 3 ? '#991b1b' : '#059669' }}>{vars.length} / 3 Max</b>
          </div>
        </div>

        {/* Demo Model Selector */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <FolderOpen size={14} color="#475569" />
          <select
            style={{
              width: '210px',
              padding: '5px 8px',
              fontSize: '12px',
              borderRadius: '6px',
              border: '1px solid #cbd5e1',
              background: '#ffffff',
              color: '#0f172a',
              fontWeight: 600,
            }}
            onChange={(e) => {
              const selected = demoModels.find((m) => m.id === e.target.value);
              if (selected && onSelectDemoModel) {
                onSelectDemoModel(selected);
              }
            }}
            defaultValue=""
          >
            <option value="" disabled>Load Demo Model...</option>
            {demoModels.map((dm) => (
              <option key={dm.id} value={dm.id}>
                {dm.name} ({dm.variables?.length} Vars)
              </option>
            ))}
          </select>
        </div>
      </div>

      <div style={{ padding: '16px', display: 'grid', gap: '16px' }}>
        {/* Error Alert */}
        {errorMessage && (
          <div style={{ padding: '8px 12px', background: '#fef2f2', border: '1px solid #fca5a5', color: '#991b1b', borderRadius: '6px', fontSize: '12px' }}>
            ⚠️ {errorMessage}
          </div>
        )}

        {/* 1. DECISION VARIABLES COMPACT TABLE */}
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
            <b style={{ fontSize: '13px', color: '#0f172a' }}>Decision Variables (Max 3)</b>
            <button
              className="secondary"
              onClick={handleAddVar}
              disabled={vars.length >= 3}
              style={{ padding: '4px 10px', fontSize: '11px', opacity: vars.length >= 3 ? 0.5 : 1 }}
            >
              <Plus size={12} /> Add Variable
            </button>
          </div>

          {vars.length === 0 ? (
            <div style={{ padding: '16px', background: '#f8fafc', border: '1px dashed #cbd5e1', borderRadius: '6px', textAlign: 'center', fontSize: '12px', color: '#64748b' }}>
              No decision variables configured.
            </div>
          ) : (
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '12px' }}>
                <thead>
                  <tr style={{ background: '#f1f5f9', color: '#475569', fontSize: '11px', textTransform: 'uppercase' }}>
                    <th style={{ padding: '8px' }}>Variable Name</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Return Coeff (c_i %)</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Min Value</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Max Value</th>
                    <th style={{ padding: '8px', textAlign: 'center' }}>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {vars.map((v, idx) => (
                    <tr key={idx} style={{ borderBottom: '1px solid #e2e8f0' }}>
                      <td style={{ padding: '6px 8px' }}>
                        <input
                          value={v.name}
                          onChange={(e) => handleVarChange(idx, 'name', e.target.value)}
                          style={{ padding: '4px 8px', fontSize: '12px', fontWeight: 600, width: '140px' }}
                        />
                      </td>
                      <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                        <input
                          type="number"
                          step="0.01"
                          value={v.objectiveCoefficient}
                          onChange={(e) => handleVarChange(idx, 'objectiveCoefficient', e.target.value)}
                          style={{ padding: '4px 8px', fontSize: '12px', textAlign: 'right', width: '90px', fontWeight: 'bold' }}
                        />
                      </td>
                      <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                        <input
                          type="number"
                          value={v.minValue !== undefined ? v.minValue : 0}
                          onChange={(e) => handleVarChange(idx, 'minValue', e.target.value)}
                          style={{ padding: '4px 8px', fontSize: '12px', textAlign: 'right', width: '80px' }}
                        />
                      </td>
                      <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                        <input
                          type="number"
                          value={v.maxValue !== undefined && v.maxValue !== null ? v.maxValue : ''}
                          onChange={(e) => handleVarChange(idx, 'maxValue', e.target.value)}
                          placeholder="None"
                          style={{ padding: '4px 8px', fontSize: '12px', textAlign: 'right', width: '80px' }}
                        />
                      </td>
                      <td style={{ padding: '6px 8px', textAlign: 'center' }}>
                        <button
                          className="secondary"
                          onClick={() => confirmDeleteVar(idx)}
                          style={{ padding: '3px 8px', color: '#991b1b', borderColor: '#fca5a5', background: '#fef2f2' }}
                        >
                          <Trash2 size={12} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        {/* 2. CONSTRAINTS COMPACT TABLE */}
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
            <b style={{ fontSize: '13px', color: '#0f172a' }}>Linear Constraints</b>
            <button className="secondary" onClick={handleAddConstraint} style={{ padding: '4px 10px', fontSize: '11px' }}>
              <Plus size={12} /> Add Constraint
            </button>
          </div>

          {constraints.length === 0 ? (
            <div style={{ padding: '16px', background: '#f8fafc', border: '1px dashed #cbd5e1', borderRadius: '6px', textAlign: 'center', fontSize: '12px', color: '#64748b' }}>
              No constraints configured.
            </div>
          ) : (
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '12px' }}>
                <thead>
                  <tr style={{ background: '#f1f5f9', color: '#475569', fontSize: '11px', textTransform: 'uppercase' }}>
                    <th style={{ padding: '8px' }}>Constraint Name</th>
                    {vars.map((v) => (
                      <th key={v.name} style={{ padding: '8px', textAlign: 'center' }}>
                        {v.name} Coeff
                      </th>
                    ))}
                    <th style={{ padding: '8px', textAlign: 'center' }}>Operator</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Limit (RHS Cr)</th>
                    <th style={{ padding: '8px', textAlign: 'center' }}>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {constraints.map((c, cIdx) => (
                    <tr key={cIdx} style={{ borderBottom: '1px solid #e2e8f0' }}>
                      <td style={{ padding: '6px 8px' }}>
                        <input
                          value={c.name}
                          onChange={(e) => handleConstraintChange(cIdx, 'name', e.target.value)}
                          style={{ padding: '4px 8px', fontSize: '12px', width: '180px' }}
                        />
                      </td>
                      {vars.map((v, vIdx) => (
                        <td key={vIdx} style={{ padding: '6px 8px', textAlign: 'center' }}>
                          <input
                            type="number"
                            step="0.1"
                            value={c.coefficients && c.coefficients[vIdx] !== undefined ? c.coefficients[vIdx] : 0}
                            onChange={(e) => handleCoefChange(cIdx, vIdx, e.target.value)}
                            style={{ width: '65px', padding: '4px 6px', textAlign: 'center', fontSize: '12px' }}
                          />
                        </td>
                      ))}
                      <td style={{ padding: '6px 8px', textAlign: 'center' }}>
                        <select
                          value={c.operator || '<='}
                          onChange={(e) => handleConstraintChange(cIdx, 'operator', e.target.value)}
                          style={{ width: '65px', padding: '4px', fontSize: '12px' }}
                        >
                          <option value="<=">&lt;=</option>
                          <option value=">=">&gt;=</option>
                          <option value="=">=</option>
                        </select>
                      </td>
                      <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                        <input
                          type="number"
                          value={c.rhs}
                          onChange={(e) => handleConstraintChange(cIdx, 'rhs', e.target.value)}
                          style={{ width: '85px', padding: '4px 6px', textAlign: 'right', fontSize: '12px', fontWeight: 'bold' }}
                        />
                      </td>
                      <td style={{ padding: '6px 8px', textAlign: 'center' }}>
                        <button
                          className="secondary"
                          onClick={() => confirmDeleteConstraint(cIdx)}
                          style={{ padding: '3px 8px', color: '#991b1b', borderColor: '#fca5a5', background: '#fef2f2' }}
                        >
                          <Trash2 size={12} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
