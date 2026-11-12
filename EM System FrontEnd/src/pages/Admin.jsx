import { useEffect, useState } from 'react'
import { request } from '../services/api.js'
import DataState from '../components/DataState.jsx'

function Admin() {
  const [zones, setZones] = useState([])
  const [meters, setMeters] = useState([])
  const [zone, setZone] = useState({ district: '', area: '' })
  const [meter, setMeter] = useState({ meterNumber: '', houseId: '', zoneId: '' })
  const [reading, setReading] = useState({ meterId: '', cumulativeKwh: '', recordedAt: '' })
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [version, setVersion] = useState(0)
  const refresh = () => setVersion((value) => value + 1)
  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    Promise.all([request('/zones/getAll'), request('/meters/getAll')])
      .then(([areas, devices]) => {
        if (active) {
          setZones(areas)
          setMeters(devices)
        }
      })
      .catch((err) => {
        if (active) setError(err.message)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [version])
  const execute = async (event, action, success) => {
    event?.preventDefault()
    setBusy(true)
    setError('')
    setMessage('')
    try {
      await action()
      setMessage(success)
      refresh()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }
  return (
    <div className="dashboard">
      <h1>Operations</h1>
      <p>
        Provision areas and meters, and submit controlled readings. Use Meter inventory for
        assignments and history. Reading dates and times use Africa/Johannesburg.
      </p>
      <DataState loading={loading} error={error} onRetry={refresh} />
      {message && <p role="status">{message}</p>}
      <form
        className="panel account-form"
        onSubmit={(e) =>
          execute(
            e,
            async () => {
              await request('/zones/create', { method: 'POST', body: zone })
              setZone({ district: '', area: '' })
            },
            'Area created.',
          )
        }
      >
        <h2>Create municipal area</h2>
        <label>
          District
          <input
            required
            value={zone.district}
            onChange={(e) => setZone({ ...zone, district: e.target.value })}
          />
        </label>
        <label>
          Area
          <input
            required
            value={zone.area}
            onChange={(e) => setZone({ ...zone, area: e.target.value })}
          />
        </label>
        <button disabled={busy} type="submit">
          Create area
        </button>
      </form>
      <form
        className="panel account-form"
        onSubmit={(e) =>
          execute(
            e,
            async () => {
              await request('/meters/create', {
                method: 'POST',
                body: {
                  ...meter,
                  meterNumber: meter.meterNumber.trim().toUpperCase(),
                  zoneId: Number(meter.zoneId),
                },
              })
              setMeter({ meterNumber: '', houseId: '', zoneId: '' })
            },
            'Unassigned meter provisioned.',
          )
        }
      >
        <h2>Provision meter</h2>
        <label>
          Meter number
          <input
            required
            value={meter.meterNumber}
            onChange={(e) => setMeter({ ...meter, meterNumber: e.target.value })}
          />
        </label>
        <label>
          Unique property reference
          <input
            required
            value={meter.houseId}
            onChange={(e) => setMeter({ ...meter, houseId: e.target.value })}
          />
        </label>
        <label>
          Municipal area
          <select
            required
            value={meter.zoneId}
            onChange={(e) => setMeter({ ...meter, zoneId: e.target.value })}
          >
            <option value="">Choose area</option>
            {zones.map((z) => (
              <option key={z.zoneId} value={z.zoneId}>
                {z.area} ({z.district})
              </option>
            ))}
          </select>
        </label>
        <button disabled={busy} type="submit">
          Provision meter
        </button>
      </form>
      <form
        className="panel account-form"
        onSubmit={(e) =>
          execute(
            e,
            () =>
              request('/admin/readings', {
                method: 'POST',
                body: {
                  meterId: Number(reading.meterId),
                  cumulativeKwh: Number(reading.cumulativeKwh),
                  recordedAt:
                    reading.recordedAt.length === 16
                      ? `${reading.recordedAt}:00`
                      : reading.recordedAt,
                },
              }),
            'Reading recorded; usage and alerts updated.',
          )
        }
      >
        <h2>Reading simulator / manual ingestion</h2>
        <p>
          The first reading establishes a baseline. Submit a later reading on another day to
          calculate consumption. Counters cannot decrease and dates cannot be in the future.
        </p>
        <label>
          Meter
          <select
            required
            value={reading.meterId}
            onChange={(e) => setReading({ ...reading, meterId: e.target.value })}
          >
            <option value="">Choose meter</option>
            {meters.map((m) => (
              <option key={m.meterId} value={m.meterId} disabled={m.status !== 'ACTIVE'}>
                {m.meterNumber} ({m.status})
              </option>
            ))}
          </select>
        </label>
        <label>
          Cumulative counter (kWh)
          <input
            type="number"
            min="0"
            step="0.001"
            required
            value={reading.cumulativeKwh}
            onChange={(e) => setReading({ ...reading, cumulativeKwh: e.target.value })}
          />
        </label>
        <label>
          Recorded at (Africa/Johannesburg)
          <input
            type="datetime-local"
            required
            value={reading.recordedAt}
            onChange={(e) => setReading({ ...reading, recordedAt: e.target.value })}
          />
        </label>
        <button disabled={busy} type="submit">
          Record reading
        </button>
      </form>
    </div>
  )
}
export default Admin
