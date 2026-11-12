import { useState } from 'react'
import useDashboard from '../hooks/useDashboard.js'
import DataState from '../components/DataState.jsx'
import ResidentSummary from '../components/ResidentSummary.jsx'
import { formatKwh } from '../lib/format.js'
import { intervalSummary, selectIntervals, shortDate } from '../lib/energy.js'
import { RefreshButton } from '../components/energy/EnergyUI.jsx'
import ConsumptionChart from '../components/energy/ConsumptionChart.jsx'
import Icon from '../components/energy/Icon.jsx'

export default function Home({ user, onNavigate }) {
  const { data, error, loading, refresh } = useDashboard()
  const [range, setRange] = useState('30')
  const records = selectIntervals(data?.records, range)
  const summary = intervalSummary(records)
  const pending = data?.meterRequests?.some((item) => item.status === 'PENDING')
  const rejected = data?.meterRequests?.[0]?.status === 'REJECTED'
  const meter = data?.meter

  return (
    <div className="home resident-overview">
      <div className="page-heading">
        <div>
          <h1>Overview</h1>
          <p>Welcome back, {user.name}.</p>
        </div>
        <RefreshButton onClick={refresh} busy={loading} label="Refresh overview" />
      </div>
      <DataState loading={loading && !data} error={error} onRetry={refresh} />
      {data && (
        <>
          {!meter && (
            <div className="resident-link-notice">
              <div>
                <strong>
                  {pending
                    ? 'Meter request pending'
                    : rejected
                      ? 'Your meter request needs attention'
                      : 'No meter linked'}
                </strong>
                <p>
                  {pending
                    ? 'Your municipality is reviewing your request. Usage will appear after approval and recorded readings.'
                    : rejected
                      ? 'Review the municipal feedback in Account before submitting another request.'
                      : 'Request a link to the meter provided by your municipality to start viewing usage.'}
                </p>
              </div>
              <button className="text-button" onClick={() => onNavigate('account')}>
                View account <Icon name="arrow" size={14} />
              </button>
            </div>
          )}
          <div className="resident-summary-heading">
            <h2>Usage summary</h2>
            <label className="resident-period-control">
              Period
              <select value={range} onChange={(e) => setRange(e.target.value)}>
                <option value="7">Last 7 days</option>
                <option value="30">Last 30 days</option>
                <option value="all">All time</option>
              </select>
            </label>
          </div>
          <ResidentSummary
            items={[
              {
                label: 'Consumption',
                value: summary.days ? formatKwh(summary.total) : '—',
                unit: 'kWh',
                note: range === 'all' ? 'All recorded intervals' : `Last ${range} days`,
              },
              {
                label: 'Daily average',
                value: summary.days ? formatKwh(summary.average) : '—',
                unit: 'kWh / day',
                note: summary.days
                  ? `${summary.days} measured ${summary.days === 1 ? 'day' : 'days'}`
                  : 'No measured intervals',
              },
              {
                label: 'Meter counter',
                value: meter?.lastReadingAt ? formatKwh(meter.lastReadingKwh) : '—',
                unit: 'kWh',
                note: meter?.lastReadingAt ? 'Cumulative · all time' : 'No readings yet',
              },
              {
                label: 'Alerts',
                value: data.activeAlerts,
                note: 'To acknowledge',
                onClick: () => onNavigate('alerts'),
              },
            ]}
          />
          <div className="resident-workspace">
            <ConsumptionChart records={records} title="Consumption" />
            <div className="resident-aside">
              <section className="panel resident-meter-card">
                <div className="resident-panel-heading">
                  <h2>Your meter</h2>
                  {meter && (
                    <span className={`status-badge status-${meter.status.toLowerCase()}`}>
                      {meter.status.toLowerCase()}
                    </span>
                  )}
                </div>
                {meter ? (
                  <>
                    <strong className="resident-meter-number">{meter.meterNumber}</strong>
                    <dl className="detail-list">
                      <div className="detail-row">
                        <dt>Last reading</dt>
                        <dd>{shortDate(meter.lastReadingAt, { year: 'numeric' })}</dd>
                      </div>
                    </dl>
                    <details className="resident-meter-details">
                      <summary>
                        Meter details <Icon name="chevron" size={14} />
                      </summary>
                      <dl className="detail-list">
                        <div className="detail-row">
                          <dt>Property reference</dt>
                          <dd>{meter.houseId}</dd>
                        </div>
                        <div className="detail-row">
                          <dt>Last recorded</dt>
                          <dd>{meter.lastReadingAt?.replace('T', ' ') || 'No readings yet'}</dd>
                        </div>
                      </dl>
                    </details>
                    <button className="text-button" onClick={() => onNavigate('usage')}>
                      View reading history <Icon name="arrow" size={14} />
                    </button>
                  </>
                ) : (
                  <>
                    <p className="resident-empty-note">
                      {pending
                        ? 'Your meter will appear here once the municipality approves your request.'
                        : 'There is no meter assigned to this account.'}
                    </p>
                    <button className="text-button" onClick={() => onNavigate('account')}>
                      {pending ? 'View request' : 'Manage meter link'}{' '}
                      <Icon name="arrow" size={14} />
                    </button>
                  </>
                )}
              </section>
              <section className="panel resident-recent-alerts">
                <div className="resident-panel-heading">
                  <h2>Recent alerts</h2>
                  <button className="text-button" onClick={() => onNavigate('alerts')}>
                    View all <Icon name="arrow" size={13} />
                  </button>
                </div>
                {data.alerts.length ? (
                  <div>
                    {data.alerts.slice(0, 3).map((alert) => (
                      <button
                        className="resident-alert-link"
                        key={alert.alertId}
                        onClick={() => onNavigate('alerts')}
                      >
                        <span
                          className={`resident-alert-marker ${alert.acknowledged ? 'is-read' : ''}`}
                          aria-hidden="true"
                        />
                        <span>{alert.type.toLowerCase().replaceAll('_', ' ')}</span>
                        <time dateTime={alert.timestamp}>{shortDate(alert.timestamp)}</time>
                        <Icon name="chevron" size={13} />
                      </button>
                    ))}
                  </div>
                ) : (
                  <p className="resident-empty-note">No alerts to review.</p>
                )}
              </section>
            </div>
          </div>
        </>
      )}
    </div>
  )
}
