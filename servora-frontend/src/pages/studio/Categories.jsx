import { useMemo, useState } from 'react'
import { motion } from 'motion/react'
import { Pencil, Plus, Shapes, Trash2 } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { invalidate } from '../../api/discovery'
import { CategoryForm } from '../../components/forms'
import { Button, ConfirmDialog, Empty, ErrorState, Modal, Page, Skeleton } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import { hueFor } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

export default function Categories() {
  const toast = useToast()
  const [editing, setEditing] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const [busy, setBusy] = useState(false)

  const categories = useAsync(() => api.category.all(), [])
  const services = useAsync(() => api.service.all(), [])

  const counts = useMemo(() => {
    const m = {}
    for (const s of services.data ?? []) {
      const k = s.serviceCategory?.id
      if (k != null) m[k] = (m[k] ?? 0) + 1
    }
    return m
  }, [services.data])

  const save = async (dto) => {
    if (editing === 'new') {
      await api.category.create({ name: dto.name.trim(), description: dto.description.trim() })
      toast.success('Category created', dto.name)
    } else {
      await api.category.update({ id: editing.id, name: dto.name.trim(), description: dto.description.trim() })
      toast.success('Category updated', dto.name)
    }
    setEditing(null)
    invalidate('services')
    categories.reload()
  }

  const remove = async () => {
    setBusy(true)
    try {
      await api.category.remove(deleting.id)
      toast.success('Category deleted', deleting.name)
      categories.setData((d) => d.filter((c) => c.id !== deleting.id))
      setDeleting(null)
    } catch (err) {
      toast.error("Couldn't delete it", counts[deleting.id] ? 'Services still use this category. Move them first.' : errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  const list = categories.data ?? []

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Studio · Categories</p>
          <h1 className="page-head__title">
            Service <em>categories</em>
          </h1>
          <p className="page-head__sub">Categories group your services and help customers filter on Explore.</p>
        </div>
        <div className="page-head__actions">
          <Button variant="accent" icon={Plus} onClick={() => setEditing('new')}>
            New category
          </Button>
        </div>
      </header>

      {categories.loading && !categories.data ? (
        <div className="cat-grid">
          {[0, 1, 2, 3].map((i) => (
            <Skeleton key={i} h={160} r={20} />
          ))}
        </div>
      ) : categories.error ? (
        <ErrorState error={categories.error} onRetry={categories.reload} />
      ) : list.length === 0 ? (
        <Empty
          icon={Shapes}
          title="No categories yet"
          action={
            <Button variant="outline" icon={Plus} onClick={() => setEditing('new')}>
              Create the first
            </Button>
          }
        >
          Start broad — Hair, Skin, Wellness — and add more as your menu grows.
        </Empty>
      ) : (
        <motion.div className="cat-grid" variants={stagger.container} initial="hidden" animate="show">
          {list.map((c) => (
            <motion.article key={c.id} variants={stagger.item} className="cat-card" style={{ '--hue': hueFor(c.name) }}>
              <span className="cat-card__swatch" aria-hidden>
                {c.name?.charAt(0)}
              </span>
              <h3 className="cat-card__name">{c.name}</h3>
              <p className="cat-card__desc">{c.description || 'No description.'}</p>
              <div className="cat-card__foot">
                <span className="label">{counts[c.id] ?? 0} services</span>
                <span className="cat-card__actions">
                  <Button size="sm" variant="ghost" icon={Pencil} onClick={() => setEditing(c)} aria-label={`Edit ${c.name}`} />
                  <Button size="sm" variant="ghost" icon={Trash2} onClick={() => setDeleting(c)} aria-label={`Delete ${c.name}`} />
                </span>
              </div>
            </motion.article>
          ))}
        </motion.div>
      )}

      <Modal open={!!editing} onClose={() => setEditing(null)} title={editing === 'new' ? 'New category' : 'Edit category'}>
        {editing && (
          <CategoryForm
            key={editing === 'new' ? 'new' : editing.id}
            initial={editing === 'new' ? null : editing}
            onSubmit={save}
            onCancel={() => setEditing(null)}
            submitLabel={editing === 'new' ? 'Create category' : 'Save category'}
          />
        )}
      </Modal>

      <ConfirmDialog open={!!deleting} onClose={() => setDeleting(null)} onConfirm={remove} busy={busy} title="Delete this category?" confirmLabel="Delete">
        {deleting && (
          <>
            “{deleting.name}” will be removed.
            {counts[deleting.id] ? ` ${counts[deleting.id]} services use it, so the server may refuse.` : ' No services use it.'}
          </>
        )}
      </ConfirmDialog>
    </Page>
  )
}
