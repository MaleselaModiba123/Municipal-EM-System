import { useState } from 'react'
import useResource from '../../hooks/useResource.js'
import DataState from '../../components/DataState.jsx'
import { request } from '../../services/api.js'
import { formatKwh } from '../../lib/format.js'
export default function MeterDetail({ meterId, onNavigate }) {
  const { data, error, loading, refresh } = useResource(`/api/municipal/meters/${meterId}`)
  const [status, setStatus] = useState('')
  const [reason, setReason] = useState('')
  const [actionError, setActionError] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const execute = async (action, success) => {
    setBusy(true)
    setActionError('')
    setMessage('')
    try {
      await action()
      setMessage(success)
      refresh()
    } catch (err) {
      setActionError(err.message)
    } finally {
      setBusy(false)
    }
  }
  return (
    <div>
      <button className="back-button" onClick={() => onNavigate('/municipal/meters')}>
        ← Meter inventory
      </button>
      <h1>Meter details</h1>
      <DataState loading={loading} error={error} onRetry={refresh} />
      {message && <p role="status">{message}</p>}
      {actionError && (
        <p className="form-error" role="alert">
          {actionError}
        </p>
      )}
      {data && (
        <>
          <section className="panel">
            <h2>{data.meter.meterNumber}</h2>
            <dl className="detail-list">
              {[
                ['Property', data.meter.houseId],
                ['Area', data.meter.area],
                ['Owner', data.meter.ownerName || 'Unassigned'],
                ['Resident ID', data.meter.userId || '—'],
                ['Status', data.meter.status],
                [
                  'Latest counter',
                  data.meter.lastReadingAt
                    ? `${formatKwh(data.meter.lastReadingKwh)} kWh`
                    : 'No readings',
                ],
              ].map(([label, value]) => (
                <div className="detail-row" key={label}>
                  <dt>{label}</dt>
                  <dd>{value}</dd>
                </div>
              ))}
            </dl>
            {data.meter.userId && (
              <button
                disabled={busy}
                onClick={() => {
                  if (
                    window.confirm(
                      `Release ${data.meter.meterNumber}? Its resident will lose this assignment; historical records remain.`,
                    )
                  )
                    execute(
                      () => request(`/meters/unassign/${meterId}`, { method: 'POST' }),
                      'Assignment released. Historical records retained.',
                    )
                }}
              >
                Release assignment
              </button>
            )}
          </section>
          <form
            className="panel account-form"
            onSubmit={(e) => {
              e.preventDefault()
              execute(async () => {
                await request(`/api/municipal/meters/${meterId}/status`, {
                  method: 'PUT',
                  body: { status, reason },
                })
                setReason('')
                setStatus('')
              }, 'Meter status updated and recorded in audit history.')
            }}
          >
            <h2>Change meter status</h2>
            <p>
              Available meters are inactive until assigned to a resident. Assignment activates them;
              release makes them inactive again. Faulty and retired meters remain blocked. Restore a
              repaired meter to ACTIVE if assigned, or INACTIVE if unassigned. Release an assigned
              meter before retirement.
            </p>
            <label>
              New status
              <select required value={status} onChange={(e) => setStatus(e.target.value)}>
                <option value="">Choose status</option>
                {[data.meter.userId ? 'ACTIVE' : 'INACTIVE', 'FAULTY', 'RETIRED'].map((s) => (
                  <option key={s}>{s}</option>
                ))}
              </select>
            </label>
            <label>
              Reason for status change (up to 900 characters)
              <textarea
                required
                maxLength={900}
                value={reason}
                onChange={(e) => setReason(e.target.value)}
              />
            </label>
            <button disabled={busy} type="submit">
              Save status
            </button>
          </form>
          <section className="panel">
            <h2>Reading history</h2>
            <p>Latest 100 readings; timestamps use Africa/Johannesburg.</p>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Recorded</th>
                    <th>Resident at ingestion</th>
                    <th>Cumulative kWh</th>
                  </tr>
                </thead>
                <tbody>
                  {data.readings.map((r) => (
                    <tr key={r.readingId}>
                      <td>{r.recordedAt.replace('T', ' ')}</td>
                      <td>{r.userId || 'Unassigned'}</td>
                      <td>{formatKwh(r.cumulativeKwh)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {!data.readings.length && <p>No readings recorded.</p>}
          </section>
          <section className="panel">
            <h2>Consumption history</h2>
            <p>Latest 100 intervals; historical ownership is retained.</p>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>From</th>
                    <th>To</th>
                    <th>Resident</th>
                    <th>Consumption kWh</th>
                  </tr>
                </thead>
                <tbody>
                  {data.usage.map((r) => (
                    <tr key={r.usageId}>
                      <td>{r.period.startDate}</td>
                      <td>{r.period.endDate}</td>
                      <td>{r.userId}</td>
                      <td>{formatKwh(r.usageKwh)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {!data.usage.length && <p>No consumption intervals recorded.</p>}
          </section>
        </>
      )}
    </div>
  )
}
