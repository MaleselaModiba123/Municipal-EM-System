import { useState } from 'react'
import useResource from '../../hooks/useResource.js'
import DataState from '../../components/DataState.jsx'
import Pagination from '../../components/Pagination.jsx'
const actions = [
  'TEST_ACCOUNT_SEEDED',
  'STAFF_ACCOUNT_BOOTSTRAPPED',
  'USER_CREATED',
  'PROFILE_UPDATED',
  'USER_DELETED',
  'AREA_CREATED',
  'AREA_UPDATED',
  'AREA_DELETED',
  'METER_PROVISIONED',
  'METER_UPDATED',
  'METER_DELETED',
  'METER_ASSIGNED',
  'METER_RELEASED',
  'METER_STATUS_CHANGED',
  'READING_RECORDED',
  'METER_LINK_REQUESTED',
  'METER_LINK_APPROVED',
  'METER_LINK_REJECTED',
  'ALERT_RESOLVED',
  'USAGE_CREATED',
  'USAGE_UPDATED',
  'USAGE_DELETED',
  'ALERT_CREATED',
  'ALERT_UPDATED',
  'ALERT_DELETED',
]
export default function AuditHistory() {
  const [filters, setFilters] = useState({ action: '', actor: '' })
  const [applied, setApplied] = useState(filters)
  const [page, setPage] = useState(0)
  const params = new URLSearchParams({ page, size: 20 })
  Object.entries(applied).forEach(([key, value]) => {
    if (value.trim()) params.set(key, value.trim())
  })
  const { data, error, loading, refresh } = useResource('/api/municipal/audit?' + params)
  return (
    <div>
      <p className="eyebrow">Accountability</p>
      <h1>Audit history</h1>
      <p>
        Recorded actions from this feature's introduction onward. Times use Africa/Johannesburg.
        SYSTEM identifies bootstrap, seeding or other non-session operations.
      </p>
      <form
        className="panel filter-form"
        onSubmit={(e) => {
          e.preventDefault()
          setApplied({ ...filters })
          setPage(0)
        }}
      >
        <label>
          Action
          <select
            value={filters.action}
            onChange={(e) => setFilters({ ...filters, action: e.target.value })}
          >
            <option value="">All actions</option>
            {actions.map((action) => (
              <option key={action}>{action}</option>
            ))}
          </select>
        </label>
        <label>
          Exact actor ID
          <input
            value={filters.actor}
            onChange={(e) => setFilters({ ...filters, actor: e.target.value })}
            placeholder="Staff/resident ID or SYSTEM"
          />
        </label>
        <button type="submit">Apply filters</button>
        <button
          type="button"
          onClick={() => {
            setFilters({ action: '', actor: '' })
            setApplied({ action: '', actor: '' })
            setPage(0)
          }}
        >
          Clear filters
        </button>
      </form>
      <DataState loading={loading} error={error} onRetry={refresh} />
      {data && (
        <section className="panel">
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Time</th>
                  <th>Actor</th>
                  <th>Action</th>
                  <th>Resource</th>
                  <th>Details</th>
                </tr>
              </thead>
              <tbody>
                {data.items.map((event) => (
                  <tr key={event.eventId}>
                    <td>{event.occurredAt.replace('T', ' ')}</td>
                    <td>{event.actor}</td>
                    <td>{event.action}</td>
                    <td>
                      {event.resourceType} #{event.resourceId}
                    </td>
                    <td>{event.detail}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {!data.items.length && <p>No audit events match these filters.</p>}
          <Pagination data={data} onPage={setPage} />
        </section>
      )}
    </div>
  )
}
