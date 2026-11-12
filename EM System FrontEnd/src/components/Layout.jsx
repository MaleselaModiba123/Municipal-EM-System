import BottomNav from './BottomNav.jsx'
import { Brand } from './energy/EnergyUI.jsx'
import Icon from './energy/Icon.jsx'

export default function Layout({ children, page, onNavigate, showNav }) {
  return (
    <div className={`app ${showNav ? 'resident-app' : 'auth-app'}`}>
      <header className="app-header">
        <div className="app-header-inner">
          <Brand />
          {showNav ? (
            <div className="resident-header-actions">
              <span className="portal-label">Resident portal</span>
              <button
                className="profile-button"
                aria-label="Open account"
                onClick={() => onNavigate('account')}
              >
                <Icon name="user" />
              </button>
            </div>
          ) : (
            <span className="secure-label">
              <Icon name="shield" size={16} /> Secure access
            </span>
          )}
        </div>
      </header>
      <main className={`app-main${showNav ? ' has-nav' : ''}`}>
        <div className="page-content">{children}</div>
      </main>
      {showNav && <BottomNav page={page} onNavigate={onNavigate} />}
    </div>
  )
}
