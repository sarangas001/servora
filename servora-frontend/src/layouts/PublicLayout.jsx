import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { ArrowUpRight, Menu, X } from 'lucide-react'
import { useAuth } from '../auth/AuthContext'
import { homeFor } from '../auth/roles'
import { Avatar, Button, Logo, LogoMark } from '../components/ui'

export default function PublicLayout() {
  const { isAuthed, role, profile, displayName } = useAuth()
  const [scrolled, setScrolled] = useState(false)
  const [open, setOpen] = useState(false)
  const { pathname } = useLocation()

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 8)
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => setOpen(false), [pathname])

  return (
    <div className="public">
      <header className={`nav ${scrolled ? 'nav--scrolled' : ''}`}>
        <div className="container nav__inner">
          <Logo />
          <nav className="nav__links" aria-label="Main">
            <NavLink to="/explore" className="nav__link">
              Explore
            </NavLink>
            <Link to="/#how" className="nav__link">
              How it works
            </Link>
            <Link to="/#business" className="nav__link">
              For businesses
            </Link>
          </nav>
          <div className="nav__actions">
            {isAuthed ? (
              <Link to={homeFor(role)} className="nav__me">
                <Avatar profile={profile} name={displayName} size={32} />
                <span>{role === 'BUSINESS' ? 'Studio' : 'My account'}</span>
              </Link>
            ) : (
              <>
                <Link to="/login" className="nav__link nav__signin">
                  Sign in
                </Link>
                <Button to="/register" size="sm" variant="accent">
                  Get started
                </Button>
              </>
            )}
            <button className="nav__burger" onClick={() => setOpen((o) => !o)} aria-label="Menu" aria-expanded={open}>
              {open ? <X /> : <Menu />}
            </button>
          </div>
        </div>
        <AnimatePresence>
          {open && (
            <motion.nav
              className="nav__sheet"
              initial={{ opacity: 0, height: 0 }}
              animate={{ opacity: 1, height: 'auto' }}
              exit={{ opacity: 0, height: 0 }}
              transition={{ duration: 0.35, ease: [0.16, 1, 0.3, 1] }}
            >
              <div className="container nav__sheet-inner">
                <Link to="/explore">Explore</Link>
                <Link to="/#how">How it works</Link>
                <Link to="/#business">For businesses</Link>
                {isAuthed ? (
                  <Link to={homeFor(role)}>{role === 'BUSINESS' ? 'Studio' : 'My account'}</Link>
                ) : (
                  <>
                    <Link to="/login">Sign in</Link>
                    <Link to="/register">Create an account</Link>
                  </>
                )}
              </div>
            </motion.nav>
          )}
        </AnimatePresence>
      </header>

      <main className="public__main">
        <Outlet />
      </main>

      <footer className="footer">
        <div className="container">
          <div className="footer__top">
            <p className="footer__claim">
              One platform.
              <br />
              <em>Every service.</em>
            </p>
            <div className="footer__cols">
              <div>
                <span className="label">Customers</span>
                <Link to="/explore">Explore businesses</Link>
                <Link to="/register">Create an account</Link>
                <Link to="/account/bookings">My bookings</Link>
              </div>
              <div>
                <span className="label">Businesses</span>
                <Link to="/register?role=business">List your business</Link>
                <Link to="/studio">Open Studio</Link>
              </div>
            </div>
          </div>
          <div className="footer__bottom">
            <span className="footer__brand">
              <LogoMark size={22} /> Servora
            </span>
            <span className="muted">Smarter management for service businesses</span>
            <a href="#top" className="footer__top-link" onClick={() => window.scrollTo({ top: 0 })}>
              Back to top <ArrowUpRight size={14} />
            </a>
          </div>
        </div>
      </footer>
    </div>
  )
}
