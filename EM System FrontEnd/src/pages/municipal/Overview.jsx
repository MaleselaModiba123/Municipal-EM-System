import { useState } from 'react'
import useResource from '../../hooks/useResource.js'
import DataState from '../../components/DataState.jsx'
import { formatKwh } from '../../lib/format.js'
import { shortDate } from '../../lib/energy.js'
import { request } from '../../services/api.js'
import { RefreshButton } from '../../components/energy/EnergyUI.jsx'
import Icon from '../../components/energy/Icon.jsx'

function ResolveAlert({ alert, onResolved, onNavigate }) {
  const [note, setNote] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const title = alert.type.toLowerCase().replaceAll('_', ' ')
  const submit = async (event) => {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await request(`/api/municipal/alerts/${alert.alertId}/resolve`, {
        method: 'POST',
        body: { note },
      })
      onResolved()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }
  return (
    <details className="ops-alert">
      <summary>
        <span className="ops-alert-indicator" aria-hidden="true" />
        <span className="ops-alert-title">{title}</span>
        <time dateTime={alert.timestamp}>{shortDate(alert.timestamp)}</time>
        <Icon name="chevron" size={14} />
      </summary>
      <div className="ops-alert-detail">
        <p>{alert.message}</p>
        {alert.userId && (
          <p className="ops-note">
            {alert.acknowledged
              ? 'Acknowledged by resident.'
              : 'Resident has not acknowledged this alert.'}
          </p>
        )}
        {alert.meterId && (
          <button
            className="ops-text-link"
            onClick={() => onNavigate(`/municipal/meters/${alert.meterId}`)}
          >
            View meter <Icon name="arrow" size={13} />
          </button>
        )}
        <form onSubmit={submit}>
          <label>
            Resolution note
            <textarea
              required
              maxLength={1000}
              rows={2}
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder="Record your findings and action taken"
            />
          </label>
          <button disabled={busy} type="submit">
            {busy ? 'Saving…' : 'Resolve alert'}
          </button>
        </form>
        {error && (
          <p className="form-error" role="alert">
            {error}
          </p>
        )}
      </div>
    </details>
  )
}

export default function MunicipalOverview({ onNavigate }) {
  const [dates, setDates] = useState(null)
  const [period, setPeriod] = useState('')
  const [filterError, setFilterError] = useState('')
  const [editingDates, setEditingDates] = useState(false)
  const [comparison, setComparison] = useState('consumption')
  const [showAllAlerts, setShowAllAlerts] = useState(false)
  const { data, error, loading, refresh } = useResource('/api/municipal/dashboard' + period)
  const selectedDates = dates || { startDate: data?.startDate || '', endDate: data?.endDate || '' }
  const apply = (event) => {
    event.preventDefault()
    const values = Object.fromEntries(new FormData(event.currentTarget))
    setDates(values)
    if (!values.startDate || !values.endDate || values.endDate < values.startDate) {
      setFilterError('Select both dates in chronological order.')
      return
    }
    setFilterError('')
    setPeriod('?' + new URLSearchParams(values))
    setEditingDates(false)
  }
  const resetPeriod = () => {
    setPeriod('')
    setDates(null)
    setFilterError('')
    setEditingDates(false)
  }
  const rankedAreas = (data?.areas || []).toSorted(
    (a, b) =>
      (comparison === 'consumption' ? b.totalKwh - a.totalKwh : b.meterCount - a.meterCount) ||
      a.area.localeCompare(b.area),
  )
  const maximum = Math.max(1, ...(data?.areas || []).map((area) => area.totalKwh))
  const alerts = showAllAlerts ? data?.alerts : data?.alerts.slice(0, 4)

  return (
    <div className="municipal-overview ops-overview">
      <div className="page-heading">
        <div>
          <h1>Overview</h1>
          <p>Electricity consumption and meter activity.</p>
        </div>
        <RefreshButton onClick={refresh} busy={loading} label="Refresh municipal overview" />
      </div>
      <DataState loading={loading && !data} error={error} onRetry={refresh} />
      {data && (
        <>
          <section className="ops-summary" aria-label="Current municipal summary">
            <div className="ops-stat">
              <span>Residents</span>
              <strong>{data.residents}</strong>
              <small>{data.areas.length} municipal areas</small>
            </div>
            <button className="ops-stat" onClick={() => onNavigate('/municipal/meters')}>
              <span>Meters</span>
              <strong>{data.totalMeters}</strong>
              <small>
                {data.assignedMeters} assigned · {data.unassignedMeters} unassigned
              </small>
            </button>
            <button className="ops-stat" onClick={() => onNavigate('/municipal/approvals')}>
              <span>Pending approvals</span>
              <strong>{data.pendingRequests}</strong>
              <small>
                View requests <Icon name="arrow" size={12} />
              </small>
            </button>
            <a className="ops-stat" href="#municipal-alerts">
              <span>Open alerts</span>
              <strong>{data.activeAlerts}</strong>
              <small>Awaiting municipal review</small>
            </a>
          </section>

          <div className="ops-workspace">
            <section className="ops-panel ops-consumption" aria-labelledby="area-consumption-title">
              <header className="ops-panel-header">
                <h2 id="area-consumption-title">Consumption by area</h2>
                <button
                  className="ops-text-link"
                  onClick={() => {
                    setEditingDates(!editingDates)
                    setFilterError('')
                  }}
                  aria-expanded={editingDates}
                  aria-controls="consumption-date-filter"
                >
                  {editingDates ? 'Close dates' : 'Change dates'}
                  <Icon name="calendar" size={15} />
                </button>
              </header>
              <div className="ops-consumption-total">
                <strong>
                  {formatKwh(data.totalKwh)} <small>kWh</small>
                </strong>
                <span>
                  {shortDate(data.startDate)} – {shortDate(data.endDate, { year: 'numeric' })}
                </span>
              </div>
              {editingDates && (
                <form id="consumption-date-filter" className="ops-date-filter" onSubmit={apply}>
                  <label>
                    From
                    <input
                      required
                      type="date"
                      name="startDate"
                      value={selectedDates.startDate}
                      onChange={(e) => setDates({ ...selectedDates, startDate: e.target.value })}
                    />
                  </label>
                  <label>
                    To
                    <input
                      required
                      type="date"
                      name="endDate"
                      value={selectedDates.endDate}
                      onChange={(e) => setDates({ ...selectedDates, endDate: e.target.value })}
                    />
                  </label>
                  <div className="button-row">
                    <button type="submit">Apply dates</button>
                    <button type="button" onClick={resetPeriod}>
                      This month
                    </button>
                  </div>
                  {filterError && (
                    <p className="form-error" role="alert">
                      {filterError}
                    </p>
                  )}
                </form>
              )}
              <table className="ops-areas-table">
                <thead>
                  <tr>
                    <th scope="col">Area</th>
                    <th scope="col" aria-sort={comparison === 'meters' ? 'descending' : 'none'}>
                      <button
                        className="ops-sort"
                        aria-label="Sort areas by meter count"
                        onClick={() => setComparison('meters')}
                      >
                        Meters {comparison === 'meters' && <span aria-hidden="true">↓</span>}
                      </button>
                    </th>
                    <th
                      scope="col"
                      aria-sort={comparison === 'consumption' ? 'descending' : 'none'}
                    >
                      <button
                        className="ops-sort"
                        aria-label="Sort areas by consumption"
                        onClick={() => setComparison('consumption')}
                      >
                        kWh {comparison === 'consumption' && <span aria-hidden="true">↓</span>}
                      </button>
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {rankedAreas.map((area) => (
                    <tr key={area.zoneId}>
                      <th scope="row">
                        <button
                          className="ops-area-link"
                          onClick={() => onNavigate(`/municipal/meters?zoneId=${area.zoneId}`)}
                        >
                          {area.area}
                        </button>
                        <span className="ops-district">{area.district}</span>
                      </th>
                      <td>{area.meterCount}</td>
                      <td>
                        <span>{formatKwh(area.totalKwh)}</span>
                        <span className="ops-area-bar" aria-hidden="true">
                          <span
                            style={{ width: `${(Math.max(0, area.totalKwh) / maximum) * 100}%` }}
                          />
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {!data.areas.length && (
                <p className="ops-empty">No areas yet. Add an area in Operations.</p>
              )}
              <p className="ops-table-note">
                Complete measured intervals for the selected dates. Meter counts show current
                inventory.
              </p>
            </section>

            <div className="ops-aside">
              <section className="ops-panel" aria-labelledby="reading-attention-title">
                <header className="ops-panel-header">
                  <h2 id="reading-attention-title">Meter attention</h2>
                </header>
                <div className="ops-attention-list">
                  <button onClick={() => onNavigate('/municipal/meters?status=FAULTY')}>
                    <span>Faulty meters</span>
                    <strong>{data.faultyMeters}</strong>
                    <Icon name="chevron" size={14} />
                  </button>
                  <button
                    onClick={() => onNavigate('/municipal/meters?readingState=stale&status=ACTIVE')}
                  >
                    <span>Readings over {data.staleAfterDays} days old</span>
                    <strong>{data.staleMeters}</strong>
                    <Icon name="chevron" size={14} />
                  </button>
                  <button
                    onClick={() =>
                      onNavigate('/municipal/meters?readingState=missing&status=ACTIVE')
                    }
                  >
                    <span>Active, no readings yet</span>
                    <strong>{data.neverReadMeters}</strong>
                    <Icon name="chevron" size={14} />
                  </button>
                </div>
                <p className="ops-note">A missing reading does not confirm a power outage.</p>
              </section>

              <section
                className="ops-panel ops-alerts"
                id="municipal-alerts"
                aria-labelledby="municipal-alerts-title"
              >
                <header className="ops-panel-header">
                  <h2 id="municipal-alerts-title">Open alerts</h2>
                  <span className="ops-subtle-count">{data.activeAlerts}</span>
                </header>
                {!data.alerts.length ? (
                  <p className="ops-empty">No open alerts.</p>
                ) : (
                  <div>
                    {alerts.map((alert) => (
                      <ResolveAlert
                        key={alert.alertId}
                        alert={alert}
                        onResolved={refresh}
                        onNavigate={onNavigate}
                      />
                    ))}
                  </div>
                )}
                {data.alerts.length > 4 && (
                  <button
                    className="ops-text-link ops-alert-toggle"
                    onClick={() => setShowAllAlerts(!showAllAlerts)}
                    aria-expanded={showAllAlerts}
                  >
                    {showAllAlerts ? 'Show fewer' : `Show all ${data.alerts.length} alerts`}
                  </button>
                )}
                {data.activeAlerts > data.alerts.length && (
                  <p className="ops-note">
                    Showing the latest {data.alerts.length} unresolved alerts.
                  </p>
                )}
                <p className="ops-note">
                  Resident acknowledgment does not close a municipal review.
                </p>
              </section>
            </div>
          </div>
        </>
      )}
    </div>
  )
}
