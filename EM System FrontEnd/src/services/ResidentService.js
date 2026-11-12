import { request } from './api.js'

export const dashboardPath = (startDate, endDate) =>
  '/api/resident/dashboard' +
  (startDate && endDate ? `?${new URLSearchParams({ startDate, endDate })}` : '')
export const getDashboard = (startDate, endDate) => request(dashboardPath(startDate, endDate))
export const acknowledgeAlert = (id) =>
  request(`/api/resident/alerts/${id}/acknowledge`, { method: 'POST' })
export const updateProfile = (profile) =>
  request('/api/resident/profile', { method: 'PUT', body: profile })
export const claimMeter = (meterNumber) =>
  request('/api/resident/meter', { method: 'POST', body: { meterNumber } })
