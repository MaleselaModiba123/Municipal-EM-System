import { useState } from 'react'
import PasswordInput from '../components/PasswordInput.jsx'
import { login } from '../services/UserService.js'
import { validateUserId, validatePassword } from '../lib/validation.js'

function Login({ onLogin, onSwitchToRegister }) {
  const [userId, setUserId] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [submitError, setSubmitError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSubmitError('')

    const nextErrors = {
      userId: validateUserId(userId),
      password: validatePassword(password),
    }
    setErrors(nextErrors)

    if (nextErrors.userId || nextErrors.password) return

    setSubmitting(true)
    try {
      const user = await login(userId, password)
      onLogin(user)
    } catch (err) {
      // The backend answers 401 for bad credentials
      setSubmitError(err.status === 401 ? 'Incorrect User ID or password.' : err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="auth-form" onSubmit={handleSubmit} noValidate>
      <h1>Welcome back</h1>
      <p className="subtitle">Sign in to your account</p>

      <label htmlFor="userId">User ID</label>
      <input
        id="userId"
        type="text"
        inputMode="numeric"
        maxLength={13}
        value={userId}
        onChange={(e) => setUserId(e.target.value.replace(/\D/g, ''))}
        aria-invalid={!!errors.userId}
      />
      {errors.userId && <span className="field-error">{errors.userId}</span>}

      <label htmlFor="password">Password</label>
      <PasswordInput
        id="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        aria-invalid={!!errors.password}
      />
      {errors.password && <span className="field-error">{errors.password}</span>}

      <button type="submit" disabled={submitting}>
        {submitting ? 'Signing in…' : 'Login'}
      </button>

      {submitError && <p className="form-error">{submitError}</p>}

      <p className="switch-link">
        Don&apos;t have an account?{' '}
        <button type="button" className="link-button" onClick={onSwitchToRegister}>
          Register
        </button>
      </p>
    </form>
  )
}

export default Login
