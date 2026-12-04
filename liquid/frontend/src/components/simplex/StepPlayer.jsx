import React, { useState, useEffect } from 'react';
import DataPanel from '../DataPanel';
import { Play, Pause, SkipBack, SkipForward, RotateCcw } from 'lucide-react';

export default function StepPlayer({ iterations, currentStep, onStepChange }) {
  const [isPlaying, setIsPlaying] = useState(false);
  const totalSteps = (iterations || []).length;

  useEffect(() => {
    let timer;
    if (isPlaying) {
      timer = setInterval(() => {
        onStepChange((prev) => {
          if (prev >= totalSteps - 1) {
            setIsPlaying(false);
            return prev;
          }
          return prev + 1;
        });
      }, 2000);
    }
    return () => clearInterval(timer);
  }, [isPlaying, totalSteps, onStepChange]);

  if (!iterations || totalSteps === 0) return null;

  return (
    <DataPanel
      title="Interactive Simplex Step-by-Step Player"
      subtitle={`Educational Step ${currentStep + 1} of ${totalSteps}`}
    >
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '16px' }}>
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          <button className="secondary" onClick={() => { setIsPlaying(false); onStepChange(0); }} title="Reset to start">
            <RotateCcw size={14} />
            <span>Reset</span>
          </button>
          <button
            className="secondary"
            onClick={() => { setIsPlaying(false); onStepChange(Math.max(0, currentStep - 1)); }}
            disabled={currentStep === 0}
          >
            <SkipBack size={14} />
            <span>Previous</span>
          </button>
          <button onClick={() => setIsPlaying(!isPlaying)}>
            {isPlaying ? <Pause size={14} /> : <Play size={14} />}
            <span>{isPlaying ? 'Pause' : 'Auto Play'}</span>
          </button>
          <button
            className="secondary"
            onClick={() => { setIsPlaying(false); onStepChange(Math.min(totalSteps - 1, currentStep + 1)); }}
            disabled={currentStep === totalSteps - 1}
          >
            <SkipForward size={14} />
            <span>Next Step</span>
          </button>
        </div>

        {/* Step Progress Bar */}
        <div style={{ flex: 1, minWidth: '200px', display: 'flex', alignItems: 'center', gap: '10px' }}>
          <input
            type="range"
            min="0"
            max={totalSteps - 1}
            value={currentStep}
            onChange={(e) => { setIsPlaying(false); onStepChange(Number(e.target.value)); }}
            style={{ flex: 1, cursor: 'pointer' }}
          />
          <span style={{ fontSize: '12px', fontWeight: 'bold', minWidth: '60px' }}>
            {currentStep + 1} / {totalSteps}
          </span>
        </div>
      </div>
    </DataPanel>
  );
}
