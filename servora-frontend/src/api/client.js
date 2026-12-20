import { API_URL } from '../lib/config'
import { decodeJwt, isExpired } from '../lib/jwt'

const TOKEN_KEY = 'servora.token'

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (t) => localStorage.setItem(TOKEN_KEY, t),
  clear: () => localStorage.removeItem(TOKEN_KEY),
}

let unauthorizedHandler = null
/** Called once when the server says the session is no longer valid. */
export function onUnauthorized(fn) {
  unauthorizedHandler = fn
}

export class ApiError extends Error {
  constructor(status, message, data) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.data = data
  }
}

const FALLBACK_MESSAGES = {
  0: "Can't reach the Servora server. Check that the backend is running.",
  400: 'Some details look wrong. Check them and try again.',
  401: 'Your session has expired. Sign in again.',
  403: "You don't have permission to do that.",
  404: "We couldn't find that.",
  500: 'Something went wrong on the server.',
  503: 'The server is busy right now. Try again in a moment.',
}

function buildUrl(path, params) {
  const url = `${API_URL}${path}`
  if (!params) return url
  const qs = new URLSearchParams()
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && v !== '') qs.append(k, String(v))
  })
  const s = qs.toString()
  return s ? `${url}?${s}` : url
}

/**
 * Thin fetch wrapper.
 * - Adds the bearer token unless `auth: false`.
 * - Parses JSON when it can, and otherwise returns text (login returns a bare token string).
 * - Throws ApiError with the server's `message` when there is one.
 */
export async function request(path, { method = 'GET', body, params, auth = true, form, signal } = {}) {
  const headers = {}
  let token = auth ? tokenStore.get() : null

  if (token && isExpired(decodeJwt(token))) {
    tokenStore.clear()
    unauthorizedHandler?.('Your session has expired. Sign in again.')
    token = null
  }
  if (token) headers.Authorization = `Bearer ${token}`

  let payload
  if (form) {
    payload = form
  } else if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }

  let res
  try {
    res = await fetch(buildUrl(path, params), { method, headers, body: payload, signal })
  } catch (err) {
    if (err?.name === 'AbortError') throw err
    throw new ApiError(0, FALLBACK_MESSAGES[0])
  }

  const text = await res.text()
  let data = null
  if (text) {
    try {
      data = JSON.parse(text)
    } catch {
      data = text
    }
  }

  if (!res.ok) {
    let message =
      (data && typeof data === 'object' && data.message) ||
      FALLBACK_MESSAGES[res.status] ||
      FALLBACK_MESSAGES[res.status >= 500 ? 500 : 400]

    // The backend answers 403 for missing credentials too; say so plainly.
    if (res.status === 403 && !token) message = 'Sign in to continue.'
    if (res.status === 401 && token) {
      tokenStore.clear()
      unauthorizedHandler?.(message)
    }
    throw new ApiError(res.status, message, data)
  }

  return data
}

export function errorMessage(err, fallback = 'Something went wrong.') {
  if (!err) return fallback
  if (err instanceof ApiError) return err.message
  return err.message || fallback
}
