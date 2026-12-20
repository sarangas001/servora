import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { ShieldAlert } from 'lucide-react'
import { useAuth } from './AuthContext'
import { homeFor } from './roles'
import { Button, Empty } from '../components/ui'

const ROLE_NAMES = { CUSTOMER: 'customer', BUSINESS: 'business', ADMIN: 'admin', EMPLOYEE: 'staff' }

export function RequireAuth({ roles, children }) {
  const { isAuthed, role } = useAuth()
  const location = useLocation()

  if (!isAuthed) {
    const next = encodeURIComponent(location.pathname + location.search)
    return <Navigate to={`/login?next=${next}`} replace />
  }

  if (roles && !roles.includes(role)) {
    return (
      <div style={{ padding: 'var(--space-xl) 0' }}>
        <Empty
          icon={ShieldAlert}
          title="This space isn't for your account"
          action={
            <Button to={homeFor(role)} variant="outline" arrow>
              Go to my home
            </Button>
          }
        >
          It's for {roles.map((r) => ROLE_NAMES[r] ?? r.toLowerCase()).join(' or ')} accounts. You're signed in as a{' '}
          {ROLE_NAMES[role] ?? 'user'}.
        </Empty>
      </div>
    )
  }

  return children ?? <Outlet />
}

export function GuestOnly({ children }) {
  const { isAuthed, role } = useAuth()
  const location = useLocation()
  if (isAuthed) {
    const next = new URLSearchParams(location.search).get('next')
    return <Navigate to={next || homeFor(role)} replace />
  }
  return children
}
