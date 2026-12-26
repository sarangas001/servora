import { useMemo, useState } from 'react'
import { Check, Clock, Search } from 'lucide-react'
import { errorMessage } from '../api/client'
import { duration, money, toMinutes } from '../lib/format'
import { Button, FormError, Input, Select, Switch, Textarea } from './ui'

function useForm(initial) {
  const [values, setValues] = useState(initial)
  const [errors, setErrors] = useState({})
  const set = (k) => (e) => {
    const v = e?.target ? e.target.value : e
    setValues((f) => ({ ...f, [k]: v }))
    setErrors((x) => (x[k] ? { ...x, [k]: undefined } : x))
  }
  return { values, setValues, errors, setErrors, set }
}

async function runSubmit({ validate, values, setErrors, setBusy, setError, onSubmit }) {
  const v = validate(values)
  setErrors(v)
  if (Object.keys(v).length) return
  setBusy(true)
  setError(null)
  try {
    await onSubmit(values)
  } catch (err) {
    setError(errorMessage(err))
  } finally {
    setBusy(false)
  }
}

function Actions({ onCancel, busy, label }) {
  return (
    <div className="form-actions">
      <Button variant="ghost" onClick={onCancel}>
        Cancel
      </Button>
      <Button type="submit" variant="accent" loading={busy}>
        {label}
      </Button>
    </div>
  )
}

function StatusRow({ value, onChange, label, help }) {
  const on = String(value).toUpperCase() === 'ACTIVE'
  return (
    <div className="status-row">
      <div>
        <strong>{label}</strong>
        <span>{help}</span>
      </div>
      <Switch checked={on} onChange={(v) => onChange(v ? 'ACTIVE' : 'INACTIVE')} label={label} />
    </div>
  )
}

/* ── Business ──────────────────────────────────────── */

export function BusinessForm({ initial, onSubmit, onCancel, submitLabel = 'Save business' }) {
  const { values, set, errors, setErrors } = useForm({
    name: initial?.name ?? '',
    description: initial?.description ?? '',
    email: initial?.email ?? '',
    phoneNumber: initial?.phoneNumber ?? '',
    address: initial?.address ?? '',
  })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const validate = (v) => {
    const e = {}
    if (!v.name.trim()) e.name = 'Give the business a name.'
    if (!v.description.trim()) e.description = 'Describe the business.'
    if (!/^\S+@\S+\.\S+$/.test(v.email.trim())) e.email = 'Enter a valid email address.'
    if (!v.phoneNumber.trim()) e.phoneNumber = 'Enter a phone number.'
    if (!v.address.trim()) e.address = 'Enter an address.'
    return e
  }

  const submit = (v) => onSubmit(Object.fromEntries(Object.entries(v).map(([k, x]) => [k, x.trim()])))

  return (
    <form
      className="form-grid"
      noValidate
      onSubmit={(e) => {
        e.preventDefault()
        runSubmit({ validate, values, setErrors, setBusy, setError, onSubmit: submit })
      }}
    >
      <Input label="Business name" placeholder="e.g. Lumen Studio" value={values.name} onChange={set('name')} error={errors.name} />
      <Textarea
        label="Description"
        placeholder="What you do, in a sentence or two."
        value={values.description}
        onChange={set('description')}
        error={errors.description}
      />
      <div className="form-grid form-grid--2">
        <Input label="Email" type="email" value={values.email} onChange={set('email')} error={errors.email} />
        <Input label="Phone" type="tel" value={values.phoneNumber} onChange={set('phoneNumber')} error={errors.phoneNumber} />
      </div>
      <Input label="Address" value={values.address} onChange={set('address')} error={errors.address} />
      <FormError error={error} />
      <Actions onCancel={onCancel} busy={busy} label={submitLabel} />
    </form>
  )
}

/* ── Service ───────────────────────────────────────── */

export function ServiceForm({ initial, categories = [], onSubmit, onCancel, submitLabel = 'Save service' }) {
  const mins = toMinutes(initial?.duration) ?? 30
  const { values, set, errors, setErrors } = useForm({
    name: initial?.name ?? '',
    description: initial?.description ?? '',
    price: initial?.price ?? '',
    hours: String(Math.floor(mins / 60)),
    minutes: String(mins % 60),
    serviceCategoryId: initial?.categoryId != null ? String(initial.categoryId) : categories[0]?.id ? String(categories[0].id) : '',
    status: initial?.status ?? 'ACTIVE',
  })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const validate = (v) => {
    const e = {}
    if (!v.name.trim()) e.name = 'Name the service.'
    if (v.price === '' || Number(v.price) < 0 || Number.isNaN(Number(v.price))) e.price = 'Enter a price of 0 or more.'
    if (Number(v.hours) * 60 + Number(v.minutes) <= 0) e.minutes = 'A service needs a length.'
    if (!v.serviceCategoryId) e.serviceCategoryId = 'Choose a category.'
    return e
  }

  const submit = (v) =>
    onSubmit({
      name: v.name.trim(),
      description: v.description.trim(),
      price: Number(v.price),
      duration: `${String(v.hours).padStart(2, '0')}:${String(v.minutes).padStart(2, '0')}:00`,
      serviceCategoryId: Number(v.serviceCategoryId),
      status: v.status,
    })

  return (
    <form
      className="form-grid"
      noValidate
      onSubmit={(e) => {
        e.preventDefault()
        runSubmit({ validate, values, setErrors, setBusy, setError, onSubmit: submit })
      }}
    >
      <Input label="Service name" placeholder="e.g. Signature cut" value={values.name} onChange={set('name')} error={errors.name} />
      <Textarea label="Description" optional value={values.description} onChange={set('description')} placeholder="What's included?" />
      <div className="form-grid form-grid--2">
        <Input
          label="Price"
          type="number"
          min="0"
          step="0.01"
          inputMode="decimal"
          value={values.price}
          onChange={set('price')}
          error={errors.price}
        />
        <Select label="Category" value={values.serviceCategoryId} onChange={set('serviceCategoryId')} error={errors.serviceCategoryId}>
          {categories.length === 0 && <option value="">No categories yet</option>}
          {categories.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </Select>
      </div>
      <div className="form-grid form-grid--2">
        <Select label="Hours" value={values.hours} onChange={set('hours')}>
          {Array.from({ length: 9 }, (_, i) => (
            <option key={i} value={i}>
              {i} h
            </option>
          ))}
        </Select>
        <Select label="Minutes" value={values.minutes} onChange={set('minutes')} error={errors.minutes}>
          {[0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55].map((m) => (
            <option key={m} value={m}>
              {m} min
            </option>
          ))}
        </Select>
      </div>
      {!initial && (
        <StatusRow
          label="Available to book"
          help="Unavailable services stay on your menu but can't be booked."
          value={values.status}
          onChange={set('status')}
        />
      )}
      <FormError error={error} />
      <Actions onCancel={onCancel} busy={busy} label={submitLabel} />
    </form>
  )
}

/* ── Category ──────────────────────────────────────── */

export function CategoryForm({ initial, onSubmit, onCancel, submitLabel = 'Save category' }) {
  const { values, set, errors, setErrors } = useForm({ name: initial?.name ?? '', description: initial?.description ?? '' })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const validate = (v) => (v.name.trim() ? {} : { name: 'Name the category.' })
  return (
    <form
      className="form-grid"
      noValidate
      onSubmit={(e) => {
        e.preventDefault()
        runSubmit({ validate, values, setErrors, setBusy, setError, onSubmit: (v) => onSubmit({ ...initial, ...v }) })
      }}
    >
      <Input label="Name" placeholder="e.g. Hair" value={values.name} onChange={set('name')} error={errors.name} />
      <Textarea label="Description" optional value={values.description} onChange={set('description')} />
      <FormError error={error} />
      <Actions onCancel={onCancel} busy={busy} label={submitLabel} />
    </form>
  )
}

/* ── Service picker ────────────────────────────────── */

export function ServicePicker({ services = [], value = [], onChange }) {
  const [q, setQ] = useState('')
  const shown = useMemo(() => {
    const n = q.trim().toLowerCase()
    return services.filter((s) => !n || `${s.name} ${s.categoryName ?? ''}`.toLowerCase().includes(n))
  }, [services, q])
  const toggle = (id) => onChange(value.includes(id) ? value.filter((x) => x !== id) : [...value, id])

  if (!services.length) {
    return <p className="alert alert--info">No services in the catalogue yet. An admin adds services; then you can choose them here.</p>
  }

  return (
    <div className="picker">
      <label className="search search--sm">
        <Search aria-hidden />
        <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Filter services" aria-label="Filter services" />
        <span className="label">{value.length} selected</span>
      </label>
      <ul className="picker__list">
        {shown.map((s) => {
          const on = value.includes(s.id)
          return (
            <li key={s.id}>
              <button
                type="button"
                className={`picker__item ${on ? 'is-on' : ''}`}
                onClick={() => toggle(s.id)}
                aria-pressed={on}
              >
                <span className="check" aria-hidden>
                  <Check />
                </span>
                <span className="picker__name">
                  {s.name}
                  <span>{s.categoryName ?? 'Uncategorised'}</span>
                </span>
                <span className="picker__meta mono">
                  <Clock aria-hidden /> {duration(s.duration)} · {money(s.price)}
                </span>
              </button>
            </li>
          )
        })}
      </ul>
    </div>
  )
}

/* ── Branch ────────────────────────────────────────── */

export function BranchForm({ initial, services, onSubmit, onCancel, submitLabel = 'Save branch' }) {
  const { values, set, errors, setErrors } = useForm({
    name: initial?.name ?? '',
    address: initial?.address ?? '',
    phoneNumber: initial?.phoneNumber ?? '',
    serviceIds: initial?.serviceIds ?? [],
  })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const validate = (v) => {
    const e = {}
    if (!v.name.trim()) e.name = 'Name the branch.'
    if (!v.address.trim()) e.address = 'Enter an address.'
    if (!v.phoneNumber.trim()) e.phoneNumber = 'Enter a phone number.'
    return e
  }

  return (
    <form
      className="form-grid"
      noValidate
      onSubmit={(e) => {
        e.preventDefault()
        runSubmit({ validate, values, setErrors, setBusy, setError, onSubmit })
      }}
    >
      <Input label="Branch name" placeholder="e.g. Colombo 07" value={values.name} onChange={set('name')} error={errors.name} />
      <div className="form-grid form-grid--2">
        <Input label="Address" value={values.address} onChange={set('address')} error={errors.address} />
        <Input label="Phone" type="tel" value={values.phoneNumber} onChange={set('phoneNumber')} error={errors.phoneNumber} />
      </div>
      <div className="field">
        <span className="field__label">Services offered here</span>
        {services === undefined ? (
          <p className="muted">Loading services…</p>
        ) : (
          <ServicePicker services={services} value={values.serviceIds} onChange={set('serviceIds')} />
        )}
      </div>
      <FormError error={error} />
      <Actions onCancel={onCancel} busy={busy} label={submitLabel} />
    </form>
  )
}
