import { useState } from 'react'
import useDashboard from '../hooks/useDashboard.js'
import DataState from '../components/DataState.jsx'
import ResidentSummary from '../components/ResidentSummary.jsx'
import { formatKwh } from '../lib/format.js'
import { monthlyIntervals, shortDate } from '../lib/energy.js'
import { RefreshButton, SectionHeading } from '../components/energy/EnergyUI.jsx'
import ConsumptionChart from '../components/energy/ConsumptionChart.jsx'
import Icon from '../components/energy/Icon.jsx'

export default function Usage({ onBack }) {
  const [dates, setDates] = useState({ start: '', end: '' })
  const [period, setPeriod] = useState({})
  const [editingDates, setEditingDates] = useState(false)
  const [filterError, setFilterError] = useState('')
  const [expanded, setExpanded] = useState(null)
  const { data, error, loading, refresh } = useDashboard(period.start, period.end)
  const filter = (event) => {
    event.preventDefault()
    const values = Object.fromEntries(new FormData(event.currentTarget))
    setDates(values)
    if (!!values.start !== !!values.end || (values.start && values.end < values.start)) {
      setFilterError('Select both dates in chronological order.')
      return
    }
    setFilterError('')
    setPeriod(values)
    setEditingDates(false)
  }
  const resetPeriod = () => {
    setDates({ start: '', end: '' })
    setPeriod({})
    setFilterError('')
    setEditingDates(false)
  }
  const records = data?.records || []
  const latest = records.at(-1)
  const months = monthlyIntervals(records)
  return (
    <div className="dashboard usage-page">
      <div className="page-heading">
        <div>
          <button className="text-button back-link" onClick={onBack}>
            <Icon name="back" size={15} /> Overview
          </button>
          <h1>Usage</h1>
          <p>Consumption history and recorded meter readings.</p>
        </div>
        <RefreshButton onClick={refresh} busy={loading} />
      </div>
      <DataState loading={loading && !data} error={error} onRetry={refresh} />
      <div className="resident-summary-heading">
        <span className="resident-report-period">
          {period.start
            ? `${shortDate(period.start)} – ${shortDate(period.end, { year: 'numeric' })}`
            : 'All recorded usage'}
        </span>
        <button
          className="text-button"
          onClick={() => {
            setEditingDates(!editingDates)
            setFilterError('')
          }}
          aria-expanded={editingDates}
          aria-controls="resident-date-filter"
        >
          {editingDates ? 'Close dates' : 'Change dates'} <Icon name="calendar" size={14} />
        </button>
      </div>
      {editingDates && (
        <form id="resident-date-filter" className="resident-date-filter" onSubmit={filter}>
          <label>
            From
            <input
              type="date"
              name="start"
              value={dates.start}
              onChange={(e) => setDates({ ...dates, start: e.target.value })}
            />
          </label>
          <label>
            To
            <input
              type="date"
              name="end"
              value={dates.end}
              onChange={(e) => setDates({ ...dates, end: e.target.value })}
            />
          </label>
          <div className="button-row">
            <button type="submit">Apply period</button>
            <button type="button" onClick={resetPeriod}>
              All time
            </button>
          </div>
          {filterError && (
            <p className="form-error" role="alert">
              {filterError}
            </p>
          )}
        </form>
      )}
      {data && (
        <>
          <ResidentSummary
            items={[
              {
                label: 'Consumption',
                value: records.length ? formatKwh(data.totalKwh) : '—',
                unit: 'kWh',
                note: period.start ? 'Selected period' : 'All recorded intervals',
              },
              {
                label: 'Daily average',
                value: records.length ? formatKwh(data.averageDailyKwh) : '—',
                unit: 'kWh / day',
                note: 'Per measured day',
              },
              {
                label: 'Latest interval',
                value: latest ? formatKwh(latest.usageKwh) : '—',
                unit: 'kWh',
                note: latest ? shortDate(latest.period.endDate) : 'No measured intervals',
              },
              {
                label: 'Meter counter',
                value: data.meter?.lastReadingAt ? formatKwh(data.meter.lastReadingKwh) : '—',
                unit: 'kWh',
                note: 'Cumulative · all time',
              },
            ]}
          />
          <ConsumptionChart records={records} title="Consumption" />
          <section className="panel monthly-panel">
            <SectionHeading title="Monthly breakdown">
              <span className="resident-unit-label">kWh</span>
            </SectionHeading>
            <p className="chart-footnote">
              Grouped by the interval end month. Expand a month for exact dates.
            </p>
            {!months.length && (
              <p className="resident-empty-note">No measured intervals in this period.</p>
            )}
            {months.map((month) => (
              <div className="month-group" key={month.key}>
                <button
                  className="month-toggle"
                  aria-expanded={expanded === month.key}
                  onClick={() => setExpanded(expanded === month.key ? null : month.key)}
                >
                  <span>{month.label}</span>
                  <strong>
                    {formatKwh(month.value)} <small>kWh</small>
                    <Icon
                      name="chevron"
                      className={expanded === month.key ? 'rotate-chevron' : ''}
                      size={15}
                    />
                  </strong>
                </button>
                {expanded === month.key && (
                  <div className="month-detail">
                    <div className="table-scroll">
                      <table>
                        <thead>
                          <tr>
                            <th>From</th>
                            <th>To</th>
                            <th>Consumption (kWh)</th>
                          </tr>
                        </thead>
                        <tbody>
                          {month.records.map((r) => (
                            <tr key={r.usageId}>
                              <td>{r.period.startDate}</td>
                              <td>{r.period.endDate}</td>
                              <td>{formatKwh(r.usageKwh)}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                )}
              </div>
            ))}
          </section>
          <details className="panel history-disclosure">
            <summary>
              <span>Reading history</span>
              <span>
                {data.readings.length} readings <Icon name="chevron" size={15} />
              </span>
            </summary>
            <p className="chart-footnote">Cumulative counters, recorded in Africa/Johannesburg.</p>
            {!data.readings.length ? (
              <p>No readings yet.</p>
            ) : (
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Recorded</th>
                      <th>Counter (kWh)</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.readings.map((r) => (
                      <tr key={r.readingId}>
                        <td>{r.recordedAt.replace('T', ' ')}</td>
                        <td>{formatKwh(r.cumulativeKwh)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </details>
          <p className="chart-footnote page-footnote">
            Only complete measured intervals are included. Partial intervals and missing days are
            not estimated.
          </p>
        </>
      )}
    </div>
  )
}
