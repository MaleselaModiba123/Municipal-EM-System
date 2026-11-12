import { useEffect, useState } from 'react'
import PasswordInput from '../components/PasswordInput.jsx'
import * as api from '../services/UserService.js'
import {
  validateUserId,
  validatePassword,
  validateEmail,
  validateRequired,
  validatePostalCode,
} from '../lib/validation.js'

function Register({ onRegister, onSwitchToLogin }) {
  const [userId, setUserId] = useState('')
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [zoneId, setZoneId] = useState('')
  const [meterNumber, setMeterNumber] = useState('')

  // Address
  const [streetNumber, setStreetNumber] = useState('')
  const [streetName, setStreetName] = useState('')
  const [suburb, setSuburb] = useState('')
  const [city, setCity] = useState('')
  const [postalCode, setPostalCode] = useState('')

  const [zones, setZones] = useState([])
  const [zonesError, setZonesError] = useState('')
  const [errors, setErrors] = useState({})
  const [submitError, setSubmitError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  // Load the zones so the user can pick their area rather than type an ID
  useEffect(() => {
    api
      .getZones()
      .then(setZones)
      .catch(() => setZonesError('Could not load areas. Is the server running?'))
  }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSubmitError('')

    const nextErrors = {
      userId: validateUserId(userId),
      name: validateRequired(name, 'Name'),
      email: validateEmail(email),
      password: validatePassword(password),
      zoneId: validateRequired(zoneId, 'Area'),
      meterNumber: validateRequired(meterNumber, 'Meter number'),
      streetNumber: validateRequired(streetNumber, 'Street number'),
      streetName: validateRequired(streetName, 'Street name'),
      suburb: validateRequired(suburb, 'Suburb'),
      city: validateRequired(city, 'City'),
      postalCode: validatePostalCode(postalCode),
    }
    setErrors(nextErrors)

    if (Object.values(nextErrors).some(Boolean)) return

    setSubmitting(true)
    try {
      const user = await api.register(
        {
          userId,
          name,
          email,
          password,
          zoneId: Number(zoneId),
          address: { streetNumber, streetName, suburb, city, postalCode },
        },
        meterNumber.trim(),
      )
      onRegister(user)
    } catch (err) {
      setSubmitError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="auth-form" onSubmit={handleSubmit} noValidate>
      <h1>Get started</h1>
      <p className="subtitle">Create your resident account</p>
      <p className="field-hint">
        Your meter-link request will be reviewed by the municipality. You can sign in and track its
        status after registering.
      </p>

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

      <h2 className="form-section">Your address</h2>

      <label htmlFor="streetNumber">Street number</label>
      <input
        id="streetNumber"
        type="text"
        value={streetNumber}
        onChange={(e) => setStreetNumber(e.target.value)}
        aria-invalid={!!errors.streetNumber}
      />
      {errors.streetNumber && <span className="field-error">{errors.streetNumber}</span>}

      <label htmlFor="streetName">Street name</label>
      <input
        id="streetName"
        type="text"
        value={streetName}
        onChange={(e) => setStreetName(e.target.value)}
        aria-invalid={!!errors.streetName}
      />
      {errors.streetName && <span className="field-error">{errors.streetName}</span>}

      <label htmlFor="suburb">Suburb</label>
      <input
        id="suburb"
        type="text"
        value={suburb}
        onChange={(e) => setSuburb(e.target.value)}
        aria-invalid={!!errors.suburb}
      />
      {errors.suburb && <span className="field-error">{errors.suburb}</span>}

      <label htmlFor="city">City</label>
      <input
        id="city"
        type="text"
        value={city}
        onChange={(e) => setCity(e.target.value)}
        aria-invalid={!!errors.city}
      />
      {errors.city && <span className="field-error">{errors.city}</span>}

      <label htmlFor="postalCode">Postal code</label>
      <input
        id="postalCode"
        type="text"
        inputMode="numeric"
        maxLength={4}
        value={postalCode}
        onChange={(e) => setPostalCode(e.target.value.replace(/\D/g, ''))}
        aria-invalid={!!errors.postalCode}
      />
      {errors.postalCode && <span className="field-error">{errors.postalCode}</span>}

      <label htmlFor="zoneId">Municipal area</label>
      <select
        id="zoneId"
        value={zoneId}
        onChange={(e) => setZoneId(e.target.value)}
        aria-invalid={!!errors.zoneId}
      >
        <option value="">Select your area</option>
        {zones.map((zone) => (
          <option key={zone.zoneId} value={zone.zoneId}>
            {zone.area} ({zone.district})
          </option>
        ))}
      </select>
      {zonesError && <span className="field-error">{zonesError}</span>}
      {errors.zoneId && <span className="field-error">{errors.zoneId}</span>}

      <label htmlFor="meterNumber">Meter number</label>
      <input
        id="meterNumber"
        type="text"
        value={meterNumber}
        onChange={(e) => setMeterNumber(e.target.value.toUpperCase())}
        aria-invalid={!!errors.meterNumber}
      />
      <span className="field-hint">
        The number printed on your smart meter, e.g. CT-DEMO-002. Your municipality must provision
        it first.
      </span>
      {errors.meterNumber && <span className="field-error">{errors.meterNumber}</span>}

      <button type="submit" disabled={submitting}>
        {submitting ? 'Creating account…' : 'Register'}
      </button>

      {submitError && <p className="form-error">{submitError}</p>}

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
