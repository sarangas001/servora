import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { motion } from 'motion/react'
import { ArrowUpRight, Building2, Check, Plus, Shapes, Sparkles } from 'lucide-react'
import * as api from '../../api'
import { invalidate } from '../../api/discovery'
import { useAuth } from '../../auth/AuthContext'
import { BusinessForm } from '../../components/forms'
import { Button, Modal, Monogram, Page, Skeleton, StatusBadge } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import { greeting, isActive } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

function StatTile({ icon: Icon, label, value, sub, to, tone }) {
  return (
    <motion.div variants={stagger.item} className={`stat ${tone ? `stat--${tone}` : ''}`}>
      <Link to={to} className="stat__link">
        <span className="stat__icon">
          <Icon aria-hidden />
        </span>
        <span className="label stat__label">{label}</span>
        <span className="stat__value mono">{value ?? <Skeleton w={48} h={40} />}</span>
        {sub && <span className="stat__sub">{sub}</span>}
        <ArrowUpRight className="stat__go" aria-hidden />
      </Link>
    </motion.div>
  )
}

export default function Overview() {
  const { profile } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [creating, setCreating] = useState(false)

  const data = useAsync(async () => {
    const [mine, services, categories] = await Promise.allSettled([
      api.business.mine({ pageNo: 0, size: 50 }),
      api.service.all(),
      api.category.all(),
    ])
    return {
      businesses: mine.status === 'fulfilled' ? mine.value : null,
      services: services.status === 'fulfilled' ? services.value ?? [] : null,
      categories: categories.status === 'fulfilled' ? categories.value ?? [] : null,
    }
  }, [])

  const biz = data.data?.businesses?.content ?? []
  const totalBiz = data.data?.businesses?.totalElements
  const activeBiz = biz.filter((b) => isActive(b.status)).length
  const svcCount = data.data?.services?.length
  const catCount = data.data?.categories?.length

  const steps = [
    { done: (catCount ?? 0) > 0, label: 'Create a service category', to: '/studio/categories' },
    { done: (svcCount ?? 0) > 0, label: 'Add services with prices and durations', to: '/studio/services' },
    { done: (totalBiz ?? 0) > 0, label: 'Register your first business', action: () => setCreating(true) },
    { done: false, label: 'Open a branch and choose its services', to: biz[0] ? `/studio/businesses/${biz[0].id}` : '/studio/businesses' },
  ]
  const setupLeft = data.data && steps.slice(0, 3).some((s) => !s.done)

  const create = async (dto) => {
    await api.business.create(dto)
    invalidate('businesses')
    toast.success('Business created', dto.name)
    setCreating(false)
    data.reload()
  }

  const first = profile?.firstName

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Studio</p>
          <h1 className="page-head__title">
            {greeting()}
            {first ? (
              <>
                , <em>{first}</em>
              </>
            ) : (
              '.'
            )}
          </h1>
          <p className="page-head__sub">Here's how your businesses look today.</p>
        </div>
        <div className="page-head__actions">
          <Button variant="outline" icon={Sparkles} to="/studio/services">
            Services
          </Button>
          <Button variant="accent" icon={Plus} onClick={() => setCreating(true)}>
            New business
          </Button>
        </div>
      </header>

      <motion.div className="stats" variants={stagger.container} initial="hidden" animate="show">
        <StatTile
          icon={Building2}
          label="Businesses"
          value={data.loading ? null : totalBiz ?? '—'}
          sub={data.loading ? '' : `${activeBiz} taking bookings`}
          to="/studio/businesses"
          tone="ink"
        />
        <StatTile icon={Sparkles} label="Services in catalogue" value={data.loading ? null : svcCount ?? '—'} sub="Across all categories" to="/studio/services" />
        <StatTile icon={Shapes} label="Categories" value={data.loading ? null : catCount ?? '—'} sub="Group services together" to="/studio/categories" />
      </motion.div>

      <div className="overview">
        <section className="card card--pad">
          <div className="card__head">
            <div>
              <h2 className="card__title">Your businesses</h2>
              <p className="card__sub">Newest first</p>
            </div>
            <Link to="/studio/businesses" className="text-link">
              View all <ArrowUpRight size={15} />
            </Link>
          </div>
          {data.loading ? (
            <div style={{ display: 'grid', gap: 12 }}>
              {[0, 1, 2].map((i) => (
                <Skeleton key={i} h={64} r={14} />
              ))}
            </div>
          ) : biz.length === 0 ? (
            <div className="mini-empty">
              <p className="serif">No businesses yet.</p>
              <Button size="sm" variant="outline" icon={Plus} onClick={() => setCreating(true)}>
                Register one
              </Button>
            </div>
          ) : (
            <ul className="biz-list">
              {biz.slice(0, 5).map((b) => (
                <li key={b.id}>
                  <button type="button" className="biz-list__row" onClick={() => navigate(`/studio/businesses/${b.id}`)}>
                    <Monogram name={b.name} size={42} />
                    <span className="biz-list__name">
                      <strong>{b.name}</strong>
                      <span>{b.address || 'No address'}</span>
                    </span>
                    <StatusBadge status={b.status} activeLabel="Open" inactiveLabel="Paused" />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className={`card card--pad setup ${setupLeft ? '' : 'setup--done'}`}>
          <div className="card__head">
            <div>
              <h2 className="card__title">{setupLeft ? 'Getting set up' : 'Keep it fresh'}</h2>
              <p className="card__sub">{setupLeft ? 'Four steps to your first booking.' : 'Everything is in place. Some ideas:'}</p>
            </div>
          </div>
          <ol className="setup__list">
            {steps.map((s, i) => {
              const content = (
                <>
                  <span className={`setup__dot ${s.done ? 'is-done' : ''}`}>{s.done ? <Check aria-hidden /> : i + 1}</span>
                  <span className={s.done ? 'setup__label is-done' : 'setup__label'}>{s.label}</span>
                  <ArrowUpRight className="setup__go" aria-hidden />
                </>
              )
              return (
                <li key={s.label}>
                  {s.to ? (
                    <Link to={s.to} className="setup__row">
                      {content}
                    </Link>
                  ) : (
                    <button type="button" className="setup__row" onClick={s.action}>
                      {content}
                    </button>
                  )}
                </li>
              )
            })}
          </ol>
        </section>
      </div>

      <Modal open={creating} onClose={() => setCreating(false)} title="New business" description="You can change all of this later.">
        <BusinessForm onSubmit={create} onCancel={() => setCreating(false)} submitLabel="Create business" />
      </Modal>
    </Page>
  )
}
