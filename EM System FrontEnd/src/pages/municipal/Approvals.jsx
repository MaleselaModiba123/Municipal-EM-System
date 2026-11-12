import { useState } from 'react'
import useResource from '../../hooks/useResource.js'
import DataState from '../../components/DataState.jsx'
import Pagination from '../../components/Pagination.jsx'
import { request } from '../../services/api.js'
function ReviewRequest({ item, onReviewed }) {
  const [note, setNote] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const review = async (event, decision) => {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await request(`/api/municipal/requests/${item.requestId}/${decision}`, {
        method: 'POST',
        body: { note },
      })
      onReviewed()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }
  return (
    <article className="request-card">
      <div className="page-heading">
        <h2>{item.residentName}</h2>
        <span className="status-badge">{item.status}</span>
      </div>
      <dl className="detail-list">
        {[
          ['Request', item.requestId],
          ['Resident ID', item.userId],
          ['Resident address', item.address],
          ['Area', item.area],
          ['Requested meter', item.meterNumber],
          ['Municipal property reference', item.propertyReference],
          ['Submitted', item.requestedAt.replace('T', ' ')],
        ].map(([key, value]) => (
          <div className="detail-row" key={key}>
            <dt>{key}</dt>
            <dd>{value}</dd>
          </div>
        ))}
      </dl>
      {item.status === 'PENDING' ? (
        <form className="account-form" onSubmit={(e) => review(e, 'approve')}>
          <label>
            Review reason for request {item.requestId}
            <textarea
              required
              maxLength={1000}
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder="Record the property verification result. Do not enter passwords."
            />
          </label>
          <div className="button-row">
            <button disabled={busy} type="submit">
              Approve assignment
            </button>
            <button
              disabled={busy}
              type="button"
              onClick={(e) => {
                if (!note.trim()) {
                  setError('A review reason is required.')
                  return
                }
                review(e, 'reject')
              }}
            >
              Reject request
            </button>
          </div>
        </form>
      ) : (
        <p>
          Reviewed by {item.reviewedBy} · {item.reviewNote}
        </p>
      )}
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
    </article>
  )
}
export default function Approvals() {
  const [status, setStatus] = useState('PENDING')
  const [page, setPage] = useState(0)
  const params = new URLSearchParams({ page, size: 20 })
  if (status) params.set('status', status)
  const { data, error, loading, refresh } = useResource('/api/municipal/requests?' + params)
  const [message, setMessage] = useState('')
  return (
    <div>
      <div className="page-heading">
        <div>
          <p className="eyebrow">Resident onboarding</p>
          <h1>Meter-link approvals</h1>
          <p>
            Verify entitlement to the provisioned property before approving. Pending requests do not
            assign meters.
          </p>
        </div>
        <button onClick={refresh}>Refresh requests</button>
      </div>
      <label className="standalone-filter">
        Request status
        <select
          value={status}
          onChange={(e) => {
            setStatus(e.target.value)
            setPage(0)
            setMessage('')
          }}
        >
          <option value="PENDING">Pending</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
          <option value="">All requests</option>
        </select>
      </label>
      {message && <p role="status">{message}</p>}
      <DataState loading={loading} error={error} onRetry={refresh} />
      {data && (
        <>
          {data.items.map((item) => (
            <ReviewRequest
              key={item.requestId}
              item={item}
              onReviewed={() => {
                setMessage('Review saved and recorded in audit history.')
                refresh()
              }}
            />
          ))}
          {!data.items.length && (
            <section className="panel">
              <p>No requests match this status.</p>
            </section>
          )}
          <Pagination data={data} onPage={setPage} />
        </>
      )}
    </div>
  )
}
