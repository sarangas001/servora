import { useState } from 'react'
import { Link } from 'react-router-dom'
import { motion } from 'motion/react'
import { ArrowUpRight, Building2, MapPin, Plus } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { invalidate } from '../../api/discovery'
import { BusinessForm } from '../../components/forms'
import { Button, Empty, ErrorState, Modal, Monogram, Page, Pagination, Segmented, Skeleton, Switch } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import { date, isActive } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

const PAGE_SIZE = 9

export default function Businesses() {
  const toast = useToast()
  const [page, setPage] = useState(0)
  const [sort, setSort] = useState('desc')
  const [creating, setCreating] = useState(false)
  const [pending, setPending] = useState(null)

  const res = useAsync(() => api.business.mine({ sort, pageNo: page, size: PAGE_SIZE }), [sort, page])

  const create = async (dto) => {
    await api.business.create(dto)
    invalidate('businesses')
    toast.success('Business created', dto.name)
    setCreating(false)
    setPage(0)
    res.reload()
  }

  const toggle = async (b) => {
    const next = isActive(b.status) ? 'INACTIVE' : 'ACTIVE'
    setPending(b.id)
    res.setData((d) => ({ ...d, content: d.content.map((x) => (x.id === b.id ? { ...x, status: next } : x)) }))
    try {
      await api.business.setStatus(b.id, next.toLowerCase())
      invalidate('businesses')
      toast.success(next === 'ACTIVE' ? 'Taking bookings again' : 'Bookings paused', b.name)
    } catch (err) {
      res.setData((d) => ({ ...d, content: d.content.map((x) => (x.id === b.id ? { ...x, status: b.status } : x)) }))
      toast.error("Couldn't change the status", errorMessage(err))
    } finally {
      setPending(null)
    }
  }

  const list = res.data?.content ?? []

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Studio · Businesses</p>
          <h1 className="page-head__title">
            Your <em>businesses</em>
          </h1>
          <p className="page-head__sub">Open one to manage its branches and service menu.</p>
        </div>
        <div className="page-head__actions">
          <Segmented
            label="Sort"
            value={sort}
            onChange={(v) => {
              setSort(v)
              setPage(0)
            }}
            options={[
              { value: 'desc', label: 'Newest' },
              { value: 'asc', label: 'Oldest' },
            ]}
          />
          <Button variant="accent" icon={Plus} onClick={() => setCreating(true)}>
            New business
          </Button>
        </div>
      </header>

      {res.loading && !res.data ? (
        <div className="card-grid">
          {[0, 1, 2].map((i) => (
            <Skeleton key={i} h={220} r={20} />
          ))}
        </div>
      ) : res.error ? (
        <ErrorState error={res.error} onRetry={res.reload} />
      ) : list.length === 0 ? (
        <Empty
          icon={Building2}
          title="Register your first business"
          action={
            <Button variant="accent" icon={Plus} onClick={() => setCreating(true)}>
              New business
            </Button>
          }
        >
          A business holds your branches and service menu. Customers find it on Explore.
        </Empty>
      ) : (
        <motion.div key={`${sort}-${page}`} className="card-grid" variants={stagger.container} initial="hidden" animate="show">
          {list.map((b) => (
            <motion.article key={b.id} variants={stagger.item} className="own-biz">
              <div className="own-biz__top">
                <Monogram name={b.name} size={52} />
                <div className="own-biz__switch">
                  <span className="label">{isActive(b.status) ? 'Open' : 'Paused'}</span>
                  <Switch checked={isActive(b.status)} disabled={pending === b.id} onChange={() => toggle(b)} label={`Taking bookings: ${b.name}`} />
                </div>
              </div>
              <Link to={`/studio/businesses/${b.id}`} className="own-biz__body">
                <h3 className="own-biz__name">{b.name}</h3>
                <p className="own-biz__desc">{b.description || 'No description yet.'}</p>
              </Link>
              <div className="own-biz__foot">
                <span>
                  <MapPin aria-hidden /> {b.address || 'No address'}
                </span>
                {b.createdAt && <span className="mono">Since {date(b.createdAt, { month: 'short', year: 'numeric' })}</span>}
              </div>
              <Link to={`/studio/businesses/${b.id}`} className="own-biz__go" aria-label={`Manage ${b.name}`}>
                <ArrowUpRight />
              </Link>
            </motion.article>
          ))}
        </motion.div>
      )}

      <Pagination page={page} totalPages={res.data?.totalPages} totalElements={res.data?.totalElements} onChange={setPage} noun="businesses" />

      <Modal open={creating} onClose={() => setCreating(false)} title="New business" description="You can change all of this later.">
        <BusinessForm onSubmit={create} onCancel={() => setCreating(false)} submitLabel="Create business" />
      </Modal>
    </Page>
  )
}
