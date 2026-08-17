import { useState } from 'react'
import Layout from './components/Layout.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Home from './pages/Home.jsx'
import Usage from './pages/Usage.jsx'
import Alerts from './pages/Alerts.jsx'
import Account from './pages/Account.jsx'

// Pages that are reachable from the bottom tab bar
const TAB_PAGES = ['home', 'usage', 'alerts', 'account']

function App() {
  const [page, setPage] = useState('login')
  const [user, setUser] = useState(null)

  const handleLogin = (user) => {
    setUser(user)
    setPage('home')
  }

  const handleLogout = () => {
    setUser(null)
    setPage('login')
  }

  let content
  if (page === 'home') {
    content = <Home user={user} onNavigate={setPage} />
  } else if (page === 'usage') {
    content = <Usage onBack={() => setPage('home')} />
  } else if (page === 'alerts') {
    content = <Alerts onBack={() => setPage('home')} />
  } else if (page === 'account') {
    content = <Account user={user} onLogout={handleLogout} />
  } else if (page === 'register') {
    content = (
      <Register
        onRegister={handleLogin}
        onSwitchToLogin={() => setPage('login')}
      />
    )
  } else {
    content = (
      <Login
        onLogin={handleLogin}
        onSwitchToRegister={() => setPage('register')}
      />
    )
  }

  return (
    <Layout page={page} onNavigate={setPage} showNav={TAB_PAGES.includes(page)}>
      {content}
    </Layout>
  )
}

export default App
