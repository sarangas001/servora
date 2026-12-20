import { forwardRef, useEffect, useId, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { Link } from 'react-router-dom'
import { AnimatePresence, motion, useReducedMotion } from 'motion/react'
import { AlertCircle, ArrowRight, ChevronLeft, ChevronRight, Eye, EyeOff, Inbox, RotateCw, X } from 'lucide-react'
import { hueFor, initials, isActive } from '../lib/format'
import { errorMessage } from '../api/client'

const cx = (...c) => c.filter(Boolean).join(' ')

/* ── Brand ─────────────────────────────────────────── */

export function LogoMark({ size = 30 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 64 64" fill="none" aria-hidden>
      <rect width="64" height="64" rx="16" fill="var(--ink)" />
      <path d="M44.5 23.5A15 15 0 1 0 47 32" stroke="var(--ember)" strokeWidth="6" strokeLinecap="round" />
      <circle cx="47" cy="32" r="4.5" fill="var(--paper)" />
    </svg>
  )
}

export function Logo({ to = '/', light = false }) {
  return (
    <Link to={to} className={cx('logo', light && 'logo--light')} aria-label="Servora home">
      <LogoMark />
      <span className="logo__word">Servora</span>
    </Link>
  )
}

/* ── Button ────────────────────────────────────────── */

export const Button = forwardRef(function Button(
  { as, variant, size, block, icon: Icon, arrow, loading, className, children, ...props },
  ref,
) {
  const Comp = as ?? (props.to ? Link : 'button')
  const classes = cx(
    'btn',
    variant && `btn--${variant}`,
    size && `btn--${size}`,
    block && 'btn--block',
    !children && 'btn--icon',
    className,
  )
  const extra = Comp === 'button' ? { type: props.type ?? 'button', disabled: props.disabled || loading } : {}
  return (
    <Comp ref={ref} className={classes} {...props} {...extra} aria-busy={loading || undefined}>
      {loading ? <span className="spinner" aria-hidden /> : Icon ? <Icon aria-hidden /> : null}
      {children}
      {arrow && !loading && <ArrowRight className="btn-arrow" aria-hidden />}
    </Comp>
  )
})

/* ── Form fields ───────────────────────────────────── */

export function Field({ label, hint, error, optional, icon: Icon, children, className }) {
  const id = useId()
  const child = typeof children === 'function' ? children(id) : children
  return (
    <div className={cx('field', error && 'field--error', className)}>
      {label && (
        <label className="field__label" htmlFor={id}>
          <span>{label}</span>
          {optional && <span className="field__optional">Optional</span>}
        </label>
      )}
      <div className={cx('field__control', Icon && 'field__control--icon')}>
        {Icon && <Icon className="field__icon" aria-hidden />}
        {child}
      </div>
      {error ? (
        <span className="field__error" role="alert">
          {error}
        </span>
      ) : hint ? (
        <span className="field__hint">{hint}</span>
      ) : null}
    </div>
  )
}

export const Input = forwardRef(function Input({ label, hint, error, optional, icon, className, ...props }, ref) {
  return (
    <Field label={label} hint={hint} error={error} optional={optional} icon={icon} className={className}>
      {(id) => <input ref={ref} id={id} className="input" aria-invalid={!!error || undefined} {...props} />}
    </Field>
  )
})

export function PasswordInput({ label = 'Password', hint, error, icon, ...props }) {
  const [show, setShow] = useState(false)
  return (
    <Field label={label} hint={hint} error={error} icon={icon}>
      {(id) => (
        <>
          <input
            id={id}
            className="input"
            type={show ? 'text' : 'password'}
            style={{ paddingRight: 48 }}
            aria-invalid={!!error || undefined}
            {...props}
          />
          <button
            type="button"
            className="field__toggle"
            onClick={() => setShow((s) => !s)}
            aria-label={show ? 'Hide password' : 'Show password'}
          >
            {show ? <EyeOff /> : <Eye />}
          </button>
        </>
      )}
    </Field>
  )
}

export function Select({ label, hint, error, optional, children, className, ...props }) {
  return (
    <Field label={label} hint={hint} error={error} optional={optional} className={className}>
      {(id) => (
        <select id={id} className="select" {...props}>
          {children}
        </select>
      )}
    </Field>
  )
}

export function Textarea({ label, hint, error, optional, className, ...props }) {
  return (
    <Field label={label} hint={hint} error={error} optional={optional} className={className}>
      {(id) => <textarea id={id} className="textarea" {...props} />}
    </Field>
  )
}

export function FormError({ error }) {
  if (!error) return null
  return (
    <motion.div className="alert" role="alert" initial={{ opacity: 0, y: -6 }} animate={{ opacity: 1, y: 0 }}>
      <AlertCircle aria-hidden />
      <span>{typeof error === 'string' ? error : errorMessage(error)}</span>
    </motion.div>
  )
}

export function Switch({ checked, onChange, disabled, label }) {
  return (
    <button
      type="button"
      role="switch"
      className="switch"
      aria-checked={checked}
      aria-label={label}
      disabled={disabled}
      onClick={() => onChange?.(!checked)}
    />
  )
}

/* ── Segmented control / tabs ──────────────────────── */

export function Segmented({ value, onChange, options, label }) {
  const layoutId = useId()
  return (
    <div className="segmented" role="group" aria-label={label}>
      {options.map((o) => (
        <button
          key={o.value}
          type="button"
          className="segmented__btn"
          aria-pressed={value === o.value}
          onClick={() => onChange(o.value)}
        >
          {value === o.value && (
            <motion.span
              layoutId={layoutId}
              className="segmented__pill"
              transition={{ type: 'spring', stiffness: 500, damping: 38 }}
            />
          )}
          {o.icon && <o.icon aria-hidden />}
          {o.label}
        </button>
      ))}
    </div>
  )
}

export function Tabs({ value, onChange, tabs }) {
  const layoutId = useId()
  return (
    <div className="tabs" role="tablist">
      {tabs.map((t) => (
        <button
          key={t.value}
          type="button"
          role="tab"
          className="tab"
          aria-selected={value === t.value}
          onClick={() => onChange(t.value)}
        >
          {t.icon && <t.icon aria-hidden />}
          {t.label}
          {t.count !== undefined && <span className="chip__count">{t.count}</span>}
          {value === t.value && (
            <motion.span layoutId={layoutId} className="tab__line" transition={{ type: 'spring', stiffness: 500, damping: 40 }} />
          )}
        </button>
      ))}
    </div>
  )
}

/* ── Status / identity ─────────────────────────────── */

export function StatusBadge({ status, activeLabel = 'Active', inactiveLabel = 'Inactive' }) {
  if (!status) return null
  const on = isActive(status)
  return <span className={cx('badge', on ? 'badge--active' : 'badge--inactive')}>{on ? activeLabel : inactiveLabel}</span>
}

export function Badge({ tone, plain, children }) {
  return <span className={cx('badge', tone && `badge--${tone}`, plain && 'badge--plain')}>{children}</span>
}

export function Monogram({ name, size = 56 }) {
  return (
    <span className="monogram" style={{ '--size': `${size}px`, '--hue': hueFor(name) }} aria-hidden>
      {(name || '?').trim().charAt(0).toUpperCase()}
    </span>
  )
}

export function Avatar({ profile, name, size = 40 }) {
  const src =
    profile?.profileData && profile?.profileImageType
      ? `data:${profile.profileImageType};base64,${profile.profileData}`
      : null
  const label = name || [profile?.firstName, profile?.lastName].filter(Boolean).join(' ')
  return (
    <span className="avatar" style={{ '--size': `${size}px` }}>
      {src ? <img src={src} alt="" /> : initials(label)}
    </span>
  )
}

/* ── Loading, empty, error ─────────────────────────── */

export function Spinner({ label = 'Loading' }) {
  return (
    <span role="status" aria-label={label} style={{ display: 'inline-flex', color: 'var(--ink-3)' }}>
      <span className="spinner" />
    </span>
  )
}

export function Skeleton({ w = '100%', h = 16, r, style }) {
  return <span className="skeleton" style={{ display: 'block', width: w, height: h, borderRadius: r, ...style }} />
}

export function Empty({ icon: Icon = Inbox, title, children, action }) {
  return (
    <motion.div className="empty" initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }}>
      <span className="empty__mark">
        <Icon aria-hidden />
      </span>
      <h3 className="empty__title">{title}</h3>
      {children && <p className="empty__text">{children}</p>}
      {action}
    </motion.div>
  )
}

export function ErrorState({ error, onRetry, title = "That didn't load" }) {
  return (
    <div className="empty empty--error" role="alert">
      <span className="empty__mark">
        <AlertCircle aria-hidden />
      </span>
      <h3 className="empty__title">{title}</h3>
      <p className="empty__text">{errorMessage(error)}</p>
      {onRetry && (
        <Button variant="outline" size="sm" icon={RotateCw} onClick={onRetry}>
          Try again
        </Button>
      )}
    </div>
  )
}

/* ── Modal ─────────────────────────────────────────── */

export function Modal({ open, onClose, title, description, wide, children }) {
  const panel = useRef(null)
  const titleId = useId()

  useEffect(() => {
    if (!open) return
    const prev = document.activeElement
    const onKey = (e) => e.key === 'Escape' && onClose?.()
    document.addEventListener('keydown', onKey)
    const html = document.documentElement
    const prevOverflow = html.style.overflow
    html.style.overflow = 'hidden'
    const t = window.setTimeout(() => {
      const first = panel.current?.querySelector('input, select, textarea, button:not(.modal__close)')
      ;(first ?? panel.current)?.focus()
    }, 60)
    return () => {
      document.removeEventListener('keydown', onKey)
      html.style.overflow = prevOverflow
      window.clearTimeout(t)
      prev?.focus?.()
    }
  }, [open, onClose])

  return createPortal(
    <AnimatePresence>
      {open && (
        <div className="modal-root">
          <motion.div
            className="modal-backdrop"
            onClick={onClose}
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
          />
          <motion.div
            ref={panel}
            className={cx('modal', wide && 'modal--wide')}
            role="dialog"
            aria-modal="true"
            aria-labelledby={titleId}
            tabIndex={-1}
            initial={{ opacity: 0, y: 28, scale: 0.98 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: 18, scale: 0.98, transition: { duration: 0.18 } }}
            transition={{ type: 'spring', stiffness: 380, damping: 34 }}
          >
            <div className="modal__head">
              <div>
                <h2 id={titleId} className="modal__title">
                  {title}
                </h2>
                {description && <p className="modal__desc">{description}</p>}
              </div>
              <Button variant="ghost" size="sm" icon={X} onClick={onClose} aria-label="Close" className="modal__close" />
            </div>
            <div className="modal__body">{children}</div>
          </motion.div>
        </div>
      )}
    </AnimatePresence>,
    document.body,
  )
}

export function ConfirmDialog({ open, onClose, onConfirm, title, children, confirmLabel = 'Confirm', tone = 'danger', busy }) {
  return (
    <Modal open={open} onClose={onClose} title={title}>
      <div style={{ display: 'grid', gap: 24 }}>
        <div className="muted">{children}</div>
        <div className="form-actions">
          <Button variant="ghost" onClick={onClose}>
            Keep it
          </Button>
          <Button variant={tone} loading={busy} onClick={onConfirm}>
            {confirmLabel}
          </Button>
        </div>
      </div>
    </Modal>
  )
}

/* ── Pagination ────────────────────────────────────── */

export function Pagination({ page, totalPages, onChange, totalElements, noun = 'items' }) {
  if (!totalPages || totalPages <= 1) {
    return totalElements ? (
      <div className="pagination">
        <span className="label">
          {totalElements} {noun}
        </span>
      </div>
    ) : null
  }
  return (
    <nav className="pagination" aria-label="Pagination">
      <span className="label">
        Page {page + 1} of {totalPages}
        {totalElements !== undefined && ` · ${totalElements} ${noun}`}
      </span>
      <div className="pagination__pages">
        <Button variant="outline" size="sm" icon={ChevronLeft} disabled={page <= 0} onClick={() => onChange(page - 1)} aria-label="Previous page" />
        <Button
          variant="outline"
          size="sm"
          icon={ChevronRight}
          disabled={page >= totalPages - 1}
          onClick={() => onChange(page + 1)}
          aria-label="Next page"
        />
      </div>
    </nav>
  )
}

/* ── Motion helpers ────────────────────────────────── */

const ease = [0.16, 1, 0.3, 1]

/** Fades and lifts children into view once. */
export function Reveal({ children, delay = 0, y = 24, as = 'div', className, ...rest }) {
  const reduce = useReducedMotion()
  const Comp = motion[as] ?? motion.div
  return (
    <Comp
      className={className}
      initial={reduce ? false : { opacity: 0, y }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, margin: '-60px' }}
      transition={{ duration: 0.8, ease, delay }}
      {...rest}
    >
      {children}
    </Comp>
  )
}

/** Page wrapper: a short fade/lift on route change. */
export function Page({ children, className }) {
  const reduce = useReducedMotion()
  return (
    <motion.div
      className={className}
      initial={reduce ? false : { opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.55, ease }}
    >
      {children}
    </motion.div>
  )
}
