import { CURRENCY } from './config'

const moneyFmt = new Intl.NumberFormat(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export function money(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) return '—'
  return `${CURRENCY} ${moneyFmt.format(Number(value))}`
}

/** Accepts "HH:mm", "HH:mm:ss" or Jackson's [h, m, s] array and returns minutes since midnight. */
export function toMinutes(t) {
  if (t === null || t === undefined || t === '') return null
  if (Array.isArray(t)) return (t[0] ?? 0) * 60 + (t[1] ?? 0)
  const [h, m] = String(t).split(':').map(Number)
  if (Number.isNaN(h)) return null
  return h * 60 + (m || 0)
}

export function fromMinutes(mins) {
  const h = Math.floor(mins / 60) % 24
  const m = mins % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:00`
}

export function duration(t) {
  const mins = toMinutes(t)
  if (mins === null) return '—'
  if (mins === 0) return '0 min'
  const h = Math.floor(mins / 60)
  const m = mins % 60
  if (!h) return `${m} min`
  return m ? `${h}h ${m}m` : `${h}h`
}

export function time(t) {
  const mins = toMinutes(t)
  if (mins === null) return '—'
  const d = new Date(2000, 0, 1, Math.floor(mins / 60), mins % 60)
  return d.toLocaleTimeString(undefined, { hour: 'numeric', minute: '2-digit' })
}

/** "2026-12-20" or [2026, 12, 20] → Date in local time. */
export function toDate(d) {
  if (!d) return null
  if (Array.isArray(d)) return new Date(d[0], d[1] - 1, d[2])
  const s = String(d)
  if (/^\d{4}-\d{2}-\d{2}$/.test(s)) {
    const [y, m, day] = s.split('-').map(Number)
    return new Date(y, m - 1, day)
  }
  const parsed = new Date(s)
  return Number.isNaN(parsed.getTime()) ? null : parsed
}

export function date(d, opts = { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' }) {
  const v = toDate(d)
  return v ? v.toLocaleDateString(undefined, opts) : '—'
}

export function isoDate(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

export function initials(...parts) {
  return (
    parts
      .filter(Boolean)
      .join(' ')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((w) => w[0]?.toUpperCase())
      .join('') || '•'
  )
}

/** A stable warm-leaning hue for a name, used to tint monograms. */
export function hueFor(name = '') {
  let h = 0
  for (const ch of String(name)) h = (h * 31 + ch.charCodeAt(0)) % 997
  const palette = [28, 42, 60, 85, 140, 165, 200, 250, 300, 345]
  return palette[h % palette.length]
}

export function greeting() {
  const h = new Date().getHours()
  if (h < 5) return 'Good night'
  if (h < 12) return 'Good morning'
  if (h < 18) return 'Good afternoon'
  return 'Good evening'
}

export const isActive = (status) => String(status ?? '').toUpperCase() === 'ACTIVE'
