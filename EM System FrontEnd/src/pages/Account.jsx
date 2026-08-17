function Account({ user, onLogout }) {
  const handleSelectMeter = () => {
    // TODO: navigate to the meter selection page
    console.log('Select meter clicked')
  }

  return (
    <div className="dashboard">
      <div className="dashboard-head">
        <h1>Account</h1>
      </div>

      <div className="panel">
        <h2>Profile</h2>
        <dl className="detail-list">
          <div className="detail-row">
            <dt>Name</dt>
            <dd>{user?.name || '—'}</dd>
          </div>
          <div className="detail-row">
            <dt>User ID</dt>
            <dd>{user?.userId || '—'}</dd>
          </div>
          <div className="detail-row">
            <dt>Email</dt>
            <dd>{user?.email || '—'}</dd>
          </div>
          <div className="detail-row">
            <dt>Zone ID</dt>
            <dd>{user?.zoneId || '—'}</dd>
          </div>
        </dl>
      </div>

      <div className="panel">
        <h2>Settings</h2>
        <button type="button" className="action-button full-width" onClick={handleSelectMeter}>
          Select Meter
        </button>
        <button type="button" className="logout-button full-width" onClick={onLogout}>
          Logout
        </button>
      </div>

      <p className="app-attribution">
        City of Cape Town · Municipal Electricity Monitoring System
        <br />
        &copy; {new Date().getFullYear()} All rights reserved
      </p>
    </div>
  )
}

export default Account
