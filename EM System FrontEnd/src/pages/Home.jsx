function Home({ user, onNavigate }) {
  return (
    <div className="home">
      <div className="home-head">
        <h1>Welcome{user?.name ? `, ${user.name}` : ''}</h1>
        <p className="subtitle">Here is an overview of your electricity usage.</p>
      </div>

      <div className="summary-grid">
        {/* Usage insights summary */}
        <section className="summary-card">
          <div className="summary-card-head">
            <h2>Usage Insights</h2>
          </div>

          <div className="summary-stats">
            <div className="summary-stat">
              <span className="summary-stat-value">—</span>
              <span className="summary-stat-label">Total kWh</span>
            </div>
            <div className="summary-stat">
              <span className="summary-stat-value">—</span>
              <span className="summary-stat-label">Avg / Day</span>
            </div>
            <div className="summary-stat">
              <span className="summary-stat-value">—</span>
              <span className="summary-stat-label">Latest</span>
            </div>
          </div>

          <p className="summary-note">
            Track your consumption trends and see detailed graphs.
          </p>

          <button
            type="button"
            className="action-button"
            onClick={() => onNavigate('usage')}
          >
            View Full Usage
          </button>
        </section>

        {/* Alerts summary */}
        <section className="summary-card">
          <div className="summary-card-head">
            <h2>Alerts Summary</h2>
          </div>

          <div className="summary-stats">
            <div className="summary-stat">
              <span className="summary-stat-value">—</span>
              <span className="summary-stat-label">Active</span>
            </div>
            <div className="summary-stat">
              <span className="summary-stat-value">—</span>
              <span className="summary-stat-label">This Week</span>
            </div>
          </div>

          <p className="summary-note">
            Stay informed about unusual usage and account notifications.
          </p>

          <button
            type="button"
            className="action-button"
            onClick={() => onNavigate('alerts')}
          >
            View All Alerts
          </button>
        </section>
      </div>
    </div>
  )
}

export default Home
