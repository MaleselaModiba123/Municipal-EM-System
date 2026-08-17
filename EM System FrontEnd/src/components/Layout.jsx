import BottomNav from './BottomNav.jsx'

function Layout({ children, page, onNavigate, showNav }) {
  return (
    <div className="app">
      <header className="app-header">
        <span className="brand">Cape Town Smart Electricity</span>
      </header>

      <main className={`app-main${showNav ? ' has-nav' : ''}`}>{children}</main>

      {showNav && <BottomNav page={page} onNavigate={onNavigate} />}
    </div>
  )
}

export default Layout
