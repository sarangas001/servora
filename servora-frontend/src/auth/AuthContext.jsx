import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import * as api from '../api'
import { onUnauthorized, tokenStore } from '../api/client'
import { decodeJwt, isExpired } from '../lib/jwt'
import { useToast } from '../components/Toast'

const AuthContext = createContext(null)

function readSession() {
  const token = tokenStore.get()
  if (!token) return null
  const claims = decodeJwt(token)
  if (!claims || isExpired(claims)) {
    tokenStore.clear()
    return null
  }
  return { token, claims }
}

export function AuthProvider({ children }) {
  const toast = useToast()
  const [session, setSession] = useState(readSession)
  const [profile, setProfile] = useState(null)

  const claims = session?.claims
  const userId = claims?.uid ?? null
  const role = claims?.role ?? null
  const email = claims?.sub ?? null

  const signOutLocal = useCallback(() => {
    tokenStore.clear()
    setSession(null)
    setProfile(null)
  }, [])

  // The server rejected the token: drop the session once and say why.
  useEffect(() => {
    onUnauthorized((message) => {
      setSession((s) => {
        if (s) toast.info('Signed out', message)
        return null
      })
      setProfile(null)
    })
    return () => onUnauthorized(null)
  }, [toast])

  // Sign out at the moment the token expires.
  useEffect(() => {
    if (!claims?.exp) return
    const ms = claims.exp * 1000 - Date.now()
    const t = window.setTimeout(() => {
      signOutLocal()
      toast.info('Session expired', 'Sign in again to continue.')
    }, Math.max(ms, 0))
    return () => window.clearTimeout(t)
  }, [claims?.exp, signOutLocal, toast])

  const refreshProfile = useCallback(async () => {
    if (!userId) return null
    try {
      const p = await api.users.get(userId)
      setProfile(p)
      return p
    } catch {
      return null
    }
  }, [userId])

  useEffect(() => {
    if (!userId) return
    let alive = true
    api.users
      .get(userId)
      .then((p) => alive && setProfile(p))
      .catch(() => {})
    return () => {
      alive = false
    }
  }, [userId])

  const login = useCallback(async (emailInput, password) => {
    const raw = await api.auth.login(emailInput.trim(), password)
    const token = typeof raw === 'string' ? raw.replace(/^"|"$/g, '').trim() : String(raw)
    const c = decodeJwt(token)
    if (!c) throw new Error('The server returned an unexpected sign-in response.')
    tokenStore.set(token)
    setSession({ token, claims: c })
    return c
  }, [])

  const register = useCallback(
    async (dto) => {
      await api.auth.register(dto)
      return login(dto.email, dto.password)
    },
    [login],
  )

  const logout = useCallback(async () => {
    try {
      await api.auth.logout()
    } catch {
      /* the token is dropped either way */
    }
    signOutLocal()
  }, [signOutLocal])

  const value = useMemo(
    () => ({
      isAuthed: !!session,
      userId,
      role,
      email,
      profile,
      setProfile,
      refreshProfile,
      login,
      register,
      logout,
      signOutLocal,
      displayName: profile ? [profile.firstName, profile.lastName].filter(Boolean).join(' ') || email : email,
    }),
    [session, userId, role, email, profile, refreshProfile, login, register, logout, signOutLocal],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside <AuthProvider>')
  return ctx
}
