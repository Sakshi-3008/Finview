import React, { useState, useRef, useEffect } from 'react';
import { RotateCw, ZoomIn, ZoomOut, Compass, Info } from 'lucide-react';

export default function SimplexGraph3D({ graphData3D, solution }) {
  const [yaw, setYaw] = useState(45); // degrees
  const [pitch, setPitch] = useState(30); // degrees
  const [zoom, setZoom] = useState(1);
  const [isDragging, setIsDragging] = useState(false);
  const [lastMousePos, setLastMousePos] = useState({ x: 0, y: 0 });

  const canvasRef = useRef(null);

  if (!graphData3D) {
    return (
      <div className="panel" style={{ background: '#f8fafc', padding: '24px', textAlign: 'center' }}>
        <p className="muted">3D Visualization is available when using exactly 3 decision variables.</p>
      </div>
    );
  }

  const xLabel = graphData3D.xAxisLabel || 'Var X';
  const yLabel = graphData3D.yAxisLabel || 'Var Y';
  const zLabel = graphData3D.zAxisLabel || 'Var Z';

  const vertices = graphData3D.feasibleVertices || [];
  const optimal = graphData3D.optimalPoint;

  // Handle Mouse Drag for Rotation
  const handleMouseDown = (e) => {
    setIsDragging(true);
    setLastMousePos({ x: e.clientX, y: e.clientY });
  };

  const handleMouseMove = (e) => {
    if (!isDragging) return;
    const dx = e.clientX - lastMousePos.x;
    const dy = e.clientY - lastMousePos.y;

    setYaw((prev) => (prev + dx * 0.5) % 360);
    setPitch((prev) => Math.max(-85, Math.min(85, prev - dy * 0.5)));

    setLastMousePos({ x: e.clientX, y: e.clientY });
  };

  const handleMouseUp = () => {
    setIsDragging(false);
  };

  // Find max range across vertices & optimal point for auto-scaling
  let maxX = 100, maxY = 100, maxZ = 100;
  vertices.forEach((v) => {
    if (v.x > maxX) maxX = v.x;
    if (v.y > maxY) maxY = v.y;
    if (v.z > maxZ) maxZ = v.z;
  });
  if (optimal) {
    if (optimal.x > maxX) maxX = optimal.x;
    if (optimal.y > maxY) maxY = optimal.y;
    if (optimal.z > maxZ) maxZ = optimal.z;
  }
  const maxDim = Math.max(maxX, maxY, maxZ, 10) * 1.2;

  // Render 3D scene on Canvas
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width;
    const height = canvas.height;

    ctx.clearRect(0, 0, width, height);

    // Center of canvas
    const cx = width / 2;
    const cy = height / 2 + 20;

    // Angles to radians
    const radYaw = (yaw * Math.PI) / 180;
    const radPitch = (pitch * Math.PI) / 180;

    // 3D Matrix Projection
    const project = (x, y, z) => {
      // Normalize to [-1, 1]
      const nx = (x / maxDim) * 2 - 1;
      const ny = (y / maxDim) * 2 - 1;
      const nz = (z / maxDim) * 2 - 1;

      // Rotate around Y axis (Yaw)
      const x1 = nx * Math.cos(radYaw) - nz * Math.sin(radYaw);
      const z1 = nx * Math.sin(radYaw) + nz * Math.cos(radYaw);

      // Rotate around X axis (Pitch)
      const y2 = ny * Math.cos(radPitch) - z1 * Math.sin(radPitch);
      const z2 = ny * Math.sin(radPitch) + z1 * Math.cos(radPitch);

      // Perspective scale factor
      const scale = (250 * zoom) / (z2 + 4);

      const px = cx + x1 * scale;
      const py = cy - y2 * scale; // Invert Y for screen coords

      return { x: px, y: py, depth: z2 };
    };

    // Draw 3D Axes
    const drawAxis = (xEnd, yEnd, zEnd, color, label) => {
      const originP = project(0, 0, 0);
      const endP = project(xEnd, yEnd, zEnd);

      ctx.beginPath();
      ctx.moveTo(originP.x, originP.y);
      ctx.lineTo(endP.x, endP.y);
      ctx.strokeStyle = color;
      ctx.lineWidth = 2;
      ctx.setLineDash([2, 2]);
      ctx.stroke();
      ctx.setLineDash([]);

      // Axis Label
      ctx.fillStyle = color;
      ctx.font = 'bold 12px sans-serif';
      ctx.fillText(label, endP.x + 6, endP.y - 6);
    };

    drawAxis(maxDim * 0.9, 0, 0, '#e74c3c', `X: ${xLabel}`);
    drawAxis(0, maxDim * 0.9, 0, '#2ecc71', `Y: ${yLabel}`);
    drawAxis(0, 0, maxDim * 0.9, '#3498db', `Z: ${zLabel}`);

    // Project Feasible Vertices
    const projectedVertices = vertices.map((v) => ({
      ...v,
      proj: project(v.x, v.y, v.z),
    }));

    // Draw 3D Feasible Polyhedron Edges
    ctx.lineWidth = 1.5;
    ctx.strokeStyle = '#34495e';

    for (let i = 0; i < projectedVertices.length; i++) {
      for (let j = i + 1; j < projectedVertices.length; j++) {
        const v1 = projectedVertices[i];
        const v2 = projectedVertices[j];
        // Connect if points differ by only 1 axis constraint boundary approx
        const dist = Math.hypot(v1.x - v2.x, v1.y - v2.y, v1.z - v2.z);
        if (dist < maxDim * 0.75) {
          ctx.beginPath();
          ctx.moveTo(v1.proj.x, v1.proj.y);
          ctx.lineTo(v2.proj.x, v2.proj.y);
          ctx.strokeStyle = 'rgba(52, 73, 94, 0.4)';
          ctx.stroke();
        }
      }
    }

    // Draw Feasible Corner Nodes
    projectedVertices.forEach((v, idx) => {
      ctx.beginPath();
      ctx.arc(v.proj.x, v.proj.y, 5, 0, Math.PI * 2);
      ctx.fillStyle = '#2980b9';
      ctx.fill();
      ctx.strokeStyle = '#ffffff';
      ctx.lineWidth = 1.5;
      ctx.stroke();

      ctx.fillStyle = '#2c3e50';
      ctx.font = '10px sans-serif';
      ctx.fillText(`(${v.x}, ${v.y}, ${v.z})`, v.proj.x + 8, v.proj.y + 4);
    });

    // Draw Optimal Point in 3D
    if (optimal) {
      const optProj = project(optimal.x, optimal.y, optimal.z);

      // Outer glowing aura
      ctx.beginPath();
      ctx.arc(optProj.x, optProj.y, 14, 0, Math.PI * 2);
      ctx.fillStyle = 'rgba(46, 204, 113, 0.25)';
      ctx.fill();

      // Node
      ctx.beginPath();
      ctx.arc(optProj.x, optProj.y, 8, 0, Math.PI * 2);
      ctx.fillStyle = '#27ae60';
      ctx.fill();
      ctx.strokeStyle = '#ffffff';
      ctx.lineWidth = 2;
      ctx.stroke();

      // Label callout
      ctx.fillStyle = '#1e8449';
      ctx.font = 'bold 12px sans-serif';
      const labelText = `★ OPTIMAL: (${optimal.x}, ${optimal.y}, ${optimal.z})`;
      ctx.fillText(labelText, optProj.x + 12, optProj.y - 12);
    }
  }, [yaw, pitch, zoom, graphData3D, maxDim, xLabel, yLabel, zLabel]);

  return (
    <div className="panel" style={{ background: '#ffffff', border: '1px solid #d8e0ea', position: 'relative' }}>
      <div className="panel-head">
        <div>
          <h2>3D Feasible Region Polyhedron</h2>
          <span className="muted">Interactive 3-Variable LP Solution Space ($X$: {xLabel}, $Y$: {yLabel}, $Z$: {zLabel})</span>
        </div>
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          <button className="secondary" onClick={() => setZoom((z) => Math.min(2.0, z + 0.2))} title="Zoom In">
            <ZoomIn size={14} />
          </button>
          <button className="secondary" onClick={() => setZoom((z) => Math.max(0.5, z - 0.2))} title="Zoom Out">
            <ZoomOut size={14} />
          </button>
          <button className="secondary" onClick={() => { setYaw(45); setPitch(30); setZoom(1); }} title="Reset Camera View">
            <RotateCw size={14} />
            <span>Reset View</span>
          </button>
        </div>
      </div>

      <div
        style={{
          width: '100%',
          height: '420px',
          background: 'linear-gradient(135deg, #0f172a 0%, #1e293b 100%)',
          borderRadius: '8px',
          position: 'relative',
          cursor: isDragging ? 'grabbing' : 'grab',
          overflow: 'hidden',
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center'
        }}
        onMouseDown={handleMouseDown}
        onMouseMove={handleMouseMove}
        onMouseUp={handleMouseUp}
        onMouseLeave={handleMouseUp}
      >
        <canvas ref={canvasRef} width={750} height={400} style={{ display: 'block' }} />

        {/* Floating Instruction overlay */}
        <div style={{ position: 'absolute', bottom: '12px', left: '16px', color: '#94a3b8', fontSize: '11px', display: 'flex', alignItems: 'center', gap: '6px' }}>
          <Compass size={14} color="#38bdf8" />
          <span>Click & Drag mouse to rotate 3D camera | Yaw: {Math.round(yaw)}° Pitch: {Math.round(pitch)}°</span>
        </div>
      </div>

      {/* 3D Solution Coordinates Card */}
      {optimal && (
        <div style={{ marginTop: '16px', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '12px' }}>
          <div style={{ padding: '12px', background: '#ecfdf5', borderRadius: '6px', border: '1px solid #a7f3d0' }}>
            <span style={{ fontSize: '11px', color: '#047857', textTransform: 'uppercase', fontWeight: 600 }}>{xLabel} Optimal Value</span>
            <div style={{ fontSize: '18px', fontWeight: 'bold', color: '#065f46' }}>₹{optimal.x} Cr</div>
          </div>
          <div style={{ padding: '12px', background: '#ecfdf5', borderRadius: '6px', border: '1px solid #a7f3d0' }}>
            <span style={{ fontSize: '11px', color: '#047857', textTransform: 'uppercase', fontWeight: 600 }}>{yLabel} Optimal Value</span>
            <div style={{ fontSize: '18px', fontWeight: 'bold', color: '#065f46' }}>₹{optimal.y} Cr</div>
          </div>
          <div style={{ padding: '12px', background: '#ecfdf5', borderRadius: '6px', border: '1px solid #a7f3d0' }}>
            <span style={{ fontSize: '11px', color: '#047857', textTransform: 'uppercase', fontWeight: 600 }}>{zLabel} Optimal Value</span>
            <div style={{ fontSize: '18px', fontWeight: 'bold', color: '#065f46' }}>₹{optimal.z} Cr</div>
          </div>
          <div style={{ padding: '12px', background: '#eff6ff', borderRadius: '6px', border: '1px solid #bfdbfe' }}>
            <span style={{ fontSize: '11px', color: '#1d4ed8', textTransform: 'uppercase', fontWeight: 600 }}>Optimal Objective (Z)</span>
            <div style={{ fontSize: '18px', fontWeight: 'bold', color: '#1e40af' }}>₹{solution?.objectiveValue?.toLocaleString()} Cr</div>
          </div>
        </div>
      )}
    </div>
  );
}
