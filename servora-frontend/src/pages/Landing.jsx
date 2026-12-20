import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { AnimatePresence, motion, useReducedMotion, useScroll, useTransform } from 'motion/react'
import { ArrowRight, ArrowUpRight, CalendarCheck2, GitBranch, MapPin, Search, Sparkles, Ticket as TicketIcon } from 'lucide-react'
import * as api from '../api'
import { publicBusinesses } from '../api/discovery'
import { Button, Monogram, Reveal, StatusBadge } from '../components/ui'
import { stagger } from '../lib/motion'
import Ticket from '../components/Ticket'
import { isoDate } from '../lib/format'
import { useAsync } from '../lib/useAsync'

const WORDS = ['haircut', 'massage', 'check-up', 'tune-up', 'facial', 'lesson']
const ease = [0.16, 1, 0.3, 1]
const inDays = (n) => isoDate(new Date(Date.now() + n * 86400000))
const DEMO_DATE = inDays(2)
const FALLBACK_KINDS = ['Salons', 'Spas', 'Clinics', 'Studios', 'Garages', 'Tutors', 'Barbers', 'Repairs']

function RotatingWord() {
  const [i, setI] = useState(0)
  const reduce = useReducedMotion()
  useEffect(() => {
    if (reduce) return
    const t = window.setInterval(() => setI((n) => (n + 1) % WORDS.length), 2200)
    return () => window.clearInterval(t)
  }, [reduce])
  return (
    <span className="rotator" aria-live="off">
      <span className="rotator__sizer" aria-hidden>
        check-up.
      </span>
      <AnimatePresence mode="popLayout" initial={false}>
        <motion.span
          key={WORDS[i]}
          className="rotator__word"
          initial={{ y: '100%', opacity: 0, rotateX: -60 }}
          animate={{ y: '0%', opacity: 1, rotateX: 0 }}
          exit={{ y: '-90%', opacity: 0, rotateX: 50 }}
          transition={{ duration: 0.75, ease }}
        >
          {WORDS[i]}.
        </motion.span>
      </AnimatePresence>
    </span>
  )
}

function Stat({ value, label, delay }) {
  return (
    <motion.div
      className="hero-stat"
      initial={{ opacity: 0, y: 16 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.8, ease, delay }}
    >
      <span className="hero-stat__value mono">{value ?? '—'}</span>
      <span className="hero-stat__label">{label}</span>
    </motion.div>
  )
}

export default function Landing() {
  const reduce = useReducedMotion()
  const { scrollY } = useScroll()
  const ticketY = useTransform(scrollY, [0, 600], [0, reduce ? 0 : -80])
  const ticketR = useTransform(scrollY, [0, 600], [-5, reduce ? -5 : 2])

  const stats = useAsync(async () => {
    const [b, s, c] = await Promise.allSettled([api.publicApi.businesses(), api.service.all(), api.category.all()])
    return {
      businesses: b.status === 'fulfilled' ? b.value?.length ?? 0 : null,
      services: s.status === 'fulfilled' ? s.value?.length ?? 0 : null,
      categories: c.status === 'fulfilled' ? c.value ?? [] : [],
    }
  }, [])

  const featured = useAsync(() => publicBusinesses(), [])
  const kinds = stats.data?.categories?.length ? stats.data.categories.map((c) => c.name) : FALLBACK_KINDS
  const marquee = [...kinds, ...kinds, ...kinds].slice(0, Math.max(12, kinds.length * 2))

  return (
    <div className="landing">
      {/* ── Hero ───────────────────────────────── */}
      <section className="hero">
        <div className="hero__mesh" aria-hidden />
        <div className="container hero__grid">
          <div className="hero__copy">
            <motion.p
              className="label hero__eyebrow"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.7, ease }}
            >
              <span className="dot" /> Booking for every kind of service
            </motion.p>

            <h1 className="display hero__title">
              <motion.span
                className="line"
                initial={{ y: '105%' }}
                animate={{ y: 0 }}
                transition={{ duration: 1.1, ease, delay: 0.05 }}
              >
                Book your
              </motion.span>
              <motion.span
                className="line"
                initial={{ y: '105%' }}
                animate={{ y: 0 }}
                transition={{ duration: 1.1, ease, delay: 0.14 }}
              >
                next <RotatingWord />
              </motion.span>
            </h1>

            <motion.p
              className="lead hero__lead"
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.9, ease, delay: 0.35 }}
            >
              Servora brings salons, studios, clinics and workshops into one calm place. Find a business, pick a branch
              and services, and walk out with a pass in under a minute.
            </motion.p>

            <motion.div
              className="hero__ctas"
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.9, ease, delay: 0.45 }}
            >
              <Button to="/explore" variant="accent" size="lg" icon={Search}>
                Explore businesses
              </Button>
              <Button to="/register?role=business" variant="outline" size="lg" arrow>
                List your business
              </Button>
            </motion.div>

            <div className="hero__stats">
              <Stat value={stats.data?.businesses} label="Businesses" delay={0.6} />
              <Stat value={stats.data?.services} label="Services" delay={0.68} />
              <Stat value={stats.data?.categories?.length} label="Categories" delay={0.76} />
            </div>
          </div>

          <div className="hero__visual" aria-hidden>
            <motion.div
              className="hero__ticket"
              style={{ y: ticketY, rotate: ticketR }}
              initial={{ opacity: 0, y: 80 }}
              animate={{ opacity: 1 }}
              transition={{ duration: 1.3, ease, delay: 0.3 }}
            >
              <Ticket
                demo
                booking={{
                  reference: 'BK 4C19E',
                  businessName: 'Maison Verde',
                  branchName: 'Kandy · Lake Road',
                  date: DEMO_DATE,
                  startTime: '15:00:00',
                  endTime: '16:30:00',
                  bookingItems: [
                    { id: 1, serviceName: 'Deep-tissue massage', price: 6800 },
                    { id: 2, serviceName: 'Herbal steam', price: 1900 },
                  ],
                }}
              />
            </motion.div>

            <motion.div
              className="float-card float-card--a"
              initial={{ opacity: 0, x: -30 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ duration: 1, ease, delay: 0.8 }}
            >
              <span className="float-card__icon">
                <CalendarCheck2 />
              </span>
              <div>
                <strong>Slot held</strong>
                <span>Thu · 3:00 pm</span>
              </div>
            </motion.div>

            <motion.div
              className="float-card float-card--b"
              initial={{ opacity: 0, x: 30 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ duration: 1, ease, delay: 1 }}
            >
              <span className="float-card__icon float-card__icon--ink">
                <MapPin />
              </span>
              <div>
                <strong>3 branches nearby</strong>
                <span>Choose the closest</span>
              </div>
            </motion.div>
          </div>
        </div>
      </section>

      {/* ── Category marquee ───────────────────── */}
      <section className="marquee" aria-label="Kinds of businesses">
        <div className="marquee__track">
          {[0, 1].map((dup) => (
            <div className="marquee__row" key={dup} aria-hidden={dup === 1}>
              {marquee.map((k, i) => (
                <span key={`${k}-${i}`} className="marquee__item">
                  {k}
                  <Sparkles aria-hidden />
                </span>
              ))}
            </div>
          ))}
        </div>
      </section>

      {/* ── How it works ───────────────────────── */}
      <section className="how container" id="how">
        <Reveal className="section-head">
          <p className="label">How it works</p>
          <h2 className="h1">
            Three steps.
            <br />
            <em className="accent">No phone tag.</em>
          </h2>
        </Reveal>

        <motion.ol
          className="how__steps"
          variants={stagger.container}
          initial="hidden"
          whileInView="show"
          viewport={{ once: true, margin: '-80px' }}
        >
          {[
            {
              icon: Search,
              title: 'Discover',
              text: 'Browse businesses by what they do, read what they offer and what it costs before you commit.',
            },
            {
              icon: GitBranch,
              title: 'Choose',
              text: 'Pick the branch that suits you, stack the services you want, and see the time it all takes.',
            },
            {
              icon: TicketIcon,
              title: 'Get your pass',
              text: 'Lock in a date and time. Your booking pass carries a reference you can reschedule or cancel from.',
            },
          ].map((s, i) => (
            <motion.li key={s.title} className="how__step" variants={stagger.item}>
              <span className="how__num serif">0{i + 1}</span>
              <span className="how__icon">
                <s.icon aria-hidden />
              </span>
              <h3 className="h3">{s.title}</h3>
              <p className="muted">{s.text}</p>
            </motion.li>
          ))}
        </motion.ol>
      </section>

      {/* ── Featured businesses ────────────────── */}
      <section className="featured container">
        <Reveal className="featured__head">
          <div>
            <p className="label">On Servora now</p>
            <h2 className="h2">Businesses taking bookings</h2>
          </div>
          <Link to="/explore" className="text-link">
            See all <ArrowRight size={16} />
          </Link>
        </Reveal>

        {featured.loading ? (
          <div className="bento">
            {[0, 1, 2, 3].map((i) => (
              <div key={i} className={`bento__cell skeleton ${i === 0 ? 'bento__cell--hero' : ''}`} />
            ))}
          </div>
        ) : featured.data?.length ? (
          <motion.div
            className="bento"
            variants={stagger.container}
            initial="hidden"
            whileInView="show"
            viewport={{ once: true, margin: '-60px' }}
          >
            {featured.data.slice(0, 5).map((b, i) => {
              const Comp = b.id != null ? Link : 'div'
              return (
                <motion.div key={`${b.name}-${i}`} variants={stagger.item} className={`bento__cell ${i === 0 ? 'bento__cell--hero' : ''}`}>
                  <Comp to={b.id != null ? `/business/${b.id}` : undefined} className="biz-tile">
                    <div className="biz-tile__top">
                      <Monogram name={b.name} size={i === 0 ? 72 : 52} />
                      <StatusBadge status={b.status} activeLabel="Open" inactiveLabel="Paused" />
                    </div>
                    <div className="biz-tile__body">
                      <h3 className={i === 0 ? 'h2' : 'h3'}>{b.name}</h3>
                      {b.description && <p className="muted biz-tile__desc">{b.description}</p>}
                    </div>
                    <div className="biz-tile__foot">
                      {b.address && (
                        <span className="biz-tile__addr">
                          <MapPin size={14} /> {b.address}
                        </span>
                      )}
                      {b.id != null && <ArrowUpRight className="biz-tile__go" />}
                    </div>
                  </Comp>
                </motion.div>
              )
            })}
          </motion.div>
        ) : (
          <div className="featured__empty">
            <p className="serif">The first businesses are setting up shop.</p>
            <Button to="/register?role=business" variant="outline" arrow>
              Be one of them
            </Button>
          </div>
        )}
      </section>

      {/* ── For businesses ─────────────────────── */}
      <section className="room" id="business">
        <div className="container room__grid">
          <Reveal className="room__copy">
            <p className="label room__label">Servora Studio</p>
            <h2 className="h1">
              Run every branch
              <br />
              from <em className="accent">one desk.</em>
            </h2>
            <p className="room__lead">
              Register your business, open branches, publish a service menu with prices and durations, and let customers
              book themselves in. Studio keeps it all in one place.
            </p>
            <ul className="room__list">
              <li>Multiple businesses under one owner account</li>
              <li>Branches with their own service menus</li>
              <li>Service categories, pricing and durations</li>
              <li>Switch anything on or off in one tap</li>
            </ul>
            <Button to="/register?role=business" variant="accent" size="lg" arrow>
              Open your Studio
            </Button>
          </Reveal>

          <Reveal className="room__visual" delay={0.15} aria-hidden>
            <div className="studio-mock">
              <div className="studio-mock__bar">
                <span />
                <span />
                <span />
              </div>
              <div className="studio-mock__body">
                <p className="studio-mock__hello serif">Good morning, Amaya</p>
                <div className="studio-mock__stats">
                  <div>
                    <span className="label">Businesses</span>
                    <strong className="mono">3</strong>
                  </div>
                  <div>
                    <span className="label">Branches</span>
                    <strong className="mono">7</strong>
                  </div>
                  <div className="studio-mock__accent">
                    <span className="label">Services</span>
                    <strong className="mono">24</strong>
                  </div>
                </div>
                {['Signature cut', 'Colour gloss', 'Beard sculpt'].map((s, i) => (
                  <div className="studio-mock__row" key={s}>
                    <span className="studio-mock__dot" style={{ '--h': [40, 150, 250][i] }} />
                    <span>{s}</span>
                    <span className="mono muted">{['45 min', '1h 30m', '30 min'][i]}</span>
                    <span className={`switch-mini ${i !== 2 ? 'on' : ''}`} />
                  </div>
                ))}
              </div>
            </div>
          </Reveal>
        </div>
      </section>

      {/* ── Closing CTA ────────────────────────── */}
      <section className="closing container">
        <Reveal>
          <h2 className="display closing__title">
            Your time,
            <br />
            <em className="accent">well booked.</em>
          </h2>
        </Reveal>
        <Reveal delay={0.1} className="closing__ctas">
          <Button to="/register" variant="accent" size="lg" arrow>
            Create a free account
          </Button>
          <Button to="/explore" variant="ghost" size="lg">
            Just browsing
          </Button>
        </Reveal>
      </section>
    </div>
  )
}
