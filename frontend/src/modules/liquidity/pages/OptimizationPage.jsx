import React, { useEffect, useState } from 'react';
import TopHeader from '../components/TopHeader';
import LpModelBuilder from '../components/simplex/LpModelBuilder';
import OptimizationResultHero from '../components/simplex/OptimizationResultHero';
import XaiExplanationPanel from '../components/simplex/XaiExplanationPanel';
import VisualizationSection from '../components/simplex/VisualizationSection';
import HighsOptimizationSection from '../components/HighsOptimizationSection';
import {
  solveSimplex,
  getDemoModels,
  solveDemoModel,
} from '../services/simplexService';
import { fetchOptimizationExplanation } from '../services/xaiService';
import { Play, RotateCw, BarChart2, Cpu } from 'lucide-react';

export default function OptimizationPage() {
  const [activeTab, setActiveTab] = useState('simplex'); // 'simplex' | 'highs'
  const [demoModels, setDemoModels] = useState([]);
  const [lpModel, setLpModel] = useState(null);
  const [simplexSolution, setSimplexSolution] = useState(null);
  const [xaiData, setXaiData] = useState(null);
  const [simplexLoading, setSimplexLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  const loadDemoModelsAndAutoSolve = async () => {
    try {
      setSimplexLoading(true);
      setErrorMessage('');
      const models = await getDemoModels();
      setDemoModels(models);

      if (models && models.length > 0) {
        const defaultDemo = models[0];
        setLpModel(defaultDemo);
        const sol = await solveDemoModel(defaultDemo.id);
        setSimplexSolution(sol);
        const xai = await fetchOptimizationExplanation(sol, defaultDemo);
        setXaiData(xai);
      }
    } catch (err) {
      console.error('Failed to load demo models:', err);
      setErrorMessage('Could not load demo models from backend.');
    } finally {
      setSimplexLoading(false);
    }
  };

  const handleSelectDemoModel = async (selectedModel) => {
    try {
      setSimplexLoading(true);
      setErrorMessage('');
      setLpModel(selectedModel);
      const sol = await solveDemoModel(selectedModel.id);
      setSimplexSolution(sol);
      const xai = await fetchOptimizationExplanation(sol, selectedModel);
      setXaiData(xai);
    } catch (err) {
      console.error('Failed to solve selected demo model:', err);
      setErrorMessage('Failed to solve selected model.');
    } finally {
      setSimplexLoading(false);
    }
  };

  const handleSolveSimplex = async (modelToSolve = lpModel) => {
    if (!modelToSolve) return;
    if (modelToSolve.variables && modelToSolve.variables.length > 3) {
      setErrorMessage('Simplex Visualization supports a maximum of 3 decision variables.');
      return;
    }

    try {
      setSimplexLoading(true);
      setErrorMessage('');
      const sol = await solveSimplex(modelToSolve);
      setSimplexSolution(sol);
      const xai = await fetchOptimizationExplanation(sol, modelToSolve);
      setXaiData(xai);
    } catch (err) {
      console.error('Simplex solve failed:', err);
      setErrorMessage(err.response?.data?.error || 'Simplex solver failed to execute.');
    } finally {
      setSimplexLoading(false);
    }
  };

  useEffect(() => {
    loadDemoModelsAndAutoSolve();
  }, []);

  return (
    <div style={{ display: 'grid', gap: '20px' }}>
      <TopHeader
        title="Optimization Center"
        subtitle="Treasury Portfolio Optimization & Capital Allocation Workstation"
        onRefresh={loadDemoModelsAndAutoSolve}
      />

      {/* Solver Module Selection Bar */}
      <div style={{ display: 'flex', gap: '12px', background: '#ffffff', border: '1px solid #d8e0ea', padding: '6px', borderRadius: '8px' }}>
        <button
          onClick={() => setActiveTab('simplex')}
          style={{
            flex: 1,
            padding: '12px 18px',
            fontSize: '13px',
            fontWeight: 700,
            borderRadius: '6px',
            border: 'none',
            background: activeTab === 'simplex' ? '#1e293b' : 'transparent',
            color: activeTab === 'simplex' ? '#ffffff' : '#64748b',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '8px',
            cursor: 'pointer',
            transition: 'all 0.15s ease-in-out'
          }}
        >
          <BarChart2 size={16} color={activeTab === 'simplex' ? '#38bdf8' : '#64748b'} />
          <span>SIMPLEX MODEL</span>
          <span style={{ fontSize: '11px', fontWeight: 600, opacity: 0.8 }}>(Visual 2D/3D — Max 3 Vars)</span>
        </button>

        <button
          onClick={() => setActiveTab('highs')}
          style={{
            flex: 1,
            padding: '12px 18px',
            fontSize: '13px',
            fontWeight: 700,
            borderRadius: '6px',
            border: 'none',
            background: activeTab === 'highs' ? '#0284c7' : 'transparent',
            color: activeTab === 'highs' ? '#ffffff' : '#64748b',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '8px',
            cursor: 'pointer',
            transition: 'all 0.15s ease-in-out'
          }}
        >
          <Cpu size={16} color={activeTab === 'highs' ? '#ffffff' : '#64748b'} />
          <span>HiGHS OPTIMIZATION</span>
          <span style={{ fontSize: '11px', fontWeight: 600, opacity: 0.8 }}>(More Dimensions)</span>
        </button>
      </div>

      {activeTab === 'simplex' ? (
        <>
          {/* 1. INPUT SECTION (Decision Variables & Constraints CRUD) */}
          <LpModelBuilder
            model={lpModel}
            setModel={setLpModel}
            onSolve={() => handleSolveSimplex(lpModel)}
            demoModels={demoModels}
            onSelectDemoModel={handleSelectDemoModel}
            loading={simplexLoading}
          />

          {/* 2. SOLVER ACTION & LOADING STATE */}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', background: '#0f172a', padding: '14px 20px', borderRadius: '8px', color: '#ffffff' }}>
            <div>
              <b style={{ fontSize: '14px', display: 'block', color: '#ffffff' }}>
                {simplexLoading ? 'Solving Linear Programming Model...' : 'Ready to Optimize'}
              </b>
              <span style={{ fontSize: '12px', color: '#94a3b8' }}>
                {simplexLoading
                  ? 'Formulating matrix constraints → Executing Simplex algorithm → Computing optimal vertex'
                  : 'Modify decision variables and constraints above, then run optimization solver.'}
              </span>
            </div>

            <button
              onClick={() => handleSolveSimplex(lpModel)}
              disabled={simplexLoading}
              style={{
                padding: '10px 20px',
                fontSize: '13px',
                fontWeight: 700,
                background: '#2563eb',
                borderColor: '#1d4ed8',
                color: '#ffffff',
              }}
            >
              {simplexLoading ? (
                <>
                  <RotateCw size={14} className="animate-spin" />
                  <span>SOLVING...</span>
                </>
              ) : (
                <>
                  <Play size={14} />
                  <span>RUN OPTIMIZATION</span>
                </>
              )}
            </button>
          </div>

          {errorMessage && (
            <div style={{ padding: '12px', background: '#fef2f2', border: '1px solid #fca5a5', color: '#991b1b', borderRadius: '6px', fontSize: '13px' }}>
              ⚠️ {errorMessage}
            </div>
          )}

          {/* 3. OPTIMIZATION RESULT HERO */}
          {simplexSolution ? (
            <OptimizationResultHero solution={simplexSolution} />
          ) : (
            <div style={{ padding: '24px', background: '#ffffff', border: '1px dashed #cbd5e1', borderRadius: '8px', textAlign: 'center', color: '#64748b', fontSize: '13px' }}>
              No optimization result yet. Click <b>RUN OPTIMIZATION</b> above to compute solution.
            </div>
          )}

          {/* 4. WHY THIS RESULT? (XAI EXPLANATION) */}
          <XaiExplanationPanel solution={simplexSolution} model={lpModel} xaiData={xaiData} />

          {/* 5. VISUALIZATION (Single focused graph at a time) */}
          <VisualizationSection solution={simplexSolution} model={lpModel} />
        </>
      ) : (
        /* HiGHS OPTIMIZATION SECTION — MORE DIMENSIONS */
        <HighsOptimizationSection />
      )}
    </div>
  );
}

