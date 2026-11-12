import { useEffect, useState } from 'react'
import { getCurrentUser, logout } from '../services/UserService.js'
import { landingPath } from '../routing/paths.js'

export default function useSession(navigate) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [signingOut, setSigningOut] = useState(false)

  useEffect(() => {
    let active = true
    const handleSessionExpired = () => {
      setUser(null)
      navigate('/login', true)
      setError('Please sign in to continue.')
    }
    window.addEventListener('session-expired', handleSessionExpired)
    getCurrentUser()
      .then((result) => {
        if (active) {
          setUser(result)
          setError('')
        }
      })
      .catch((err) => {
        if (active) setError(err.status === 401 ? '' : err.message)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
      window.removeEventListener('session-expired', handleSessionExpired)
    }
  }, [navigate])

  const signIn = (result) => {
    setUser(result)
    setError('')
    navigate(landingPath(result), true)
  }

  const signOut = async () => {
    setSigningOut(true)
    try {
      await logout()
      setUser(null)
      navigate('/login', true)
      setError('')
    } catch (err) {
      setError(err.message)
    } finally {
      setSigningOut(false)
    }
  }

  return { user, setUser, loading, error, setError, signingOut, signIn, signOut }
}
