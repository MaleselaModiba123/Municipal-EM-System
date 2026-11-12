import test from 'node:test'
import assert from 'node:assert/strict'
import { request, resetCsrf, ApiError } from '../src/services/api.js'
import { login, register, getZones, logout } from '../src/services/UserService.js'
const response = (status, body) => ({
  ok: status < 400,
  status,
  text: async () => (body === null ? '' : JSON.stringify(body)),
})

test('login obtains CSRF and uses credentialed session request with correct route', async () => {
  resetCsrf()
  const calls = []
  globalThis.fetch = async (url, options) => {
    calls.push({ url, options })
    return url === '/auth/csrf'
      ? response(200, { token: 'csrf-value', headerName: 'X-CSRF-TOKEN' })
      : response(200, { userId: '9001015800001' })
  }
  assert.equal((await login('9001015800001', 'Password123')).userId, '9001015800001')
  assert.deepEqual(
    calls.map((c) => c.url),
    ['/auth/csrf', '/users/login'],
  )
  assert.equal(calls[1].options.headers['X-CSRF-TOKEN'], 'csrf-value')
  assert.equal(calls[1].options.credentials, 'include')
  assert.deepEqual(JSON.parse(calls[1].options.body), {
    userId: '9001015800001',
    password: 'Password123',
  })
})
test('registration encodes meter and zones uses public route', async () => {
  resetCsrf()
  const urls = []
  globalThis.fetch = async (url) => {
    urls.push(url)
    return url === '/auth/csrf'
      ? response(200, { token: 'x', headerName: 'X-CSRF-TOKEN' })
      : response(200, {})
  }
  await register({ userId: '9001015800001' }, 'CT 001&2')
  await getZones()
  assert.ok(urls.includes('/users/register?meterNumber=CT+001%262'))
  assert.ok(urls.includes('/zones/getAll'))
})
test('HTTP and connectivity errors produce user-facing structured errors', async () => {
  globalThis.fetch = async () => response(409, { message: 'Meter already assigned.' })
  await assert.rejects(
    () => request('/meters'),
    (error) =>
      error instanceof ApiError &&
      error.status === 409 &&
      error.message === 'Meter already assigned.',
  )
  globalThis.fetch = async () => {
    throw new TypeError('network')
  }
  await assert.rejects(
    () => request('/meters'),
    (error) => error.status === 0 && /Could not reach/.test(error.message),
  )
})
test('logout sends a protected POST and accepts an empty response', async () => {
  resetCsrf()
  const calls = []
  globalThis.fetch = async (url, options) => {
    calls.push({ url, options })
    return url === '/auth/csrf'
      ? response(200, { token: 'x', headerName: 'X-CSRF-TOKEN' })
      : response(200, null)
  }
  await logout()
  assert.equal(calls.at(-1).url, '/auth/logout')
  assert.equal(calls.at(-1).options.method, 'POST')
})
