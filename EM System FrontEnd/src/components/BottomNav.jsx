const TABS = [
  {
    id: 'home',
    label: 'Overview',
    path: 'M3 10.5 12 3l9 7.5M5.5 9.5V20h13V9.5',
  },
  {
    id: 'usage',
    label: 'Usage',
    path: 'M4 20V10M10 20V4M16 20v-7M22 20H2',
  },
  {
    id: 'alerts',
    label: 'Alerts',
    path: 'M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 0 1-3.4 0',
  },
  {
    id: 'account',
    label: 'Account',
    path: 'M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z',
  },
]

function BottomNav({ page, onNavigate }) {
  return (
    <nav className="bottom-nav" aria-label="Resident navigation">
      {TABS.map((tab) => (
        <button
          key={tab.id}
          type="button"
          className={`nav-tab${page === tab.id ? ' is-active' : ''}`}
          onClick={() => onNavigate(tab.id)}
          aria-current={page === tab.id ? 'page' : undefined}
        >
          <svg
            className="nav-icon"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="1.8"
            strokeLinecap="round"
            strokeLinejoin="round"
            aria-hidden="true"
          >
            <path d={tab.path} />
          </svg>
          <span className="nav-label">{tab.label}</span>
        </button>
      ))}
    </nav>
  )
}

export default BottomNav
