import { useState } from 'react'
import PasswordInput from '../components/PasswordInput.jsx'
import {
  validateUserId,
  validatePassword,
  validateEmail,
  validateRequired,
} from '../utils/validation.js'

function Register({ onRegister, onSwitchToLogin }) {
  const [userId, setUserId] = useState('')
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [zoneId, setZoneId] = useState('')
  const [errors, setErrors] = useState({})

  const handleSubmit = (e) => {
    e.preventDefault()

    const nextErrors = {
      userId: validateUserId(userId),
      name: validateRequired(name, 'Name'),
      email: validateEmail(email),
      password: validatePassword(password),
      zoneId: validateRequired(zoneId, 'Zone ID'),
    }
    setErrors(nextErrors)

    if (Object.values(nextErrors).some(Boolean)) return

    // TODO: call the backend register endpoint
    console.log('Register attempt:', { userId, name, email, password, zoneId })
    onRegister({ userId, name, email, zoneId })
  }

  return (
    <form className="auth-form" onSubmit={handleSubmit} noValidate>
      <h1>Get started</h1>
      <p className="subtitle">Create your account</p>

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

      <label htmlFor="name">Name</label>
      <input
        id="name"
        type="text"
        value={name}
        onChange={(e) => setName(e.target.value)}
        aria-invalid={!!errors.name}
      />
      {errors.name && <span className="field-error">{errors.name}</span>}

      <label htmlFor="email">Email</label>
      <input
        id="email"
        type="email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        aria-invalid={!!errors.email}
      />
      {errors.email && <span className="field-error">{errors.email}</span>}

      <label htmlFor="password">Password</label>
      <PasswordInput
        id="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        aria-invalid={!!errors.password}
      />
      {errors.password && <span className="field-error">{errors.password}</span>}

      <label htmlFor="zoneId">Zone ID</label>
      <input
        id="zoneId"
        type="text"
        inputMode="numeric"
        value={zoneId}
        onChange={(e) => setZoneId(e.target.value.replace(/\D/g, ''))}
        aria-invalid={!!errors.zoneId}
      />
      {errors.zoneId && <span className="field-error">{errors.zoneId}</span>}

      <button type="submit">Register</button>

      <p className="switch-link">
        Already have an account?{' '}
        <button type="button" className="link-button" onClick={onSwitchToLogin}>
          Login
        </button>
      </p>
    </form>
  )
}

export default Register
