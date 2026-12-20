import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { motion } from 'motion/react'
import { Clock, Pencil, Plus, Search, Shapes, Sparkles } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { invalidate, servicesWithIds } from '../../api/discovery'
import { ServiceForm } from '../../components/forms'
import { Button, Empty, ErrorState, Modal, Page, Skeleton, Switch } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import { duration, isActive, money } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

export default function Services() {
  const toast = useToast()
  const [q, setQ] = useState('')
  const [cat, setCat] = useState('all')
  const [editing, setEditing] = useState(null) // null | 'new' | service
  const [pending, setPending] = useState(null)

  const services = useAsync(() => servicesWithIds(), [])
  const categories = useAsync(() => api.category.all(), [])

  const list = useMemo(() => {
    const n = q.trim().toLowerCase()
    return (services.data ?? []).filter(
      (s) =>
        (!n || `${s.name} ${s.description ?? ''}`.toLowerCase().includes(n)) &&
        (cat === 'all' || String(s.serviceCategory?.id) === cat),
    )
  }, [services.data, q, cat])

  const refresh = () => {
    invalidate('services')
    services.reload()
  }

  const save = async (dto) => {
    if (editing === 'new') {
      await api.service.create(dto)
      toast.success('Service created', dto.name)
    } else {
      await api.service.update(editing.id, dto)
      toast.success('Service updated', dto.name)
    }
    setEditing(null)
    refresh()
  }

  const toggle = async (s) => {
    const next = isActive(s.status) ? 'INACTIVE' : 'ACTIVE'
    setPending(s.id)
    services.setData((d) => d.map((x) => (x.id === s.id ? { ...x, status: next } : x)))
    try {
      await api.service.setStatus(s.id, next.toLowerCase())
      invalidate('services')
    } catch (err) {
      services.setData((d) => d.map((x) => (x.id === s.id ? { ...x, status: s.status } : x)))
      toast.error("Couldn't change availability", errorMessage(err))
    } finally {
      setPending(null)
    }
  }

  const noCategories = categories.data && categories.data.length === 0

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Studio · Services</p>
          <h1 className="page-head__title">
            Service <em>catalogue</em>
          </h1>
          <p className="page-head__sub">Everything you offer, with prices and durations. Add services to businesses and branches from here.</p>
        </div>
        <div className="page-head__actions">
          <Button variant="accent" icon={Plus} onClick={() => setEditing('new')} disabled={noCategories}>
            New service
          </Button>
        </div>
      </header>

      {noCategories && (
        <div className="alert alert--info" style={{ marginBottom: 20 }}>
          <Shapes aria-hidden />
          <span>
            Create a category first — every service belongs to one. <Link to="/studio/categories" className="text-link">Go to categories</Link>
          </span>
        </div>
      )}

      <div className="toolbar">
        <label className="search search--sm">
          <Search aria-hidden />
          <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search services" aria-label="Search services" />
        </label>
        <div className="toolbar__chips">
          {[{ id: 'all', name: 'All' }, ...(categories.data ?? [])].map((c) => (
            <button key={c.id} className="chip" aria-pressed={cat === String(c.id)} onClick={() => setCat(String(c.id))}>
              {c.name}
            </button>
          ))}
        </div>
      </div>

      {services.loading && !services.data ? (
        <div style={{ display: 'grid', gap: 10 }}>
          {[0, 1, 2, 3].map((i) => (
            <Skeleton key={i} h={68} r={14} />
          ))}
        </div>
      ) : services.error ? (
        <ErrorState error={services.error} onRetry={services.reload} />
      ) : list.length === 0 ? (
        <Empty
          icon={Sparkles}
          title={services.data?.length ? 'Nothing matches' : 'No services yet'}
          action={
            !services.data?.length &&
            !noCategories && (
              <Button variant="outline" icon={Plus} onClick={() => setEditing('new')}>
                Create a service
              </Button>
            )
          }
        >
          {services.data?.length ? 'Try a different search or category.' : 'Services are what customers book: a name, a price and how long it takes.'}
        </Empty>
      ) : (
        <motion.ul className="svc-table" variants={stagger.container} initial="hidden" animate="show">
          <li className="svc-table__row svc-table__row--head" aria-hidden>
            <span>Service</span>
            <span>Length</span>
            <span>Price</span>
            <span>Available</span>
            <span />
          </li>
          {list.map((s) => (
            <motion.li key={s.id} variants={stagger.item} className="svc-table__row svc-table__row--edit">
              <span className="svc-table__name">
                <strong>{s.name}</strong>
                <span>{s.serviceCategory?.name ?? 'Uncategorised'}</span>
              </span>
              <span className="svc-table__dur">
                <Clock aria-hidden /> {duration(s.duration)}
              </span>
              <span className="mono svc-table__price">{money(s.price)}</span>
              <span>
                <Switch checked={isActive(s.status)} disabled={pending === s.id} onChange={() => toggle(s)} label={`Available: ${s.name}`} />
              </span>
              <Button size="sm" variant="ghost" icon={Pencil} onClick={() => setEditing(s)} aria-label={`Edit ${s.name}`} />
            </motion.li>
          ))}
        </motion.ul>
      )}

      <Modal
        open={!!editing}
        onClose={() => setEditing(null)}
        title={editing === 'new' ? 'New service' : 'Edit service'}
        description={editing === 'new' ? 'Customers see the name, price and length.' : undefined}
      >
        {editing && (
          <ServiceForm
            key={editing === 'new' ? 'new' : editing.id}
            initial={editing === 'new' ? null : editing}
            categories={categories.data ?? []}
            onSubmit={save}
            onCancel={() => setEditing(null)}
            submitLabel={editing === 'new' ? 'Create service' : 'Save service'}
          />
        )}
      </Modal>
    </Page>
  )
}
