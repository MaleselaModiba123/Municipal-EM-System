function Usage({ onBack }) {
  return (
    <div className="dashboard">
      <div className="dashboard-head">
        <button type="button" className="back-button" onClick={onBack}>
          ← Back
        </button>
        <h1>Electricity Usage</h1>
      </div>
      <div className="stat-grid">
        <div className="stat-card">
          <span className="stat-label">Total Usage</span>
          <span className="stat-value">—</span>
          <span className="stat-unit">kWh</span>
        </div>
        <div className="stat-card">
          <span className="stat-label">Average Daily</span>
          <span className="stat-value">—</span>
          <span className="stat-unit">kWh</span>
        </div>
        <div className="stat-card">
          <span className="stat-label">Latest Reading</span>
          <span className="stat-value">—</span>
          <span className="stat-unit">kWh</span>
        </div>
      </div>

      <div className="panel">
        <h2>Usage Over Time</h2>
        <div className="chart-placeholder">
          <p>Graph will appear here once usage data is available.</p>
        </div>
      </div>
    </div>
  )
}

export default Usage
