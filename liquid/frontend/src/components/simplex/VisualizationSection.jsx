import React, { useState } from 'react';
import SimplexGraph2D from './SimplexGraph2D';
import SimplexGraph3D from './SimplexGraph3D';
import SimplexCharts from './SimplexCharts';
import { Layers, PieChart, BarChart2 } from 'lucide-react';

export default function VisualizationSection({ solution, model }) {
  const [activeTab, setActiveTab] = useState('geometry'); // 'geometry', 'allocation', 'utilization'

  if (!solution) return null;

  const varCount = model?.variables?.length || 0;

  return (
    <div style={{ background: '#ffffff', border: '1px solid #d8e0ea', borderRadius: '8px', overflow: 'hidden' }}>
      {/* Tab Selector Header */}
      <div
        style={{
          padding: '10px 16px',
          background: '#f8fafc',
          borderBottom: '1px solid #e2e8f0',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '10px',
        }}
      >
        <div style={{ fontWeight: 700, fontSize: '13px', color: '#0f172a' }}>
          Optimization Visualization
        </div>

        <div style={{ display: 'flex', gap: '6px', background: '#e2e8f0', padding: '3px', borderRadius: '6px' }}>
          <button
            className={activeTab === 'geometry' ? '' : 'secondary'}
            onClick={() => setActiveTab('geometry')}
            style={{ padding: '5px 12px', fontSize: '11px' }}
          >
            <Layers size={12} />
            <span>Feasible Region ({varCount}D)</span>
          </button>
          <button
            className={activeTab === 'allocation' ? '' : 'secondary'}
            onClick={() => setActiveTab('allocation')}
            style={{ padding: '5px 12px', fontSize: '11px' }}
          >
            <PieChart size={12} />
            <span>Allocation Breakdown</span>
          </button>
          <button
            className={activeTab === 'utilization' ? '' : 'secondary'}
            onClick={() => setActiveTab('utilization')}
            style={{ padding: '5px 12px', fontSize: '11px' }}
          >
            <BarChart2 size={12} />
            <span>Constraint Utilization</span>
          </button>
        </div>
      </div>

      {/* Render ONLY ONE focused graph at a time */}
      <div style={{ padding: '16px' }}>
        {activeTab === 'geometry' && (
          <>
            {varCount === 2 && solution.graphData2D && (
              <SimplexGraph2D graphData={solution.graphData2D} />
            )}
            {varCount === 3 && solution.graphData3D && (
              <SimplexGraph3D graphData3D={solution.graphData3D} solution={solution} />
            )}
            {varCount !== 2 && varCount !== 3 && (
              <div className="muted" style={{ padding: '24px', textAlign: 'center' }}>
                Geometry graph is available for 2 or 3 decision variables.
              </div>
            )}
          </>
        )}

        {activeTab === 'allocation' && (
          <SimplexCharts solution={solution} model={model} mode="allocation" />
        )}

        {activeTab === 'utilization' && (
          <SimplexCharts solution={solution} model={model} mode="utilization" />
        )}
      </div>
    </div>
  );
}
