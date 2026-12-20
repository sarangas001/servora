/** Reads a JWT's payload without verifying it (the server does that). */
export function decodeJwt(token) {
  try {
    const part = token.split('.')[1]
    const json = atob(part.replace(/-/g, '+').replace(/_/g, '/').padEnd(Math.ceil(part.length / 4) * 4, '='))
    return JSON.parse(decodeURIComponent(escape(json)))
  } catch {
    return null
  }
}

/** True when the token has an exp claim in the past (with a small safety margin). */
export function isExpired(claims, skewSeconds = 10) {
  if (!claims?.exp) return false
  return claims.exp * 1000 - skewSeconds * 1000 <= Date.now()
}
