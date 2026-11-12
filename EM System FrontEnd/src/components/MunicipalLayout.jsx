import { municipalPaths } from '../routing/paths.js'
import { Brand } from './energy/EnergyUI.jsx'
import Icon from './energy/Icon.jsx'
const labels = {
  overview: 'Overview',
  meters: 'Meter inventory',
  approvals: 'Approvals',
  operations: 'Operations',
  audit: 'Audit history',
}
const icons = {
  overview: 'grid',
  meters: 'meter',
  approvals: 'shield',
  operations: 'settings',
  audit: 'list',
}
export default function MunicipalLayout({
  children,
  path,
  onNavigate,
  user,
  onLogout,
  signingOut,
}) {
  const pathname = path.split('?')[0]
  const selected =
    Object.entries(municipalPaths).find(
      ([key, url]) => key !== 'overview' && pathname.startsWith(url),
    )?.[0] || 'overview'
  return (
    <div className="municipal-shell">
      <header className="municipal-header">
        <Brand municipal />
        <div className="staff-session">
          <span className="staff-identity">
            <strong>{user.name}</strong>
            <small>Administrator</small>
          </span>
          <button
            className="staff-logout"
            disabled={signingOut}
            onClick={onLogout}
            aria-label={signingOut ? 'Signing out' : 'Sign out'}
          >
            <Icon name="logout" size={18} />
            <span>{signingOut ? 'Signing out…' : 'Sign out'}</span>
          </button>
        </div>
      </header>
      <aside className="municipal-sidebar">
        <p className="sidebar-label">Workspace</p>
        <nav aria-label="Municipal navigation">
          {Object.entries(municipalPaths).map(([key, url]) => (
            <a
              key={key}
              href={url}
              aria-current={selected === key ? 'page' : undefined}
              onClick={(event) => {
                if (
                  event.button === 0 &&
                  !event.metaKey &&
                  !event.ctrlKey &&
                  !event.shiftKey &&
                  !event.altKey
                ) {
                  event.preventDefault()
                  onNavigate(url)
                }
              }}
            >
              <Icon name={icons[key]} size={19} />
              <span>{labels[key]}</span>
            </a>
          ))}
        </nav>
        <p className="sidebar-note">City of Cape Town</p>
      </aside>
      <main className="municipal-content">{children}</main>
    </div>
  )
}
