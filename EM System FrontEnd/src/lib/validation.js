// Shared client-side validation rules for the auth forms.

// User ID must be exactly 13 digits (South African ID number format).
export function validateUserId(userId) {
  if (!userId) return 'User ID is required.'
  if (!/^\d{13}$/.test(userId)) return 'User ID must be exactly 13 digits.'
  return ''
}

// Password must be at least 8 characters and contain a letter and a number.
export function validatePassword(password) {
  if (!password) return 'Password is required.'
  if (password.length < 8) return 'Password must be at least 8 characters.'
  if (!/[A-Za-z]/.test(password)) return 'Password must contain a letter.'
  if (!/\d/.test(password)) return 'Password must contain a number.'
  return ''
}

export function validateEmail(email) {
  if (!email) return 'Email is required.'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return 'Enter a valid email address.'
  return ''
}

// South African postal codes are four digits
export function validatePostalCode(postalCode) {
  if (!postalCode) return 'Postal code is required.'
  if (!/^\d{4}$/.test(postalCode)) return 'Postal code must be 4 digits.'
  return ''
}

export function validateRequired(value, label) {
  if (!value || !value.trim()) return `${label} is required.`
  return ''
}
