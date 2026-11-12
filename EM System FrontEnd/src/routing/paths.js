export const residentPaths = {
  home: '/resident',
  usage: '/resident/usage',
  alerts: '/resident/alerts',
  account: '/resident/account',
}
export const municipalPaths = {
  overview: '/municipal',
  meters: '/municipal/meters',
  approvals: '/municipal/approvals',
  operations: '/municipal/operations',
  audit: '/municipal/audit',
}
export const isMunicipalUser = (user) => user?.role === 'ADMIN'
export const landingPath = (user) => (isMunicipalUser(user) ? '/municipal' : '/resident')
export function permittedPath(user, path) {
  const pathname = path.split('?')[0].replace(/\/$/, '') || '/'
  if (!user) return pathname === '/register' ? '/register' : '/login'
  const allowed = isMunicipalUser(user)
    ? Object.values(municipalPaths)
    : Object.values(residentPaths)
  if (
    allowed.includes(pathname) ||
    (isMunicipalUser(user) && /^\/municipal\/meters\/\d+$/.test(pathname))
  )
    return pathname + (path.includes('?') ? path.slice(path.indexOf('?')) : '')
  return landingPath(user)
}
