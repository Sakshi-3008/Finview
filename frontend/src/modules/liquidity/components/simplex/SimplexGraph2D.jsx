import React from 'react';
import DataPanel from '../DataPanel';
import MathTooltip from './MathTooltip';
import { formatMoney } from '../../utils/formatters';

export default function SimplexGraph2D({ graphData }) {
  if (!graphData || !graphData.vertices) return null;

  const width = 560;
  const height = 360;
  const padding = 50;

  // Find max bounds for scaling SVG axes
  let maxX = 100;
  let maxY = 100;

  (graphData.vertices || []).forEach((p) => {
    if (p.x > maxX) maxX = p.x;
    if (p.y > maxY) maxY = p.y;
  });

  (graphData.feasiblePolygon || []).forEach((p) => {
    if (p.x > maxX) maxX = p.x;
    if (p.y > maxY) maxY = p.y;
  });

  if (graphData.optimalPoint) {
    if (graphData.optimalPoint.x > maxX) maxX = graphData.optimalPoint.x;
    if (graphData.optimalPoint.y > maxY) maxY = graphData.optimalPoint.y;
  }

  maxX = Math.ceil((maxX * 1.15) / 100) * 100 || 1000;
  maxY = Math.ceil((maxY * 1.15) / 100) * 100 || 1000;

  const mapX = (val) => padding + (val / maxX) * (width - 2 * padding);
  const mapY = (val) => height - padding - (val / maxY) * (height - 2 * padding);

  // Build SVG polygon points string
  const polygonPoints = (graphData.feasiblePolygon || [])
    .map((p) => `${mapX(p.x)},${mapY(p.y)}`)
    .join(' ');

  const COLORS = ['#1e5aa8', '#b7791f', '#8e44ad', '#16a085', '#d35400'];

  // Calculate objective contour line end points
  let objLineX1 = 0, objLineY1 = 0, objLineX2 = 0, objLineY2 = 0;
  if (graphData.objectiveLine && graphData.optimalPoint) {
    const { coefX, coefY, optimalZ } = graphData.objectiveLine;
    if (Math.abs(coefY) > 0.001) {
      objLineX1 = 0;
      objLineY1 = optimalZ / coefY;
      objLineX2 = maxX;
      objLineY2 = (optimalZ - coefX * maxX) / coefY;
    }
  }

  return (
    <DataPanel
      title="2D Feasible Region & Objective Function Line Graph"
      subtitle={`X Axis: ${graphData.xAxisLabel || 'Var 1'} | Y Axis: ${graphData.yAxisLabel || 'Var 2'}`}
    >
      <div style={{ display: 'flex', gap: '20px', flexWrap: 'wrap', marginBottom: '16px' }}>
        <div style={{ flex: 1, minWidth: '320px', overflowX: 'auto' }}>
          <svg viewBox={`0 0 ${width} ${height}`} style={{ width: '100%', height: 'auto', background: '#ffffff', borderRadius: '8px', border: '1px solid #d8e0ea' }}>
            {/* Grid Lines */}
            {[0, 0.25, 0.5, 0.75, 1].map((ratio, idx) => {
              const xVal = maxX * ratio;
              const yVal = maxY * ratio;
              const xSvg = mapX(xVal);
              const ySvg = mapY(yVal);
              return (
                <g key={idx}>
                  <line x1={xSvg} y1={padding} x2={xSvg} y2={height - padding} stroke="#f0f4f8" strokeDasharray="4 4" />
                  <line x1={padding} y1={ySvg} x2={width - padding} y2={ySvg} stroke="#f0f4f8" strokeDasharray="4 4" />
                  <text x={xSvg} y={height - padding + 16} fontSize="10" fill="#6b7c93" textAnchor="middle">{Math.round(xVal)}</text>
                  <text x={padding - 8} y={ySvg + 4} fontSize="10" fill="#6b7c93" textAnchor="end">{Math.round(yVal)}</text>
                </g>
              );
            })}

            {/* Feasible Region Polygon */}
            {polygonPoints && (
              <polygon
                points={polygonPoints}
                fill="rgba(22, 132, 91, 0.25)"
                stroke="#16845b"
                strokeWidth="2"
                strokeDasharray="4 2"
              />
            )}

            {/* Constraint Boundary Lines */}
            {(graphData.constraintLines || []).map((line, idx) => {
              const color = COLORS[idx % COLORS.length];
              let x1 = 0, y1 = 0, x2 = 0, y2 = 0;
              if (Math.abs(line.b) > 0.001) {
                x1 = 0;
                y1 = line.c / line.b;
                x2 = maxX;
                y2 = (line.c - line.a * maxX) / line.b;
              } else if (Math.abs(line.a) > 0.001) {
                x1 = line.c / line.a;
                y1 = 0;
                x2 = line.c / line.a;
                y2 = maxY;
              }

              return (
                <line
                  key={idx}
                  x1={mapX(x1)}
                  y1={mapY(y1)}
                  x2={mapX(x2)}
                  y2={mapY(y2)}
                  stroke={color}
                  strokeWidth="2"
                />
              );
            })}

            {/* Objective Contour Line */}
            {graphData.objectiveLine && (
              <line
                x1={mapX(objLineX1)}
                y1={mapY(objLineY1)}
                x2={mapX(objLineX2)}
                y2={mapY(objLineY2)}
                stroke="#c0392b"
                strokeWidth="2"
                strokeDasharray="6 4"
              />
            )}

            {/* Corner Vertices */}
            {(graphData.vertices || []).map((p, idx) => (
              <g key={idx}>
                <circle
                  cx={mapX(p.x)}
                  cy={mapY(p.y)}
                  r="5"
                  fill={p.isFeasible ? '#16845b' : '#95a5a6'}
                />
                <text
                  x={mapX(p.x) + 8}
                  y={mapY(p.y) - 6}
                  fontSize="10"
                  fontWeight="600"
                  fill={p.isFeasible ? '#16845b' : '#7f8c8d'}
                >
                  ({p.x}, {p.y})
                </text>
              </g>
            ))}

            {/* Optimal Corner Point Marker */}
            {graphData.optimalPoint && (
              <g>
                <circle
                  cx={mapX(graphData.optimalPoint.x)}
                  cy={mapY(graphData.optimalPoint.y)}
                  r="9"
                  fill="rgba(192, 57, 43, 0.3)"
                />
                <circle
                  cx={mapX(graphData.optimalPoint.x)}
                  cy={mapY(graphData.optimalPoint.y)}
                  r="6"
                  fill="#c0392b"
                />
                <text
                  x={mapX(graphData.optimalPoint.x) + 12}
                  y={mapY(graphData.optimalPoint.y) - 8}
                  fontSize="11"
                  fontWeight="bold"
                  fill="#c0392b"
                >
                  OPTIMAL ({graphData.optimalPoint.x}, {graphData.optimalPoint.y})
                </text>
              </g>
            )}

            {/* Axes */}
            <line x1={padding} y1={height - padding} x2={width - padding} y2={height - padding} stroke="#172b4d" strokeWidth="2" />
            <line x1={padding} y1={padding} x2={padding} y2={height - padding} stroke="#172b4d" strokeWidth="2" />
          </svg>
        </div>

        {/* Legend */}
        <div style={{ width: '220px', padding: '12px', background: '#f8fafc', borderRadius: '6px', border: '1px solid #e6ebf1', fontSize: '12px' }}>
          <b>Legend & Boundaries</b>
          <div style={{ marginTop: '10px', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span style={{ display: 'inline-block', width: '16px', height: '12px', background: 'rgba(22, 132, 91, 0.3)', border: '1px stroke #16845b' }}></span>
            <span>Feasible Region</span>
          </div>
          <div style={{ marginTop: '6px', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span style={{ display: 'inline-block', width: '16px', height: '2px', background: '#c0392b', borderTop: '2px dashed #c0392b' }}></span>
            <span>Objective Line</span>
          </div>
          <div style={{ marginTop: '6px', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span style={{ display: 'inline-block', width: '10px', height: '10px', borderRadius: '50%', background: '#c0392b' }}></span>
            <b style={{ color: '#c0392b' }}>Optimal Vertex</b>
          </div>
          <hr style={{ margin: '10px 0', border: '0', borderTop: '1px solid #d8e0ea' }} />
          <b>Constraint Lines:</b>
          {(graphData.constraintLines || []).map((line, idx) => (
            <div key={idx} style={{ margin: '4px 0', color: COLORS[idx % COLORS.length] }}>
              • {line.name} (<code>{line.operator} {line.c}</code>)
            </div>
          ))}
        </div>
      </div>

      {/* Corner Point Evaluation Table */}
      {graphData.cornerPointEvaluations && graphData.cornerPointEvaluations.length > 0 && (
        <div style={{ marginTop: '16px' }}>
          <MathTooltip term="Corner Point">
            <h4 style={{ margin: '0 0 8px', fontSize: '13px', color: '#0b1f3a' }}>
              Corner Point Objective Function Evaluations (Z = c₁x₁ + c₂x₂)
            </h4>
          </MathTooltip>
          <table>
            <thead>
              <tr>
                <th>Vertex</th>
                <th>Coordinates (x, y)</th>
                <th>Objective Evaluation Formula</th>
                <th>Return Z (Cr)</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {graphData.cornerPointEvaluations.map((ev, idx) => (
                <tr key={idx} style={{ backgroundColor: ev.optimal ? '#e1f5ec' : 'transparent' }}>
                  <td><b>{ev.label}</b></td>
                  <td>({ev.x}, {ev.y})</td>
                  <td><code>{ev.calculationFormula}</code></td>
                  <td><b>{formatMoney(ev.objectiveValue)}</b></td>
                  <td>
                    <span className={`pill ${ev.optimal ? 'pass' : 'safe'}`}>
                      {ev.optimal ? '★ Maximum Optimal Point' : 'Feasible Vertex'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </DataPanel>
  );
}
