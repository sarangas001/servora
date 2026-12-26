import { useLayoutEffect, useMemo, useRef } from 'react'
import { date, duration, money, time, toMinutes } from '../lib/format'
import { LogoMark } from './ui'

/** Deterministic "barcode" bars from the booking reference. */
function bars(seed = '') {
  let h = 2166136261
  const out = []
  for (let i = 0; i < 46; i++) {
    h ^= seed.charCodeAt(i % Math.max(seed.length, 1)) + i
    h = Math.imul(h, 16777619) >>> 0
    out.push(1 + (h % 4))
  }
  return out
}

export default function Ticket({ booking, status, demo = false, compact = false }) {
  const items = booking?.bookingItems ?? []
  const total = booking?.totalPrice ?? items.reduce((sum, i) => sum + (Number(i.price) || 0), 0)
  const start = toMinutes(booking?.startTime)
  const end = toMinutes(booking?.endTime)
  const length = start !== null && end !== null ? end - start : null
  const code = useMemo(() => bars(booking?.reference ?? 'SERVORA'), [booking?.reference])
  const ticketRef = useRef(null)
  const perfRef = useRef(null)

  // Keep the side notches aligned with the dashed line, whatever the content height.
  useLayoutEffect(() => {
    const el = ticketRef.current
    const perf = perfRef.current
    if (!el || !perf) return
    const place = () => el.style.setProperty('--perf-y', `${perf.offsetTop + 1}px`)
    place()
    const ro = new ResizeObserver(place)
    ro.observe(el)
    return () => ro.disconnect()
  }, [])

  return (
    <div className="ticket-shadow">
    <article ref={ticketRef} className={`ticket ${compact ? 'ticket--compact' : ''}`} aria-label={`Booking ${booking?.reference ?? ''}`}>
      <header className="ticket__head">
        <div className="ticket__brand">
          <LogoMark size={22} />
          <span>Servora pass</span>
        </div>
        {status ? <span className={`ticket__status ticket__status--${status.tone}`}>{status.label}</span> : null}
        {demo && !status && <span className="ticket__status ticket__status--ok">Confirmed</span>}
      </header>

      <div className="ticket__main">
        <p className="ticket__biz">{booking?.businessName ?? 'Business'}</p>
        <p className="ticket__branch">{booking?.branchName ?? '—'}</p>

        <dl className="ticket__grid">
          <div>
            <dt>Date</dt>
            <dd>{date(booking?.date, { weekday: 'short', day: 'numeric', month: 'short' })}</dd>
          </div>
          <div>
            <dt>Time</dt>
            <dd>
              {time(booking?.startTime)}
              {booking?.endTime && <span className="ticket__to"> – {time(booking.endTime)}</span>}
            </dd>
          </div>
          {length !== null && length > 0 && (
            <div>
              <dt>Length</dt>
              <dd>{duration(`${Math.floor(length / 60)}:${length % 60}`)}</dd>
            </div>
          )}
        </dl>
      </div>

      <div ref={perfRef} className="ticket__perf" aria-hidden />

      {!compact && (
        <ul className="ticket__items">
          {items.map((it, i) => (
            <li key={it.id ?? i}>
              <span>{it.serviceName}</span>
              <span className="mono">{money(it.price)}</span>
            </li>
          ))}
          <li className="ticket__total">
            <span>Total</span>
            <span className="mono">{money(total)}</span>
          </li>
        </ul>
      )}

      <footer className="ticket__foot">
        <div className="ticket__code" aria-hidden>
          {code.map((w, i) => (
            <span key={i} style={{ width: w }} />
          ))}
        </div>
        <span className="ticket__ref mono">{booking?.reference ?? '—'}</span>
      </footer>
    </article>
    </div>
  )
}
