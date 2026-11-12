import Admin from '../pages/Admin.jsx'
import MunicipalOverview from '../pages/municipal/Overview.jsx'
import MeterInventory from '../pages/municipal/MeterInventory.jsx'
import MeterDetail from '../pages/municipal/MeterDetail.jsx'
import Approvals from '../pages/municipal/Approvals.jsx'
import AuditHistory from '../pages/municipal/AuditHistory.jsx'

export default function MunicipalRoutes({ path, onNavigate }) {
  const route = path.split('?')[0]
  const meterId = /^\/municipal\/meters\/(\d+)$/.exec(route)?.[1]

  if (meterId) return <MeterDetail key={meterId} meterId={meterId} onNavigate={onNavigate} />

  switch (route) {
    case '/municipal/meters':
      return <MeterInventory key={path} onNavigate={onNavigate} />
    case '/municipal/approvals':
      return <Approvals />
    case '/municipal/audit':
      return <AuditHistory />
    case '/municipal/operations':
      return <Admin />
    default:
      return <MunicipalOverview onNavigate={onNavigate} />
  }
}
