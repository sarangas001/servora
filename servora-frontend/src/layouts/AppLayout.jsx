import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { motion } from 'motion/react'
import {
  Building2,
  CalendarDays,
  Compass,
  LayoutGrid,
  LogOut,
  Settings,
  Shapes,
  Sparkles,
  UserRound,
} from 'lucide-react'
import { useAuth } from '../auth/AuthContext'
import { Avatar, Logo } from '../components/ui'
import { useToast } from '../components/Toast'

const NAV = {
  CUSTOMER: [
    { to: '/account/bookings', label: 'Bookings', icon: CalendarDays },
    { to: '/explore', label: 'Explore', icon: Compass },
    { to: '/account/profile', label: 'Profile', icon: UserRound },
    { to: '/account/settings', label: 'Settings', icon: Settings },
  ],
  BUSINESS: [
    { to: '/studio', label: 'Overview', icon: LayoutGrid, end: true },
    { to: '/studio/businesses', label: 'Businesses', icon: Building2 },
    { to: '/account/profile', label: 'Profile', icon: UserRound },
    { to: '/account/settings', label: 'Settings', icon: Settings },
  ],
  ADMIN: [
    { to: '/admin/services', label: 'Services', icon: Sparkles },
    { to: '/admin/categories', label: 'Categories', icon: Shapes },
    { to: '/account/profile', label: 'Profile', icon: UserRound },
    { to: '/account/settings', label: 'Settings', icon: Settings },
  ],
  DEFAULT: [
    { to: '/explore', label: 'Explore', icon: Compass },
    { to: '/account/profile', label: 'Profile', icon: UserRound },
    { to: '/account/settings', label: 'Settings', icon: Settings },
  ],
}

const ROLE_LABEL = { CUSTOMER: 'Customer', BUSINESS: 'Business owner', ADMIN: 'Platform admin', EMPLOYEE: 'Staff' }

export default function AppLayout() {
  const { role, profile, displayName, email, logout } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const items = NAV[role] ?? NAV.DEFAULT

  const signOut = async () => {
    await logout()
    toast.info('Signed out', 'See you soon.')
    navigate('/')
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="sidebar__brand">
          <Logo />
          {role === 'BUSINESS' && <span className="sidebar__tag">Studio</span>}
          {role === 'ADMIN' && <span className="sidebar__tag">Admin</span>}
        </div>

        <nav className="sidebar__nav" aria-label="Account">
          {items.map((it) => (
            <NavLink key={it.to} to={it.to} end={it.end} className="side-link">
              {({ isActive }) => (
                <>
                  {isActive && (
                    <motion.span
                      layoutId="side-active"
                      className="side-link__bg"
                      transition={{ type: 'spring', stiffness: 500, damping: 40 }}
                    />
                  )}
                  <it.icon aria-hidden />
                  <span>{it.label}</span>
                </>
              )}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar__me">
          <Avatar profile={profile} name={displayName} size={38} />
          <div className="sidebar__who">
            <strong>{displayName || email}</strong>
            <span>{ROLE_LABEL[role] ?? 'Member'}</span>
          </div>
          <button className="sidebar__out" onClick={signOut} aria-label="Sign out" title="Sign out">
            <LogOut />
          </button>
        </div>
      </aside>

      <header className="app-top">
        <Logo />
        <button className="app-top__me" onClick={signOut} aria-label="Sign out">
          <Avatar profile={profile} name={displayName} size={34} />
          <LogOut size={16} />
        </button>
      </header>

      <main className="app__main">
        <div className="app__inner">
          <Outlet />
        </div>
      </main>

      <nav className="tabbar" aria-label="Account">
        {items.slice(0, 5).map((it) => (
          <NavLink key={it.to} to={it.to} end={it.end} className="tabbar__link">
            <it.icon aria-hidden />
            <span>{it.label}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  )
}
