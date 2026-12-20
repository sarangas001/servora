import { Link, useParams } from 'react-router-dom'
import { motion } from 'motion/react'
import { ArrowLeft, Clock, GitBranch, Lock, Mail, MapPin, Phone, Sparkles, Store } from 'lucide-react'
import * as api from '../api'
import { branchesOfBusiness } from '../api/discovery'
import { useAuth } from '../auth/AuthContext'
import { Button, Empty, ErrorState, Monogram, Page, Skeleton, StatusBadge } from '../components/ui'
import { stagger } from '../lib/motion'
import { duration, isActive, money } from '../lib/format'
import { useAsync } from '../lib/useAsync'

export default function BusinessPage() {
  const { id } = useParams()
  const { isAuthed } = useAuth()

  const biz = useAsync(() => api.business.get(id), [id])
  const services = useAsync(async () => (await api.business.services(id, { size: 100 }))?.content ?? [], [id])
  const branches = useAsync(() => (isAuthed ? branchesOfBusiness(id) : Promise.resolve(null)), [id, isAuthed])

  if (biz.loading) {
    return (
      <div className="container biz-page">
        <Skeleton w={96} h={96} r={30} />
        <Skeleton w="50%" h={64} style={{ marginTop: 28 }} />
        <Skeleton w="70%" h={18} style={{ marginTop: 18 }} />
      </div>
    )
  }

  if (biz.error) {
    return (
      <div className="container biz-page">
        <ErrorState
          title={biz.error.status >= 500 || biz.error.status === 404 ? "We couldn't find that business" : undefined}
          error={biz.error}
          onRetry={biz.reload}
        />
      </div>
    )
  }

  const b = biz.data
  const open = isActive(b.status)
  const bookTo = `/book/${id}`

  return (
    <Page className="container biz-page">
      <Link to="/explore" className="back-link">
        <ArrowLeft /> All businesses
      </Link>

      <header className="biz-hero">
        <div className="biz-hero__id">
          <Monogram name={b.name} size={96} />
          <div>
            <StatusBadge status={b.status} activeLabel="Taking bookings" inactiveLabel="Not taking bookings" />
            <h1 className="h1 biz-hero__name">{b.name}</h1>
          </div>
        </div>
        {b.description && <p className="lead biz-hero__desc">{b.description}</p>}

        <div className="biz-hero__contact">
          {b.address && (
            <span>
              <MapPin aria-hidden /> {b.address}
            </span>
          )}
          {b.phoneNumber && (
            <a href={`tel:${b.phoneNumber}`}>
              <Phone aria-hidden /> {b.phoneNumber}
            </a>
          )}
          {b.email && (
            <a href={`mailto:${b.email}`}>
              <Mail aria-hidden /> {b.email}
            </a>
          )}
        </div>
      </header>

      <div className="biz-layout">
        <div className="biz-layout__main">
          {/* Services */}
          <section className="biz-section">
            <div className="biz-section__head">
              <h2 className="h2">Services</h2>
              {services.data?.length ? <span className="label">{services.data.length} on the menu</span> : null}
            </div>
            {services.loading ? (
              <div className="menu">
                {[0, 1, 2].map((i) => (
                  <div key={i} className="menu__row">
                    <Skeleton w="40%" h={18} />
                    <Skeleton w={80} h={18} />
                  </div>
                ))}
              </div>
            ) : services.error || !services.data?.length ? (
              <Empty icon={Sparkles} title="Menu coming soon">
                {services.error
                  ? "The service menu couldn't be loaded right now. Each branch shows its own services when you book."
                  : "This business hasn't published services yet. Each branch shows its own services when you book."}
              </Empty>
            ) : (
              <motion.ul className="menu" variants={stagger.container} initial="hidden" animate="show">
                {services.data.map((s, i) => (
                  <motion.li key={`${s.name}-${i}`} className="menu__row" variants={stagger.item}>
                    <div className="menu__main">
                      <span className="menu__name">{s.name}</span>
                      {s.description && <span className="menu__desc">{s.description}</span>}
                    </div>
                    <span className="menu__leader" aria-hidden />
                    <div className="menu__side">
                      <span className="mono menu__price">{money(s.price)}</span>
                      <span className="menu__dur">
                        <Clock aria-hidden /> {duration(s.duration)}
                      </span>
                    </div>
                  </motion.li>
                ))}
              </motion.ul>
            )}
          </section>

          {/* Branches */}
          <section className="biz-section">
            <div className="biz-section__head">
              <h2 className="h2">Branches</h2>
            </div>
            {!isAuthed ? (
              <div className="locked">
                <Lock aria-hidden />
                <div>
                  <strong>Sign in to see branches</strong>
                  <p className="muted">Branch locations and availability are shown to signed-in members.</p>
                </div>
                <Button to={`/login?next=/business/${id}`} variant="outline" size="sm">
                  Sign in
                </Button>
              </div>
            ) : branches.loading ? (
              <div className="branch-grid">
                {[0, 1].map((i) => (
                  <Skeleton key={i} h={120} r={20} />
                ))}
              </div>
            ) : branches.error ? (
              <ErrorState error={branches.error} onRetry={branches.reload} />
            ) : !branches.data?.length ? (
              <Empty icon={GitBranch} title="No branches listed">
                This business hasn't opened a branch on Servora yet.
              </Empty>
            ) : (
              <motion.div className="branch-grid" variants={stagger.container} initial="hidden" animate="show">
                {branches.data.map((br) => (
                  <motion.div key={br.id} variants={stagger.item}>
                    <Link to={`${bookTo}?branch=${br.id}`} className="branch-card">
                      <span className="branch-card__icon">
                        <Store aria-hidden />
                      </span>
                      <div>
                        <h3 className="branch-card__name">{br.name}</h3>
                        {br.address && <p className="muted">{br.address}</p>}
                        <p className="branch-card__meta">
                          {(br.serviceIds?.length ?? 0) === 1 ? '1 service' : `${br.serviceIds?.length ?? 0} services`}
                          {br.phoneNumber && ` · ${br.phoneNumber}`}
                        </p>
                      </div>
                      <span className="branch-card__cta">Book here →</span>
                    </Link>
                  </motion.div>
                ))}
              </motion.div>
            )}
          </section>
        </div>

        <aside className="biz-layout__aside">
          <div className="book-card">
            <p className="label">Appointments</p>
            <p className="book-card__title serif">
              {open ? (
                <>
                  Ready when
                  <br />
                  <em className="accent">you are.</em>
                </>
              ) : (
                'Bookings are paused'
              )}
            </p>
            <p className="muted book-card__text">
              {open
                ? 'Choose a branch, add services and pick a time. You get a pass with a reference straight away.'
                : "This business isn't taking new bookings right now. Check back soon."}
            </p>
            <Button to={bookTo} variant="accent" size="lg" block arrow disabled={!open} aria-disabled={!open}>
              Book an appointment
            </Button>
          </div>
        </aside>
      </div>
    </Page>
  )
}
