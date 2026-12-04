import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { FlaskConical, Play } from 'lucide-react';
import { apiRequest } from '@/services/finviewApi';

export default function WhatIfPage() {
  const [stressFactor, setStressFactor] = useState(1.15);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<any>(null);
  const [error, setError] = useState<string | null>(null);

  const runLiquidityStress = async () => {
    setLoading(true);
    setError(null);
    try {
      const branches = await apiRequest<any[]>('/api/branches');
      const stressed = (branches || []).map((b) => ({
        ...b,
        minimum: Math.round((b.minimum || 0) * stressFactor),
      }));
      const opt = await apiRequest('/api/optimize', {
        method: 'POST',
        body: JSON.stringify({ branches: stressed }),
      });
      setResult(opt);
    } catch (err: any) {
      setError(err?.message || 'Liquidity stress run requires Treasury or Manager role');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6">
        <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
          <FlaskConical className="w-4 h-4" />
          Unified Stress & Simulation Sandbox
        </div>
        <h1 className="text-xl font-bold text-[#0F172A] mt-1">What-If Scenario Sandbox</h1>
        <p className="text-sm text-slate-600 mt-1">
          Invoke the preserved HiGHS LP liquidity solver under reserve buffer stress or launch
          module-specific simulators directly.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
          <h2 className="text-base font-bold text-[#0F172A]">
            Liquidity Minimum Reserve Stress Test (HiGHS Solver)
          </h2>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">
              Reserve Requirement Multiplier: {stressFactor.toFixed(2)}x
            </label>
            <input
              type="range"
              min="1.0"
              max="1.5"
              step="0.05"
              value={stressFactor}
              onChange={(e) => setStressFactor(parseFloat(e.target.value))}
              className="w-full"
            />
          </div>
          <button
            type="button"
            disabled={loading}
            onClick={runLiquidityStress}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-lg bg-[#16325C] hover:bg-[#0F2444] text-white text-xs font-semibold transition"
          >
            <Play className="w-4 h-4" />
            {loading ? 'Solving via HiGHS...' : 'Run Stressed HiGHS Optimization'}
          </button>

          {error && (
            <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700">
              {error}
            </div>
          )}

          {result && (
            <pre className="rounded-lg bg-slate-50 border border-slate-200 p-4 text-xs font-mono overflow-auto max-h-72 text-slate-800">
              {JSON.stringify(result, null, 2)}
            </pre>
          )}
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-6 space-y-3">
          <h2 className="text-base font-bold text-[#0F172A]">Deep Module Simulators</h2>
          <p className="text-xs text-slate-600">
            For full interactive charts and step-by-step models, open the dedicated intelligence labs:
          </p>
          <div className="space-y-2.5 pt-2">
            <Link
              to="/intelligence/liquidity/scenario"
              className="block p-3.5 rounded-lg border border-slate-200 hover:border-blue-300 hover:bg-blue-50/40 transition"
            >
              <div className="text-sm font-semibold text-[#16325C]">
                Liquidity Scenario Lab & Simplex Visualizer →
              </div>
              <div className="text-xs text-slate-500 mt-0.5">
                Interactive HiGHS LP modeling, branch shock testing, and constraint analysis.
              </div>
            </Link>
            <Link
              to="/intelligence/digital-twin"
              className="block p-3.5 rounded-lg border border-slate-200 hover:border-blue-300 hover:bg-blue-50/40 transition"
            >
              <div className="text-sm font-semibold text-[#16325C]">
                Financial Digital Twin Repayment Simulator →
              </div>
              <div className="text-xs text-slate-500 mt-0.5">
                Simulate salary disruptions, EMI grace periods, and amortization projections.
              </div>
            </Link>
            <Link
              to="/intelligence/cross-border"
              className="block p-3.5 rounded-lg border border-slate-200 hover:border-blue-300 hover:bg-blue-50/40 transition"
            >
              <div className="text-sm font-semibold text-[#16325C]">
                Cross-Border FX Route Optimizer →
              </div>
              <div className="text-xs text-slate-500 mt-0.5">
                Evaluate greedy correspondent FX corridors with real-time Wise & fee spreads.
              </div>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}

