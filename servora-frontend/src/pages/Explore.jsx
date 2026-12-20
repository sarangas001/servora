import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { ArrowUpRight, Building2, Clock, Mail, MapPin, Phone, Search, SearchX, Sparkles } from 'lucide-react'
import * as api from '../api'
import { publicBusinesses } from '../api/discovery'
import { Empty, ErrorState, Monogram, Page, Segmented, Skeleton, StatusBadge } from '../components/ui'
import { stagger } from '../lib/motion'
import { duration, isActive, money } from '../lib/format'
import { useAsync } from '../lib/useAsync'

function BusinessCard({ b }) {
  const linked = b.id != null
  const Comp = linked ? Link : 'div'
  return (
    <motion.div variants={stagger.item} layout>
      <Comp to={linked ? `/business/${b.id}` : undefined} className={`biz-card ${linked ? '' : 'biz-card--static'}`}>
        <div className="biz-card__top">
          <Monogram name={b.name} size={52} />
          <StatusBadge status={b.status} activeLabel="Open" inactiveLabel="Paused" />
        </div>
        <h3 className="biz-card__name">{b.name}</h3>
        <p className="biz-card__desc">{b.description || 'No description yet.'}</p>
        <div className="biz-card__meta">
          {b.address && (
            <span>
              <MapPin aria-hidden /> {b.address}
            </span>
          )}
          {b.phoneNumber && (
            <span>
              <Phone aria-hidden /> {b.phoneNumber}
            </span>
          )}
          {!b.address && !b.phoneNumber && b.email && (
            <span>
              <Mail aria-hidden /> {b.email}
            </span>
          )}
        </div>
        {linked && (
          <span className="biz-card__go" aria-hidden>
            <ArrowUpRight />
          </span>
        )}
      </Comp>
    </motion.div>
  )
}

function ServiceCard({ s }) {
  return (
    <motion.div variants={stagger.item} layout className="svc-card">
      <div className="svc-card__head">
        <span className="badge badge--plain">{s.serviceCategory?.name ?? 'Uncategorised'}</span>
        <StatusBadge status={s.status} activeLabel="Available" inactiveLabel="Unavailable" />
      </div>
      <h3 className="svc-card__name">{s.name}</h3>
      {s.description && <p className="svc-card__desc">{s.description}</p>}
      <div className="svc-card__foot">
        <span className="mono svc-card__price">{money(s.price)}</span>
        <span className="svc-card__dur">
          <Clock aria-hidden /> {duration(s.duration)}
        </span>
      </div>
    </motion.div>
  )
}

const gridSkeleton = (
  <div className="card-grid">
    {Array.from({ length: 6 }).map((_, i) => (
      <div key={i} className="biz-card biz-card--static" style={{ minHeight: 230 }}>
        <Skeleton w={52} h={52} r={16} />
        <Skeleton w="60%" h={22} style={{ marginTop: 22 }} />
        <Skeleton w="90%" h={14} style={{ marginTop: 12 }} />
        <Skeleton w="70%" h={14} style={{ marginTop: 8 }} />
      </div>
    ))}
  </div>
)

export default function Explore() {
  const [tab, setTab] = useState('businesses')
  const [q, setQ] = useState('')
  const [onlyOpen, setOnlyOpen] = useState(false)
  const [cat, setCat] = useState('all')

  const businesses = useAsync(() => publicBusinesses(), [])
  const services = useAsync(() => api.service.all(), [])
  const categories = useAsync(() => api.category.all(), [])

  const needle = q.trim().toLowerCase()
  const match = (...fields) => !needle || fields.some((f) => String(f ?? '').toLowerCase().includes(needle))

  const bizList = useMemo(
    () =>
      (businesses.data ?? []).filter(
        (b) => match(b.name, b.description, b.address) && (!onlyOpen || isActive(b.status)),
      ),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [businesses.data, needle, onlyOpen],
  )

  const svcList = useMemo(
    () =>
      (services.data ?? []).filter(
        (s) =>
          match(s.name, s.description, s.serviceCategory?.name) &&
          (cat === 'all' || String(s.serviceCategory?.id) === cat) &&
          (!onlyOpen || isActive(s.status)),
      ),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [services.data, needle, cat, onlyOpen],
  )

  const counts = useMemo(() => {
    const m = {}
    for (const s of services.data ?? []) {
      const k = String(s.serviceCategory?.id ?? 'none')
      m[k] = (m[k] ?? 0) + 1
    }
    return m
  }, [services.data])

  const active = tab === 'businesses' ? businesses : services
  const list = tab === 'businesses' ? bizList : svcList

  return (
    <Page className="explore">
      <section className="explore__head container">
        <p className="label">Explore</p>
        <h1 className="h1 explore__title">
          Find the people who
          <br />
          <em className="accent">do it well.</em>
        </h1>

        <div className="explore__bar">
          <label className="search">
            <Search aria-hidden />
            <input
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder={tab === 'businesses' ? 'Search by name, area or what they do' : 'Search services'}
              aria-label="Search"
            />
            {q && (
              <button className="search__clear" onClick={() => setQ('')} aria-label="Clear search">
                Clear
              </button>
            )}
          </label>
          <Segmented
            label="What to show"
            value={tab}
            onChange={setTab}
            options={[
              { value: 'businesses', label: 'Businesses', icon: Building2 },
              { value: 'services', label: 'Services', icon: Sparkles },
            ]}
          />
        </div>

        <div className="explore__filters">
          <button className="chip" aria-pressed={onlyOpen} onClick={() => setOnlyOpen((v) => !v)}>
            {tab === 'businesses' ? 'Open now' : 'Available only'}
          </button>
          <AnimatePresence initial={false}>
            {tab === 'services' &&
              [{ id: 'all', name: 'All categories' }, ...(categories.data ?? [])].map((c) => (
                <motion.button
                  key={c.id}
                  className="chip"
                  aria-pressed={cat === String(c.id)}
                  onClick={() => setCat(String(c.id))}
                  initial={{ opacity: 0, scale: 0.9 }}
                  animate={{ opacity: 1, scale: 1 }}
                  exit={{ opacity: 0, scale: 0.9 }}
                >
                  {c.name}
                  {c.id !== 'all' && <span className="chip__count">{counts[String(c.id)] ?? 0}</span>}
                </motion.button>
              ))}
          </AnimatePresence>
        </div>
      </section>

      <section className="container explore__results">
        {!active.loading && !active.error && (
          <p className="label explore__count">
            {list.length} {tab === 'businesses' ? (list.length === 1 ? 'business' : 'businesses') : list.length === 1 ? 'service' : 'services'}
          </p>
        )}

        {active.loading ? (
          gridSkeleton
        ) : active.error ? (
          <ErrorState error={active.error} onRetry={active.reload} />
        ) : list.length === 0 ? (
          <Empty icon={SearchX} title={needle ? 'Nothing matches that' : 'Nothing here yet'}>
            {needle
              ? 'Try a shorter search, or clear the filters.'
              : tab === 'businesses'
                ? 'No businesses have joined yet. Check back soon.'
                : 'No services have been published yet.'}
          </Empty>
        ) : (
          <motion.div
            key={tab}
            className="card-grid"
            variants={stagger.container}
            initial="hidden"
            animate="show"
          >
            {tab === 'businesses'
              ? list.map((b, i) => <BusinessCard key={`${b.id ?? b.name}-${i}`} b={b} />)
              : list.map((s, i) => <ServiceCard key={`${s.id ?? s.name}-${i}`} s={s} />)}
          </motion.div>
        )}
      </section>
    </Page>
  )
}
