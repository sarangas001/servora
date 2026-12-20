import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { motion } from 'motion/react'
import { ArrowLeft, Clock, ExternalLink, GitBranch, Info, Mail, MapPin, Pencil, Phone, Plus, Sparkles, Store } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { invalidate, servicesWithIds } from '../../api/discovery'
import { BranchForm, BusinessForm, ServicePicker } from '../../components/forms'
import { Button, Empty, ErrorState, Modal, Monogram, Page, Pagination, Skeleton, StatusBadge, Switch, Tabs } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import { duration, isActive, money } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

function BranchesTab({ businessId }) {
  const toast = useToast()
  const [page, setPage] = useState(0)
  const [editing, setEditing] = useState(null) // null | 'new' | branch
  const branches = useAsync(() => api.business.branches(businessId, { pageNo: page, size: 8 }), [businessId, page])
  const catalogue = useAsync(() => (editing ? servicesWithIds() : Promise.resolve(undefined)), [!!editing])

  const nameOf = (id) => catalogue.data?.find((s) => s.id === id)?.name

  const save = async (v) => {
    const dto = {
      name: v.name.trim(),
      address: v.address.trim(),
      phoneNumber: v.phoneNumber.trim(),
      businessId: Number(businessId),
      serviceIds: v.serviceIds,
    }
    if (editing === 'new') {
      await api.business.createBranch(dto)
      toast.success('Branch opened', dto.name)
    } else {
      await api.business.updateBranch({ ...dto, id: editing.id })
      toast.success('Branch updated', dto.name)
    }
    invalidate('branch')
    setEditing(null)
    branches.reload()
  }

  const list = branches.data?.content ?? []

  return (
    <>
      <div className="tab-head">
        <p className="muted">Each branch has its own address and its own service menu.</p>
        <Button variant="accent" size="sm" icon={Plus} onClick={() => setEditing('new')}>
          New branch
        </Button>
      </div>

      {branches.loading && !branches.data ? (
        <div className="branch-grid">
          {[0, 1].map((i) => (
            <Skeleton key={i} h={150} r={20} />
          ))}
        </div>
      ) : branches.error ? (
        <ErrorState error={branches.error} onRetry={branches.reload} />
      ) : list.length === 0 ? (
        <Empty
          icon={GitBranch}
          title="No branches yet"
          action={
            <Button variant="outline" icon={Plus} onClick={() => setEditing('new')}>
              Open a branch
            </Button>
          }
        >
          Customers book at a branch, so open at least one to start taking bookings.
        </Empty>
      ) : (
        <motion.div className="branch-grid" variants={stagger.container} initial="hidden" animate="show">
          {list.map((b) => (
            <motion.article key={b.id} variants={stagger.item} className="branch-card branch-card--own">
              <span className="branch-card__icon">
                <Store aria-hidden />
              </span>
              <div>
                <h3 className="branch-card__name">{b.name}</h3>
                <p className="muted">{b.address || 'No address'}</p>
                <p className="branch-card__meta">
                  {(b.serviceIds?.length ?? 0) === 1 ? '1 service' : `${b.serviceIds?.length ?? 0} services`}
                  {b.phoneNumber && ` · ${b.phoneNumber}`}
                </p>
              </div>
              <Button size="sm" variant="light" icon={Pencil} onClick={() => setEditing(b)}>
                Edit
              </Button>
            </motion.article>
          ))}
        </motion.div>
      )}

      <Pagination page={page} totalPages={branches.data?.totalPages} totalElements={branches.data?.totalElements} onChange={setPage} noun="branches" />

      <Modal
        open={!!editing}
        onClose={() => setEditing(null)}
        title={editing === 'new' ? 'New branch' : 'Edit branch'}
        description={
          editing && editing !== 'new' && editing.serviceIds?.length && catalogue.data
            ? `Currently offers ${editing.serviceIds.map(nameOf).filter(Boolean).join(', ') || `${editing.serviceIds.length} services`}.`
            : 'Choose which services customers can book here.'
        }
        wide
      >
        {editing && (
          <BranchForm
            key={editing === 'new' ? 'new' : editing.id}
            initial={editing === 'new' ? null : editing}
            services={catalogue.loading ? undefined : catalogue.data ?? []}
            onSubmit={save}
            onCancel={() => setEditing(null)}
            submitLabel={editing === 'new' ? 'Open branch' : 'Save branch'}
          />
        )}
        {catalogue.error && <p className="field__error">{errorMessage(catalogue.error)}</p>}
      </Modal>
    </>
  )
}

function ServicesTab({ businessId }) {
  const toast = useToast()
  const [adding, setAdding] = useState(false)
  const [picked, setPicked] = useState([])
  const [busy, setBusy] = useState(false)
  const menu = useAsync(async () => (await api.business.services(businessId, { size: 100 }))?.content ?? [], [businessId])
  const catalogue = useAsync(() => (adding ? servicesWithIds() : Promise.resolve([])), [adding])

  const menuNames = new Set((menu.data ?? []).map((s) => s.name))
  const already = (catalogue.data ?? []).filter((s) => menuNames.has(s.name)).map((s) => s.id)

  const attach = async () => {
    setBusy(true)
    try {
      const msg = await api.business.attachServices(businessId, picked)
      toast.success('Menu updated', typeof msg === 'string' ? msg : undefined)
      setAdding(false)
      setPicked([])
      menu.reload()
    } catch (err) {
      toast.error("Couldn't add services", errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <div className="tab-head">
        <p className="muted">The menu customers see on your public page.</p>
        <Button variant="accent" size="sm" icon={Plus} onClick={() => setAdding(true)}>
          Add services
        </Button>
      </div>

      {menu.loading ? (
        <div style={{ display: 'grid', gap: 10 }}>
          {[0, 1, 2].map((i) => (
            <Skeleton key={i} h={60} r={14} />
          ))}
        </div>
      ) : menu.error ? (
        <ErrorState error={menu.error} onRetry={menu.reload} />
      ) : !menu.data?.length ? (
        <Empty
          icon={Sparkles}
          title="The menu is empty"
          action={
            <Button variant="outline" icon={Plus} onClick={() => setAdding(true)}>
              Add from catalogue
            </Button>
          }
        >
          Add services from your catalogue to show them on this business's page.
        </Empty>
      ) : (
        <ul className="svc-table">
          {menu.data.map((s, i) => (
            <li key={`${s.name}-${i}`} className="svc-table__row">
              <span className="svc-table__name">
                <strong>{s.name}</strong>
                <span>{s.serviceCategory?.name ?? 'Uncategorised'}</span>
              </span>
              <span className="svc-table__dur">
                <Clock aria-hidden /> {duration(s.duration)}
              </span>
              <span className="mono svc-table__price">{money(s.price)}</span>
              <StatusBadge status={s.status} activeLabel="Available" inactiveLabel="Unavailable" />
            </li>
          ))}
        </ul>
      )}

      <Modal open={adding} onClose={() => setAdding(false)} title="Add services" description="Pick from your service catalogue." wide>
        {catalogue.loading ? (
          <p className="muted">Loading the catalogue…</p>
        ) : catalogue.error ? (
          <ErrorState error={catalogue.error} onRetry={catalogue.reload} />
        ) : (
          <div className="form-grid">
            <ServicePicker services={catalogue.data} value={picked} onChange={setPicked} disabledIds={already} />
            <div className="form-actions">
              <Button variant="ghost" onClick={() => setAdding(false)}>
                Cancel
              </Button>
              <Button variant="accent" loading={busy} disabled={!picked.length} onClick={attach}>
                Add {picked.length || ''} to menu
              </Button>
            </div>
          </div>
        )}
      </Modal>
    </>
  )
}

export default function BusinessManage() {
  const { id } = useParams()
  const toast = useToast()
  const [tab, setTab] = useState('branches')
  const [editing, setEditing] = useState(false)
  const [statusBusy, setStatusBusy] = useState(false)
  const biz = useAsync(() => api.business.get(id), [id])

  const save = async (dto) => {
    const updated = await api.business.update(id, dto)
    biz.setData(updated ?? { ...biz.data, ...dto })
    invalidate('businesses')
    toast.success('Details saved')
    setEditing(false)
  }

  const toggle = async () => {
    const next = isActive(biz.data.status) ? 'INACTIVE' : 'ACTIVE'
    setStatusBusy(true)
    try {
      await api.business.setStatus(id, next.toLowerCase())
      biz.setData((d) => ({ ...d, status: next }))
      invalidate('businesses')
      toast.success(next === 'ACTIVE' ? 'Taking bookings again' : 'Bookings paused')
    } catch (err) {
      toast.error("Couldn't change the status", errorMessage(err))
    } finally {
      setStatusBusy(false)
    }
  }

  if (biz.loading && !biz.data) {
    return (
      <div>
        <Skeleton w={72} h={72} r={22} />
        <Skeleton w="40%" h={48} style={{ marginTop: 20 }} />
      </div>
    )
  }
  if (biz.error) return <ErrorState error={biz.error} onRetry={biz.reload} />

  const b = biz.data

  return (
    <Page>
      <Link to="/studio/businesses" className="back-link">
        <ArrowLeft /> Businesses
      </Link>

      <header className="manage-head">
        <Monogram name={b.name} size={76} />
        <div className="manage-head__text">
          <h1 className="page-head__title">{b.name}</h1>
          <div className="manage-head__meta">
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
            {b.email && (
              <span>
                <Mail aria-hidden /> {b.email}
              </span>
            )}
          </div>
        </div>
        <div className="manage-head__actions">
          <label className="status-pill">
            <span>{isActive(b.status) ? 'Taking bookings' : 'Paused'}</span>
            <Switch checked={isActive(b.status)} onChange={toggle} disabled={statusBusy} label="Taking bookings" />
          </label>
          <Button variant="light" size="sm" icon={Pencil} onClick={() => setEditing(true)}>
            Edit
          </Button>
          <Button variant="ghost" size="sm" icon={ExternalLink} to={`/business/${id}`}>
            Public page
          </Button>
        </div>
      </header>

      <Tabs
        value={tab}
        onChange={setTab}
        tabs={[
          { value: 'branches', label: 'Branches', icon: GitBranch },
          { value: 'services', label: 'Service menu', icon: Sparkles },
          { value: 'details', label: 'Details', icon: Info },
        ]}
      />

      <div className="tab-body">
        {tab === 'branches' && <BranchesTab businessId={id} />}
        {tab === 'services' && <ServicesTab businessId={id} />}
        {tab === 'details' && (
          <div className="card card--pad">
            <div className="card__head">
              <div>
                <h2 className="card__title">Business details</h2>
                <p className="card__sub">Shown on your public page.</p>
              </div>
              <Button variant="light" size="sm" icon={Pencil} onClick={() => setEditing(true)}>
                Edit
              </Button>
            </div>
            <dl className="kv">
              {[
                ['Name', b.name],
                ['Description', b.description],
                ['Email', b.email],
                ['Phone', b.phoneNumber],
                ['Address', b.address],
                ['Status', <StatusBadge key="s" status={b.status} activeLabel="Taking bookings" inactiveLabel="Paused" />],
              ].map(([k, v]) => (
                <div className="kv__row" key={k}>
                  <dt className="kv__key">{k}</dt>
                  <dd className="kv__val" style={{ margin: 0 }}>
                    {v || <span className="muted">Not set</span>}
                  </dd>
                </div>
              ))}
            </dl>
          </div>
        )}
      </div>

      <Modal open={editing} onClose={() => setEditing(false)} title="Edit business">
        <BusinessForm initial={b} onSubmit={save} onCancel={() => setEditing(false)} />
      </Modal>
    </Page>
  )
}
