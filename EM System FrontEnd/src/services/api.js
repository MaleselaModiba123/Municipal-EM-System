export const API_BASE_URL = import.meta.env?.VITE_API_BASE_URL || ''
let csrf

export class ApiError extends Error {
  constructor(message, status, fields = {}) {
    super(message)
    this.status = status
    this.fields = fields
  }
}

export async function request(path, options = {}) {
  const method = options.method || 'GET'
  const headers = { Accept: 'application/json', ...options.headers }
  if (options.body !== undefined) headers['Content-Type'] = 'application/json'
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    if (!csrf) csrf = await request('/auth/csrf')
    headers[csrf.headerName] = csrf.token
  }
  let response
  const controller = new AbortController()
  const timeout = setTimeout(() => controller.abort(), 15000)
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      signal: controller.signal,
      method,
      headers,
      credentials: 'include',
      body: options.body === undefined ? undefined : JSON.stringify(options.body),
    })
  } catch {
    throw new ApiError(
      controller.signal.aborted
        ? 'The server took too long to respond. Please try again.'
        : 'Could not reach the server. Check your connection and try again.',
      0,
    )
  } finally {
    clearTimeout(timeout)
  }
  const raw = await response.text()
  let body
  try {
    body = raw ? JSON.parse(raw) : null
  } catch {
    body = null
  }
  if (!response.ok) {
    if (response.status === 401 || response.status === 403) csrf = undefined
    if (response.status === 401 && path !== '/users/login') {
      globalThis.dispatchEvent?.(new Event('session-expired'))
    }
    throw new ApiError(
      body?.message ||
        (body && Object.values(body).join(' ')) ||
        'The request could not be completed.',
      response.status,
      body || {},
    )
  }
  return body
}

export function resetCsrf() {
  csrf = undefined
}
