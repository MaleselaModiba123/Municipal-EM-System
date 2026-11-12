import { useState } from 'react'
import { formatKwh } from '../../lib/format.js'
import { shortDate } from '../../lib/energy.js'
import { SegmentedControl } from './EnergyUI.jsx'

export default function ConsumptionChart({ records = [], title = 'Consumption profile' }) {
  const [mode, setMode] = useState('line')
  const [selection, setSelection] = useState(null)
  const visible = records.slice(-14)
  const selected = Math.min(selection ?? visible.length - 1, visible.length - 1)
  const active = visible[selected]
  const max = Math.max(1, ...visible.map((record) => record.usageKwh)) * 1.18
  const left = 46,
    right = 670,
    top = 28,
    bottom = 218
  const step = visible.length > 1 ? (right - left) / (visible.length - 1) : 0
  const points = visible.map((record, index) => ({
    x: visible.length === 1 ? (left + right) / 2 : left + index * step,
    y: bottom - (record.usageKwh / max) * (bottom - top),
    record,
  }))
  const line = points
    .map((point, index) =>
      index === 0
        ? `M${point.x},${point.y}`
        : `C${points[index - 1].x + step / 2},${points[index - 1].y} ${point.x - step / 2},${point.y} ${point.x},${point.y}`,
    )
    .join(' ')
  const area = points.length
    ? `${line} L${points.at(-1).x},${bottom} L${points[0].x},${bottom} Z`
    : ''
  const move = (event) => {
    if (['ArrowLeft', 'ArrowRight', 'Home', 'End'].includes(event.key)) {
      event.preventDefault()
      setSelection(
        event.key === 'Home'
          ? 0
          : event.key === 'End'
            ? visible.length - 1
            : Math.max(
                0,
                Math.min(visible.length - 1, selected + (event.key === 'ArrowRight' ? 1 : -1)),
              ),
      )
    }
  }
  return (
    <section className="panel consumption-panel">
      <div className="energy-section-heading">
        <div>
          <h2>{title}</h2>
        </div>
        <SegmentedControl
          label="Chart display"
          value={mode}
          onChange={setMode}
          options={[
            { value: 'line', label: 'Line' },
            { value: 'bar', label: 'Bars' },
          ]}
        />
      </div>
      {!visible.length ? (
        <div className="chart-empty">
          <h3>No recorded consumption</h3>
          <p>Measured intervals appear here when readings are available.</p>
        </div>
      ) : (
        <>
          <div className="chart-summary" aria-live="polite">
            <div>
              <strong>
                {formatKwh(active.usageKwh)}
                <small> kWh</small>
              </strong>
              <span>
                {shortDate(active.period.startDate)}
                {active.period.startDate !== active.period.endDate
                  ? ` – ${shortDate(active.period.endDate)}`
                  : ''}
              </span>
            </div>
            <span className="chart-instruction">Select a point to inspect</span>
          </div>
          <svg
            className="consumption-svg"
            viewBox="0 0 710 265"
            role="group"
            tabIndex="0"
            aria-label="Interactive interval consumption chart. Use left and right arrow keys to inspect intervals."
            onKeyDown={move}
          >
            {[0, 0.25, 0.5, 0.75, 1].map((fraction) => (
              <g key={fraction}>
                <line
                  x1={left}
                  x2={right}
                  y1={bottom - fraction * (bottom - top)}
                  y2={bottom - fraction * (bottom - top)}
                  className="chart-grid-line"
                />
                <text
                  x="34"
                  y={bottom - fraction * (bottom - top) + 4}
                  textAnchor="end"
                  className="chart-axis"
                >
                  {formatKwh(max * fraction)}
                </text>
              </g>
            ))}
            {mode === 'line' && (
              <>
                <path d={area} fill="#eaf3fb" />
                <path d={line} className="chart-line" />
              </>
            )}
            {points.map((point, index) => (
              <g key={point.record.usageId}>
                {mode === 'bar' && (
                  <rect
                    x={point.x - Math.min(24, step / 3 || 24)}
                    y={point.y}
                    width={Math.min(48, step / 1.5 || 48)}
                    height={bottom - point.y}
                    rx="2"
                    fill="#86b7da"
                    opacity={index === selected ? 1 : 0.6}
                  />
                )}
                {(index === 0 || index === points.length - 1 || points.length <= 5) && (
                  <text x={point.x} y="246" textAnchor="middle" className="chart-axis">
                    {shortDate(point.record.period.endDate)}
                  </text>
                )}
                <circle
                  cx={point.x}
                  cy={point.y}
                  r={index === selected ? 7 : 4}
                  className="chart-dot"
                />
                <rect
                  x={point.x - 16}
                  y={top - 10}
                  width="32"
                  height={bottom - top + 28}
                  fill="transparent"
                  tabIndex="0"
                  role="button"
                  aria-label={`${shortDate(point.record.period.endDate)}: ${formatKwh(point.record.usageKwh)} kWh`}
                  aria-pressed={index === selected}
                  onMouseEnter={() => setSelection(index)}
                  onFocus={() => setSelection(index)}
                  onClick={() => setSelection(index)}
                  onKeyDown={(event) => {
                    if (event.key === 'Enter' || event.key === ' ') {
                      event.preventDefault()
                      setSelection(index)
                    }
                  }}
                />
              </g>
            ))}
            {points[selected] && (
              <line
                x1={points[selected].x}
                x2={points[selected].x}
                y1={top}
                y2={bottom}
                className="chart-selection-line"
              />
            )}
          </svg>
          <p className="chart-footnote">
            {records.length > 14 ? 'Latest 14 intervals shown. ' : ''}Measured kWh per interval.
            View Usage for exact dates and values.
          </p>
        </>
      )}
    </section>
  )
}
