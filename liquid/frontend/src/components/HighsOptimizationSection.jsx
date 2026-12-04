import React, { useState } from 'react';
import { Plus, Trash2, Cpu, Play, CheckCircle2, RotateCw } from 'lucide-react';
import { solveHighs } from '../services/optimizationService';


export default function HighsOptimizationSection() {
  const [objective, setObjective] = useState('MAX');
  const [variables, setVariables] = useState(['Cash', 'TBill', 'Repo', 'CommercialPaper', 'GovtBond']);
  const [coefficients, setCoefficients] = useState([6.0, 6.85, 6.50, 7.20, 7.50]);
  const [lowerBounds, setLowerBounds] = useState([200, 0, 0, 0, 0]);
  const [upperBounds, setUpperBounds] = useState([700, 600, 500, 400, 300]);
  
  const [constraints, setConstraints] = useState([
    {
      coefficients: [1, 1, 1, 1, 1],
      operator: '<=',
      rhs: 1800,
    },
    {
      coefficients: [0, 1, 0, 1, 1],
      operator: '<=',
      rhs: 1000,
    },
    {
      coefficients: [1, 0, 1, 0, 0],
      operator: '>=',
      rhs: 400,
    }
  ]);

  const [loading, setLoading] = useState(false);
  const [highsResult, setHighsResult] = useState(null);
  const [errorMessage, setErrorMessage] = useState('');

  // Add a new variable
  const handleAddVariable = () => {
    const newVarName = `Asset_${variables.length + 1}`;
    setVariables([...variables, newVarName]);
    setCoefficients([...coefficients, 5.0]);
    setLowerBounds([...lowerBounds, 0]);
    setUpperBounds([...upperBounds, 500]);
    setConstraints(constraints.map(c => ({
      ...c,
      coefficients: [...c.coefficients, 1.0]
    })));
  };

  const handleRemoveVariable = (idx) => {
    if (variables.length <= 1) {
      setErrorMessage('HiGHS Model requires at least 1 decision variable.');
      return;
    }
    setErrorMessage('');
    setVariables(variables.filter((_, i) => i !== idx));
    setCoefficients(coefficients.filter((_, i) => i !== idx));
    setLowerBounds(lowerBounds.filter((_, i) => i !== idx));
    setUpperBounds(upperBounds.filter((_, i) => i !== idx));
    setConstraints(constraints.map(c => ({
      ...c,
      coefficients: c.coefficients.filter((_, i) => i !== idx)
    })));
  };

  // Add a new constraint
  const handleAddConstraint = () => {
    setConstraints([
      ...constraints,
      {
        coefficients: variables.map(() => 1.0),
        operator: '<=',
        rhs: 1000
      }
    ]);
  };

  const handleRemoveConstraint = (idx) => {
    if (constraints.length <= 1) {
      setErrorMessage('HiGHS Model requires at least 1 constraint.');
      return;
    }
    setErrorMessage('');
    setConstraints(constraints.filter((_, i) => i !== idx));
  };

  const handleSolveHighs = async () => {
    try {
      setLoading(true);
      setErrorMessage('');
      const requestPayload = {
        objective,
        variables,
        coefficients: coefficients.map(Number),
        constraints: constraints.map(c => ({
          coefficients: c.coefficients.map(Number),
          operator: c.operator,
          rhs: Number(c.rhs)
        })),
        lower_bounds: lowerBounds.map(Number),
        upper_bounds: upperBounds.map(Number)
      };

      try {
        // Try via Spring Boot proxy first
        const res = await solveHighs(requestPayload);
        setHighsResult(res);
      } catch (springErr) {
        // Direct call fallback to Python service (http://localhost:8000/optimize)
        console.warn('Spring Boot proxy endpoint not recompiled yet, attempting direct call to Python HiGHS microservice...', springErr);
        const directRes = await fetch('http://127.0.0.1:8000/optimize', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(requestPayload)
        });
        if (!directRes.ok) {
          throw new Error(`Python microservice error: status ${directRes.status}`);
        }
        const data = await directRes.json();
        setHighsResult(data);
      }
    } catch (err) {
      console.error('HiGHS solver request failed:', err);
      setErrorMessage(err.message || 'Failed to execute HiGHS solver. Make sure Python microservice (port 8000) is running.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ display: 'grid', gap: '20px', marginTop: '10px' }}>
      {/* Section Header */}
      <div style={{ background: '#0f172a', padding: '18px 24px', borderRadius: '8px', color: '#ffffff', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <Cpu size={20} color="#38bdf8" />
            <h3 style={{ margin: 0, fontSize: '18px', fontWeight: 700, color: '#ffffff' }}>HiGHS Optimization</h3>
            <span style={{ background: '#0284c7', color: '#ffffff', fontSize: '11px', fontWeight: 700, padding: '2px 8px', borderRadius: '12px' }}>MORE DIMENSIONS</span>
          </div>
          <p style={{ margin: '4px 0 0 0', fontSize: '13px', color: '#94a3b8' }}>
            Solve larger-dimensional linear programming problems with high-performance C++ HiGHS solver engine.
          </p>
        </div>

        <button
          onClick={handleSolveHighs}
          disabled={loading}
          style={{
            padding: '10px 22px',
            fontSize: '13px',
            fontWeight: 700,
            background: '#0284c7',
            borderColor: '#0369a1',
            color: '#ffffff',
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            borderRadius: '6px'
          }}
        >
          {loading ? (
            <>
              <RotateCw size={15} className="animate-spin" />
              <span>SOLVING WITH HiGHS...</span>
            </>
          ) : (
            <>
              <Play size={15} />
              <span>RUN HiGHS SOLVER</span>
            </>
          )}
        </button>
      </div>

      {errorMessage && (
        <div style={{ padding: '12px', background: '#fef2f2', border: '1px solid #fca5a5', color: '#991b1b', borderRadius: '6px', fontSize: '13px' }}>
          ⚠️ {errorMessage}
        </div>
      )}

      {/* Model Definition Card */}
      <div style={{ background: '#ffffff', border: '1px solid #d8e0ea', borderRadius: '8px', padding: '20px', display: 'grid', gap: '18px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #e2e8f0', pb: '12px', paddingBottom: '12px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            <span style={{ fontSize: '13px', fontWeight: 700, color: '#0f172a' }}>Objective Sense:</span>
            <select
              value={objective}
              onChange={(e) => setObjective(e.target.value)}
              style={{ padding: '5px 12px', fontSize: '12px', fontWeight: 700, borderRadius: '4px', border: '1px solid #cbd5e1' }}
            >
              <option value="MAX">MAXIMIZE Return</option>
              <option value="MIN">MINIMIZE Risk / Cost</option>
            </select>
          </div>
          <span style={{ fontSize: '12px', color: '#64748b' }}>Active Dimensions: <b>{variables.length} Variables</b> | <b>{constraints.length} Constraints</b></span>
        </div>

        {/* Variables Definition */}
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
            <b style={{ fontSize: '13px', color: '#0f172a' }}>Decision Variables ({variables.length})</b>
            <button className="secondary" onClick={handleAddVariable} style={{ padding: '4px 10px', fontSize: '11px' }}>
              <Plus size={12} /> Add Dimension
            </button>
          </div>

          <div style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '12px' }}>
              <thead>
                <tr style={{ background: '#f1f5f9', color: '#475569', fontSize: '11px', textTransform: 'uppercase' }}>
                  <th style={{ padding: '8px' }}>Variable Name</th>
                  <th style={{ padding: '8px', textAlign: 'right' }}>Objective Coeff</th>
                  <th style={{ padding: '8px', textAlign: 'right' }}>Lower Bound</th>
                  <th style={{ padding: '8px', textAlign: 'right' }}>Upper Bound</th>
                  <th style={{ padding: '8px', textAlign: 'center' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {variables.map((vName, idx) => (
                  <tr key={idx} style={{ borderBottom: '1px solid #e2e8f0' }}>
                    <td style={{ padding: '6px 8px' }}>
                      <input
                        value={vName}
                        onChange={(e) => {
                          const updated = [...variables];
                          updated[idx] = e.target.value;
                          setVariables(updated);
                        }}
                        style={{ padding: '4px 8px', fontSize: '12px', fontWeight: 600, width: '150px' }}
                      />
                    </td>
                    <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                      <input
                        type="number"
                        step="0.01"
                        value={coefficients[idx]}
                        onChange={(e) => {
                          const updated = [...coefficients];
                          updated[idx] = e.target.value;
                          setCoefficients(updated);
                        }}
                        style={{ padding: '4px 8px', fontSize: '12px', textAlign: 'right', width: '90px', fontWeight: 'bold' }}
                      />
                    </td>
                    <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                      <input
                        type="number"
                        value={lowerBounds[idx]}
                        onChange={(e) => {
                          const updated = [...lowerBounds];
                          updated[idx] = e.target.value;
                          setLowerBounds(updated);
                        }}
                        style={{ padding: '4px 8px', fontSize: '12px', textAlign: 'right', width: '80px' }}
                      />
                    </td>
                    <td style={{ padding: '6px 8px', textAlign: 'right' }}>
                      <input
                        type="number"
                        value={upperBounds[idx]}
                        onChange={(e) => {
                          const updated = [...upperBounds];
                          updated[idx] = e.target.value;
                          setUpperBounds(updated);
                        }}
                        style={{ padding: '4px 8px', fontSize: '12px', textAlign: 'right', width: '80px' }}
                      />
                    </td>
                    <td style={{ padding: '6px 8px', textAlign: 'center' }}>
                      <button
                        className="secondary"
                        onClick={() => handleRemoveVariable(idx)}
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
        </div>

        {/* Constraints Definition */}
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
            <b style={{ fontSize: '13px', color: '#0f172a' }}>Linear Constraints ({constraints.length})</b>
            <button className="secondary" onClick={handleAddConstraint} style={{ padding: '4px 10px', fontSize: '11px' }}>
              <Plus size={12} /> Add Constraint
            </button>
          </div>

          <div style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '12px' }}>
              <thead>
                <tr style={{ background: '#f1f5f9', color: '#475569', fontSize: '11px', textTransform: 'uppercase' }}>
                  <th style={{ padding: '8px' }}>#</th>
                  {variables.map((vName) => (
                    <th key={vName} style={{ padding: '8px', textAlign: 'center' }}>
                      {vName}
                    </th>
                  ))}
                  <th style={{ padding: '8px', textAlign: 'center' }}>Operator</th>
                  <th style={{ padding: '8px', textAlign: 'right' }}>RHS Value</th>
                  <th style={{ padding: '8px', textAlign: 'center' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {constraints.map((c, cIdx) => (
                  <tr key={cIdx} style={{ borderBottom: '1px solid #e2e8f0' }}>
                    <td style={{ padding: '6px 8px', color: '#64748b', fontWeight: 600 }}>C{cIdx + 1}</td>
                    {variables.map((_, vIdx) => (
                      <td key={vIdx} style={{ padding: '6px 8px', textAlign: 'center' }}>
                        <input
                          type="number"
                          step="0.1"
                          value={c.coefficients[vIdx] !== undefined ? c.coefficients[vIdx] : 0}
                          onChange={(e) => {
                            const updated = [...constraints];
                            const coefs = [...updated[cIdx].coefficients];
                            coefs[vIdx] = Number(e.target.value);
                            updated[cIdx].coefficients = coefs;
                            setConstraints(updated);
                          }}
                          style={{ width: '60px', padding: '4px 6px', textAlign: 'center', fontSize: '12px' }}
                        />
                      </td>
                    ))}
                    <td style={{ padding: '6px 8px', textAlign: 'center' }}>
                      <select
                        value={c.operator}
                        onChange={(e) => {
                          const updated = [...constraints];
                          updated[cIdx].operator = e.target.value;
                          setConstraints(updated);
                        }}
                        style={{ width: '60px', padding: '4px', fontSize: '12px' }}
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
                        onChange={(e) => {
                          const updated = [...constraints];
                          updated[cIdx].rhs = Number(e.target.value);
                          setConstraints(updated);
                        }}
                        style={{ width: '85px', padding: '4px 6px', textAlign: 'right', fontSize: '12px', fontWeight: 'bold' }}
                      />
                    </td>
                    <td style={{ padding: '6px 8px', textAlign: 'center' }}>
                      <button
                        className="secondary"
                        onClick={() => handleRemoveConstraint(cIdx)}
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
        </div>
      </div>

      {/* HiGHS Optimization Results */}
      {highsResult ? (
        <div style={{ background: '#ffffff', border: '1px solid #cbd5e1', borderRadius: '8px', padding: '20px', display: 'grid', gap: '16px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #e2e8f0', paddingBottom: '12px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <CheckCircle2 size={18} color="#059669" />
              <b style={{ fontSize: '15px', color: '#0f172a' }}>HiGHS Optimization Result: <span style={{ color: '#059669' }}>{highsResult.status}</span></b>
            </div>
            <span style={{ fontSize: '12px', color: '#64748b' }}>Solver Time: <b>{(highsResult.solver_time_seconds * 1000).toFixed(2)} ms</b></span>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '16px' }}>
            <div style={{ background: '#f8fafc', border: '1px solid #e2e8f0', borderRadius: '6px', padding: '14px' }}>
              <span style={{ fontSize: '12px', color: '#64748b', textTransform: 'uppercase', fontWeight: 600 }}>Objective Value ({objective})</span>
              <div style={{ fontSize: '22px', fontWeight: 800, color: '#0f172a', marginTop: '4px' }}>
                {highsResult.objective_value?.toLocaleString(undefined, { maximumFractionDigits: 2 })}
              </div>
            </div>

            <div style={{ background: '#f8fafc', border: '1px solid #e2e8f0', borderRadius: '6px', padding: '14px' }}>
              <span style={{ fontSize: '12px', color: '#64748b', textTransform: 'uppercase', fontWeight: 600 }}>Allocated Dimensions</span>
              <div style={{ fontSize: '22px', fontWeight: 800, color: '#0284c7', marginTop: '4px' }}>
                {Object.keys(highsResult.variables || {}).length} Variables
              </div>
            </div>
          </div>

          {/* Variables Table */}
          <div>
            <h4 style={{ margin: '0 0 8px 0', fontSize: '13px', color: '#0f172a' }}>Optimal Variable Allocations</h4>
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '12px' }}>
                <thead>
                  <tr style={{ background: '#f1f5f9', color: '#475569', fontSize: '11px', textTransform: 'uppercase' }}>
                    <th style={{ padding: '8px' }}>Variable Name</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Objective Coeff</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Optimal Value</th>
                    <th style={{ padding: '8px', textAlign: 'right' }}>Contribution to Obj</th>
                  </tr>
                </thead>
                <tbody>
                  {Object.entries(highsResult.variables || {}).map(([varName, val], idx) => {
                    const coeff = coefficients[variables.indexOf(varName)] || 0;
                    const contrib = val * coeff;
                    return (
                      <tr key={varName} style={{ borderBottom: '1px solid #e2e8f0' }}>
                        <td style={{ padding: '8px', fontWeight: 600, color: '#0f172a' }}>{varName}</td>
                        <td style={{ padding: '8px', textAlign: 'right', color: '#64748b' }}>{coeff}</td>
                        <td style={{ padding: '8px', textAlign: 'right', fontWeight: 700, color: '#0284c7' }}>{val.toLocaleString()}</td>
                        <td style={{ padding: '8px', textAlign: 'right', fontWeight: 600, color: '#059669' }}>{contrib.toLocaleString(undefined, { maximumFractionDigits: 2 })}</td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>

          {/* Constraint Slacks Table */}
          {highsResult.constraint_slacks && highsResult.constraint_slacks.length > 0 && (
            <div>
              <h4 style={{ margin: '8px 0 8px 0', fontSize: '13px', color: '#0f172a' }}>Constraint Slack Analysis</h4>
              <div style={{ overflowX: 'auto' }}>
                <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '12px' }}>
                  <thead>
                    <tr style={{ background: '#f1f5f9', color: '#475569', fontSize: '11px', textTransform: 'uppercase' }}>
                      <th style={{ padding: '8px' }}>Constraint</th>
                      <th style={{ padding: '8px', textAlign: 'center' }}>Operator</th>
                      <th style={{ padding: '8px', textAlign: 'right' }}>RHS</th>
                      <th style={{ padding: '8px', textAlign: 'right' }}>Slack Remaining</th>
                      <th style={{ padding: '8px', textAlign: 'center' }}>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {highsResult.constraint_slacks.map((slackVal, idx) => {
                      const c = constraints[idx];
                      const isBinding = Math.abs(slackVal) < 1e-5;
                      return (
                        <tr key={idx} style={{ borderBottom: '1px solid #e2e8f0' }}>
                          <td style={{ padding: '8px', fontWeight: 600 }}>Constraint #{idx + 1}</td>
                          <td style={{ padding: '8px', textAlign: 'center' }}>{c?.operator || '<='}</td>
                          <td style={{ padding: '8px', textAlign: 'right' }}>{c?.rhs}</td>
                          <td style={{ padding: '8px', textAlign: 'right', fontWeight: 600 }}>{slackVal.toFixed(2)}</td>
                          <td style={{ padding: '8px', textAlign: 'center' }}>
                            <span style={{
                              padding: '2px 8px',
                              borderRadius: '12px',
                              fontSize: '11px',
                              fontWeight: 700,
                              background: isBinding ? '#fef2f2' : '#f0fdf4',
                              color: isBinding ? '#991b1b' : '#166534',
                              border: `1px solid ${isBinding ? '#fca5a5' : '#bbf7d0'}`
                            }}>
                              {isBinding ? 'BINDING' : 'NON-BINDING'}
                            </span>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      ) : (
        <div style={{ padding: '24px', background: '#ffffff', border: '1px dashed #cbd5e1', borderRadius: '8px', textAlign: 'center', color: '#64748b', fontSize: '13px' }}>
          No HiGHS optimization model has been run yet. Click <b>RUN HiGHS SOLVER</b> above to compute high-dimensional solution.
        </div>
      )}
    </div>
  );
}
