import { useEffect } from 'react'
import Layout from './components/Layout.jsx'
import MunicipalLayout from './components/MunicipalLayout.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import MunicipalRoutes from './routing/MunicipalRoutes.jsx'
import ResidentRoutes from './routing/ResidentRoutes.jsx'
import useNavigation from './hooks/useNavigation.js'
import useSession from './hooks/useSession.js'
import { isMunicipalUser, permittedPath, residentPaths } from './routing/paths.js'

export default function App() {
  const { path, navigate } = useNavigation()
  const { user, setUser, loading, error, setError, signingOut, signIn, signOut } =
    useSession(navigate)

  useEffect(() => {
    if (loading) return
    const destination = permittedPath(user, path)
    if (destination !== path) navigate(destination, true)
  }, [loading, user, path, navigate])

  const notice = error && (
    <p className="form-error" role="alert">
      {error}
    </p>
  )
  if (loading)
    return (
      <Layout>
        {notice}
        <p role="status">Restoring your session…</p>
      </Layout>
    )

  if (!user) {
    return (
      <Layout>
        {notice}
        {path === '/register' ? (
          <Register onRegister={signIn} onSwitchToLogin={() => navigate('/login')} />
        ) : (
          <Login
            onLogin={signIn}
            onSwitchToRegister={() => {
              setError('')
              navigate('/register')
            }}
          />
        )}
      </Layout>
    )
  }

  if (isMunicipalUser(user)) {
    return (
      <MunicipalLayout
        path={path}
        user={user}
        onNavigate={navigate}
        onLogout={signOut}
        signingOut={signingOut}
      >
        {notice}
        <MunicipalRoutes path={permittedPath(user, path)} onNavigate={navigate} />
      </MunicipalLayout>
    )
  }

  const page =
    Object.entries(residentPaths).find(([, url]) => url === path.split('?')[0])?.[0] || 'home'
  const residentNavigate = (page) => navigate(residentPaths[page] || '/resident')

  return (
    <Layout page={page} onNavigate={residentNavigate} showNav>
      {notice}
      <ResidentRoutes
        page={page}
        user={user}
        onNavigate={residentNavigate}
        onUpdate={setUser}
        onLogout={signOut}
      />
    </Layout>
  )
}
