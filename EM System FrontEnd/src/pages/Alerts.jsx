import { useState } from 'react'
import useDashboard from '../hooks/useDashboard.js'
import { acknowledgeAlert } from '../services/ResidentService.js'
import DataState from '../components/DataState.jsx'
import { RefreshButton, SegmentedControl } from '../components/energy/EnergyUI.jsx'
import Icon from '../components/energy/Icon.jsx'
import { shortDate } from '../lib/energy.js'
export default function Alerts({ onBack }) {
  const { data, error, loading, refresh } = useDashboard()
  const [actionError, setActionError] = useState('')
  const [busy, setBusy] = useState(null)
  const [filter, setFilter] = useState('all')
  const acknowledge = async (id) => {
    setBusy(id)
    setActionError('')
    try {
      await acknowledgeAlert(id)
      refresh()
    } catch (err) {
      setActionError(err.message)
    } finally {
      setBusy(null)
    }
  }
  const alerts = (data?.alerts || []).filter(
    (alert) => filter === 'all' || (filter === 'new' ? !alert.acknowledged : alert.acknowledged),
  )
  return (
    <div className="dashboard energy-dashboard alerts-page">
      <div className="page-heading">
        <div>
          <button className="text-button back-link" onClick={onBack}>
            <Icon name="back" size={17} /> Overview
          </button>
          <h1>Alerts</h1>
          <p className="page-description">Usage notices and municipal feedback.</p>
        </div>
        <RefreshButton onClick={refresh} busy={loading} />
      </div>
      <div className="alerts-toolbar">
        <SegmentedControl
          label="Filter alerts"
          value={filter}
          onChange={setFilter}
          options={[
            { value: 'all', label: 'All alerts' },
            { value: 'new', label: 'To acknowledge' },
            { value: 'read', label: 'Acknowledged' },
          ]}
        />
        {data && <span className="count-chip">{data.activeAlerts} to acknowledge</span>}
      </div>
      <DataState loading={loading && !data} error={error} onRetry={refresh} />
      {actionError && (
        <p role="alert" className="form-error">
          {actionError}
        </p>
      )}
      {data && (
        <div className="resident-alerts-list">
          {!alerts.length ? (
            <section className="panel">
              <p className="resident-empty-note">No alerts match this view.</p>
            </section>
          ) : (
            alerts.map((alert) => (
              <article
                className={`panel resident-alert ${alert.acknowledged ? 'is-acknowledged' : ''}`}
                key={alert.alertId}
              >
                <div>
                  <div className="alert-title">
                    <h2>{alert.type.toLowerCase().replaceAll('_', ' ')}</h2>
                    <span
                      className={`status-badge ${alert.acknowledged ? 'status-active' : 'status-pending'}`}
                    >
                      {alert.acknowledged ? 'Acknowledged' : 'New'}
                    </span>
                  </div>
                  <p>{alert.message}</p>
                  <div className="notification-meta">
                    <span>
                      <Icon name="calendar" size={14} />
                      {shortDate(alert.timestamp, { year: 'numeric' })}
                    </span>
                    <span>Municipal review: {alert.resolved ? 'Resolved' : 'Open'}</span>
                  </div>
                  {alert.resolutionNote && (
                    <p className="review-feedback">Municipal feedback: {alert.resolutionNote}</p>
                  )}
                  {!alert.acknowledged && (
                    <button
                      className="action-button"
                      disabled={busy !== null}
                      onClick={() => acknowledge(alert.alertId)}
                    >
                      {busy === alert.alertId ? 'Saving…' : 'Acknowledge alert'}{' '}
                      <Icon name="check" size={15} />
                    </button>
                  )}
                </div>
              </article>
            ))
          )}
        </div>
      )}
    </div>
  )
}
