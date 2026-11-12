import { useState } from 'react'
import useResource from '../../hooks/useResource.js'
import DataState from '../../components/DataState.jsx'
import Pagination from '../../components/Pagination.jsx'
import { formatKwh } from '../../lib/format.js'
export default function MeterInventory({ onNavigate }) {
  const [filters, setFilters] = useState(() => {
    const initial = new URLSearchParams(window.location.search)
    return {
      q: '',
      zoneId: initial.get('zoneId') || '',
      status: initial.get('status') || '',
      assignment: '',
      readingState: initial.get('readingState') || '',
    }
  })
  const [applied, setApplied] = useState(filters)
  const [page, setPage] = useState(0)
  const zones = useResource('/zones/getAll')
  const params = new URLSearchParams({ page, size: 20 })
  Object.entries(applied).forEach(([key, value]) => {
    if (value) params.set(key, value)
  })
  const { data, error, loading, refresh } = useResource('/api/municipal/meters?' + params)
  const update = (key, value) => setFilters({ ...filters, [key]: value })
  return (
    <div>
      <div className="page-heading">
        <div>
          <p className="eyebrow">Municipal inventory</p>
          <h1>Meter inventory</h1>
          <p>Search by meter number or property reference, then inspect ownership and history.</p>
        </div>
        <button onClick={() => onNavigate('/municipal/operations')}>Provision a meter</button>
      </div>
      <form
        className="panel filter-form"
        onSubmit={(e) => {
          e.preventDefault()
          setApplied({ ...filters })
          setPage(0)
        }}
      >
        <label>
          Search inventory
          <input
            value={filters.q}
            onChange={(e) => update('q', e.target.value)}
            placeholder="Meter number or property"
          />
        </label>
        <label>
          Area
          <select value={filters.zoneId} onChange={(e) => update('zoneId', e.target.value)}>
            <option value="">All areas</option>
            {zones.data?.map((z) => (
              <option key={z.zoneId} value={z.zoneId}>
                {z.area} ({z.district})
              </option>
            ))}
          </select>
        </label>
        <label>
          Meter status
          <select value={filters.status} onChange={(e) => update('status', e.target.value)}>
            <option value="">All statuses</option>
            {['ACTIVE', 'INACTIVE', 'FAULTY', 'RETIRED'].map((s) => (
              <option key={s}>{s}</option>
            ))}
          </select>
        </label>
        <label>
          Assignment
          <select value={filters.assignment} onChange={(e) => update('assignment', e.target.value)}>
            <option value="">All assignments</option>
            <option value="assigned">Assigned</option>
            <option value="unassigned">Unassigned</option>
          </select>
        </label>
        <label>
          Readings
          <select
            value={filters.readingState}
            onChange={(e) => update('readingState', e.target.value)}
          >
            <option value="">All readings</option>
            <option value="missing">Never reported</option>
            <option value="stale">Stale</option>
            <option value="recent">Recent</option>
          </select>
        </label>
        <button type="submit">Apply filters</button>
        <button
          type="button"
          onClick={() => {
            const empty = { q: '', zoneId: '', status: '', assignment: '', readingState: '' }
            setFilters(empty)
            setApplied(empty)
            setPage(0)
          }}
        >
          Clear filters
        </button>
      </form>
      {zones.error && (
        <p role="alert">
          Area filters could not load. <button onClick={zones.refresh}>Retry areas</button>
        </p>
      )}
      <DataState loading={loading} error={error} onRetry={refresh} />
      {data && (
        <section className="panel">
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Meter</th>
                  <th>Property</th>
                  <th>Area</th>
                  <th>Owner</th>
                  <th>Status</th>
                  <th>Latest counter</th>
                  <th>Details</th>
                </tr>
              </thead>
              <tbody>
                {data.items.map((m) => (
                  <tr key={m.meterId}>
                    <td>{m.meterNumber}</td>
                    <td>{m.houseId}</td>
                    <td>{m.area}</td>
                    <td>{m.ownerName || 'Unassigned'}</td>
                    <td>
                      <span className={`status-badge status-${m.status.toLowerCase()}`}>
                        {m.status}
                      </span>
                    </td>
                    <td>
                      {m.lastReadingAt ? `${formatKwh(m.lastReadingKwh)} kWh` : 'No readings'}
                    </td>
                    <td>
                      <button onClick={() => onNavigate(`/municipal/meters/${m.meterId}`)}>
                        Inspect meter
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {!data.items.length && <p>No meters match these filters.</p>}
          <Pagination data={data} onPage={setPage} />
        </section>
      )}
    </div>
  )
}
