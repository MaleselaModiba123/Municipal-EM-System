import Home from '../pages/Home.jsx'
import Usage from '../pages/Usage.jsx'
import Alerts from '../pages/Alerts.jsx'
import Account from '../pages/Account.jsx'

export default function ResidentRoutes({ page, user, onNavigate, onUpdate, onLogout }) {
  const goHome = () => onNavigate('home')

  switch (page) {
    case 'usage':
      return <Usage onBack={goHome} />
    case 'alerts':
      return <Alerts onBack={goHome} />
    case 'account':
      return <Account user={user} onUpdate={onUpdate} onLogout={onLogout} />
    default:
      return <Home user={user} onNavigate={onNavigate} />
  }
}
