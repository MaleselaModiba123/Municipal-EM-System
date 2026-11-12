import { useEffect, useId, useRef, useState } from 'react'
import { formatKwh } from '../../lib/format.js'
import Icon from './Icon.jsx'

export function Brand({ municipal = false }) {
  return (
    <div className="energy-brand">
      <span className="brand-mark">
        <Icon name="bolt" size={24} />
      </span>
      <span>
        <strong>Cape Town</strong>
        <small>{municipal ? 'Municipal workspace' : 'Smart Electricity System'}</small>
      </span>
    </div>
  )
}
export function AnimatedValue({ value, decimals = 2 }) {
  const target = Number(value) || 0
  const [displayed, setDisplayed] = useState(target)
  const previous = useRef(target)
  useEffect(() => {
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      setDisplayed(target)
      previous.current = target
      return
    }
    const from = previous.current
    const started = performance.now()
    let frame
    const tick = (time) => {
      const progress = Math.min(1, (time - started) / 650)
      const value = from + (target - from) * (1 - (1 - progress) ** 3)
      previous.current = value
      setDisplayed(value)
      if (progress < 1) frame = requestAnimationFrame(tick)
      else previous.current = target
    }
    frame = requestAnimationFrame(tick)
    return () => cancelAnimationFrame(frame)
  }, [target])
  const format = (number) => number.toLocaleString('en-ZA', { maximumFractionDigits: decimals })
  return (
    <span aria-label={format(target)}>
      <span aria-hidden="true">{format(displayed)}</span>
    </span>
  )
}
export function MetricCard({ title, value, unit, icon = 'bolt', tone = 'blue', note, onClick }) {
  const content = (
    <>
      <div className="metric-top">
        <span>{title}</span>
        <span className="metric-icon">
          <Icon name={icon} size={19} />
        </span>
      </div>
      <div className="metric-number">
        {typeof value === 'number' ? <AnimatedValue value={value} /> : value}
        <small>{unit}</small>
      </div>
      {note && <span className="metric-note">{note}</span>}
    </>
  )
  return onClick ? (
    <button className={`energy-metric tone-${tone}`} onClick={onClick}>
      {content}
    </button>
  ) : (
    <div className={`energy-metric tone-${tone}`}>{content}</div>
  )
}
export function SectionHeading({ eyebrow, title, children }) {
  return (
    <div className="energy-section-heading">
      <div>
        {eyebrow && <p className="eyebrow">{eyebrow}</p>}
        <h2>{title}</h2>
      </div>
      {children}
    </div>
  )
}
export function SegmentedControl({ label, value, onChange, options }) {
  return (
    <div className="segmented-control" role="group" aria-label={label}>
      {options.map((option) => (
        <button
          key={option.value}
          type="button"
          aria-pressed={value === option.value}
          className={value === option.value ? 'selected' : ''}
          onClick={() => onChange(option.value)}
        >
          {option.label}
        </button>
      ))}
    </div>
  )
}
export function RefreshButton({ onClick, busy, label = 'Refresh data' }) {
  return (
    <button className="refresh-button" onClick={onClick} disabled={busy} aria-label={label}>
      <Icon name="refresh" className={busy ? 'is-spinning' : ''} />
      <span>{busy ? 'Refreshing' : 'Refresh'}</span>
    </button>
  )
}
export function EnergyGauge({ value, maximum, label, unit = 'kWh', note }) {
  const id = useId().replace(/:/g, '')
  const ratio = maximum > 0 ? Math.min(1, Math.max(0, value / maximum)) : 0
  return (
    <div className="energy-gauge">
      <div className="gauge-face">
        <svg viewBox="0 0 220 205" aria-hidden="true">
          <defs>
            <linearGradient id={`${id}-ring`} x1="0" x2="1">
              <stop stopColor="#4299dc" />
              <stop offset="1" stopColor="#9ed8fb" />
            </linearGradient>
          </defs>
          <circle
            className="gauge-track"
            cx="110"
            cy="100"
            r="81"
            pathLength="100"
            strokeDasharray="75 100"
            transform="rotate(135 110 100)"
          />
          <circle
            className="gauge-progress"
            cx="110"
            cy="100"
            r="81"
            pathLength="100"
            strokeDasharray={`${75 * ratio} 100`}
            stroke={`url(#${id}-ring)`}
            transform="rotate(135 110 100)"
          />
        </svg>
        <div className="gauge-value">
          <strong>
            <AnimatedValue value={value} />
          </strong>
          <span>{unit}</span>
          <small>{label}</small>
        </div>
      </div>
      {note && <p className="gauge-note">{note}</p>}
    </div>
  )
}
export function DistributionRing({ items, title = 'Total', unit = 'kWh' }) {
  const [selected, setSelected] = useState(null)
  const total = items.reduce((sum, item) => sum + Math.max(0, Number(item.value) || 0), 0)
  const active = items.find((item) => item.id === selected)
  const colors = ['#4599df', '#72c8ef', '#7d8ee3', '#e4b568', '#a1c5e8', '#96a9bc']
  let offset = 0
  return (
    <div className="distribution-content">
      <div className="distribution-visual">
        <svg viewBox="0 0 220 220" role="group" aria-label="Interactive distribution chart">
          <circle cx="110" cy="110" r="82" fill="none" stroke="#e8f0f8" strokeWidth="19" />
          {items.map((item, index) => {
            const length = total ? (Math.max(0, item.value) / total) * 100 : 0
            const start = offset
            offset += length
            return (
              length > 0 && (
                <circle
                  key={item.id}
                  cx="110"
                  cy="110"
                  r="82"
                  pathLength="100"
                  fill="none"
                  stroke={colors[index % colors.length]}
                  strokeWidth={selected === item.id ? 24 : 18}
                  strokeDasharray={`${Math.max(0, length - 0.9)} ${100 - Math.max(0, length - 0.9)}`}
                  strokeDashoffset={-start}
                  transform="rotate(-90 110 110)"
                  tabIndex="0"
                  role="button"
                  aria-label={`${item.label}: ${formatKwh(item.value)} ${unit}`}
                  aria-pressed={selected === item.id}
                  onMouseEnter={() => setSelected(item.id)}
                  onFocus={() => setSelected(item.id)}
                  onClick={() => setSelected(item.id)}
                  onKeyDown={(event) => {
                    if (event.key === 'Enter' || event.key === ' ') {
                      event.preventDefault()
                      setSelected(item.id)
                    }
                  }}
                />
              )
            )
          })}
        </svg>
        <div className="distribution-center">
          <span>{active?.label || title}</span>
          <strong>{formatKwh(active ? active.value : total)}</strong>
          <small>{unit}</small>
        </div>
      </div>
      <div className="distribution-legend">
        {items.map((item, index) => (
          <button
            key={item.id}
            type="button"
            aria-pressed={selected === item.id}
            className={selected === item.id ? 'selected' : ''}
            onClick={() => setSelected(selected === item.id ? null : item.id)}
          >
            <span className="legend-swatch" style={{ background: colors[index % colors.length] }} />
            <span>{item.label}</span>
            <strong>{formatKwh(item.value)}</strong>
            <small>{total ? Math.round((item.value / total) * 100) : 0}%</small>
          </button>
        ))}
        {!items.length && <p className="muted">No measured consumption yet.</p>}
      </div>
    </div>
  )
}
