import { useState } from 'react'
import useDashboard from '../hooks/useDashboard.js'
import { updateProfile, claimMeter } from '../services/ResidentService.js'
import DataState from '../components/DataState.jsx'
import { RefreshButton, SectionHeading } from '../components/energy/EnergyUI.jsx'
import Icon from '../components/energy/Icon.jsx'
import EnergyScene from '../components/energy/EnergyScene.jsx'

const ADDRESS_FIELDS = Object.entries({
  streetNumber: 'Street number',
  streetName: 'Street name',
  suburb: 'Suburb',
  city: 'City',
  postalCode: 'Postal code',
})

export default function Account({ user, onUpdate, onLogout }) {
  const [profile, setProfile] = useState({
    name: user.name,
    email: user.email,
    password: '',
    address: {
      streetNumber: '',
      streetName: '',
      suburb: '',
      city: '',
      postalCode: '',
      ...user.address,
    },
  })
  const [meterNumber, setMeterNumber] = useState('')
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [actionError, setActionError] = useState('')
  const { data, error, loading, refresh } = useDashboard()

  const executeAction = async (event, action, success) => {
    event.preventDefault()
    setBusy(true)
    setMessage('')
    setActionError('')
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

  const handleProfileSubmit = (event) =>
    executeAction(
      event,
      async () => {
        const updated = await updateProfile(profile)
        onUpdate(updated)
        setProfile({ ...profile, password: '' })
      },
      'Your profile has been saved.',
    )

  const handleMeterSubmit = (event) =>
    executeAction(
      event,
      () => claimMeter(meterNumber.trim().toUpperCase()),
      'Request submitted. Your municipality will review your meter link.',
    )

  const updateProfileField = (field, value) => setProfile({ ...profile, [field]: value })

  const updateAddressField = (field, value) =>
    setProfile({ ...profile, address: { ...profile.address, [field]: value } })

  const meter = data?.meter
  const meterRequests = data?.meterRequests || []
  const canRequestMeter =
    data && !meter && !meterRequests.some((request) => request.status === 'PENDING')
  const initials = user.name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((word) => word[0])
    .join('')

  return (
    <div className="dashboard energy-dashboard account-page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">Made for your household</p>
          <h1>
            Your account<span className="heading-dot">.</span>
          </h1>
          <p className="page-description">Your profile, your home, your connection.</p>
        </div>
        <RefreshButton onClick={refresh} busy={loading} />
      </div>
      {message && (
        <p className="success-message" role="status">
          <Icon name="check" size={17} />
          {message}
        </p>
      )}
      {actionError && (
        <p className="form-error" role="alert">
          {actionError}
        </p>
      )}
      <section className="account-identity">
        <span className="account-avatar" aria-hidden="true">
          {initials}
        </span>
        <div>
          <strong>{user.name}</strong>
          <span>{user.email}</span>
          <small>
            User ID {user.userId} · Area {user.zoneId}
          </small>
        </div>
        <span className="status-pill">
          <span /> Resident
        </span>
      </section>
      <div className="account-grid">
        <form className="panel account-form" onSubmit={handleProfileSubmit}>
          <SectionHeading eyebrow="Personal details" title="Your profile">
            <Icon name="user" />
          </SectionHeading>
          <label>
            Name
            <input
              required
              value={profile.name}
              onChange={(e) => updateProfileField('name', e.target.value)}
              autoComplete="name"
            />
          </label>
          <label>
            Email
            <input
              type="email"
              required
              value={profile.email}
              onChange={(e) => updateProfileField('email', e.target.value)}
              autoComplete="email"
            />
          </label>
          <h3 className="form-divider">Household address</h3>
          <div className="address-fields">
            {ADDRESS_FIELDS.map(([key, label]) => (
              <label key={key}>
                {label}
                <input
                  required
                  pattern={key === 'postalCode' ? '[0-9]{4}' : undefined}
                  value={profile.address[key]}
                  onChange={(e) => updateAddressField(key, e.target.value)}
                />
              </label>
            ))}
          </div>
          <h3 className="form-divider">Account security</h3>
          <label>
            New password (optional)
            <input
              type="password"
              autoComplete="new-password"
              minLength={8}
              value={profile.password}
              onChange={(e) => updateProfileField('password', e.target.value)}
            />
          </label>
          <p className="field-hint">Leave blank to keep your current password.</p>
          <button type="submit" disabled={busy}>
            {busy ? 'Saving…' : 'Save profile'}
          </button>
        </form>
        <div>
          <section className="panel account-meter">
            <SectionHeading eyebrow="Your connection" title="Household meter">
              <Icon name="meter" />
            </SectionHeading>
            <DataState loading={loading && !data} error={error} onRetry={refresh} />
            {meter ? (
              <>
                <EnergyScene />
                <div className="assigned-meter-label">
                  <span className="status-pill">
                    <span /> {meter.status}
                  </span>
                  <strong>{meter.meterNumber}</strong>
                </div>
                <p className="property-reference">{meter.houseId}</p>
                <p className="chart-footnote">
                  Contact the municipality to release your assignment before changing meters.
                </p>
              </>
            ) : (
              canRequestMeter && (
                <form className="account-form" onSubmit={handleMeterSubmit}>
                  <div className="meter-request-prompt">
                    <Icon name="meter" size={30} />
                    <p>Link your home to a provisioned smart meter.</p>
                  </div>
                  <label>
                    Provisioned meter number
                    <input
                      required
                      value={meterNumber}
                      onChange={(e) => setMeterNumber(e.target.value)}
                      placeholder="e.g. CT-0001001"
                    />
                  </label>
                  <button type="submit" disabled={busy}>
                    Request meter link
                  </button>
                </form>
              )
            )}
            {meterRequests.length > 0 && (
              <div className="meter-requests">
                <h3>Meter-link requests</h3>
                {meterRequests.map((item) => (
                  <article className="request-status-row" key={item.requestId}>
                    <div>
                      <Icon name={item.status === 'APPROVED' ? 'check' : 'clock'} size={16} />
                      <strong>{item.meterNumber}</strong>
                      <span
                        className={`status-badge ${item.status === 'APPROVED' ? 'status-active' : 'status-pending'}`}
                      >
                        {item.status}
                      </span>
                    </div>
                    {item.status === 'PENDING' && (
                      <p>
                        Your municipality is reviewing this request. Your meter will appear here
                        once approved.
                      </p>
                    )}
                    {item.reviewNote && <p>Municipal review: {item.reviewNote}</p>}
                  </article>
                ))}
                <button type="button" className="text-button" onClick={refresh}>
                  Refresh request status <Icon name="refresh" size={14} />
                </button>
              </div>
            )}
          </section>
          <section className="panel privacy-card">
            <Icon name="shield" size={23} />
            <div>
              <strong>A connection you control</strong>
              <p>
                Your usage and account details are only available to you and authorized municipal
                staff.
              </p>
            </div>
          </section>
          <button className="logout-button full-width" disabled={busy} onClick={onLogout}>
            <Icon name="logout" size={16} /> Sign out
          </button>
        </div>
      </div>
    </div>
  )
}
