import { request, resetCsrf } from './api.js'

export async function login(userId, password) {
  const user = await request('/users/login', { method: 'POST', body: { userId, password } })
  resetCsrf()
  return user
}
export async function register(user, meterNumber) {
  const result = await request(`/users/register?${new URLSearchParams({ meterNumber })}`, {
    method: 'POST',
    body: user,
  })
  resetCsrf()
  return result
}
export const getZones = () => request('/zones/getAll')
export const getCurrentUser = () => request('/auth/me')
export async function logout() {
  await request('/auth/logout', { method: 'POST' })
  resetCsrf()
}
