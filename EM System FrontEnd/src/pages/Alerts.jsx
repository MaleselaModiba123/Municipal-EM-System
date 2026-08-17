function Alerts({ onBack }) {
  return (
    <div className="dashboard">
      <div className="dashboard-head">
        <button type="button" className="back-button" onClick={onBack}>
          ← Back
        </button>
        <h1>Alerts</h1>
      </div>

      {/* Alerts list area — empty until alerts are wired up */}
      <div className="panel">
        <h2>Recent Alerts</h2>
        <div className="alerts-placeholder">
          <p>You have no alerts at the moment.</p>
        </div>
      </div>
    </div>
  )
}

export default Alerts
