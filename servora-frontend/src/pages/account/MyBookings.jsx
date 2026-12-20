import { useMemo, useState } from 'react'
import { motion } from 'motion/react'
import { CalendarClock, CalendarX2, Compass, Ticket as TicketIcon, XCircle } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { useAuth } from '../../auth/AuthContext'
import { Button, ConfirmDialog, Empty, ErrorState, FormError, Modal, Page, Pagination, Skeleton, Tabs } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import Ticket from '../../components/Ticket'
import { DayStrip, Slots } from '../../components/Schedule'
import { firstBookableDay } from '../../lib/schedule'
import { date, fromMinutes, isoDate, money, time, toDate, toMinutes } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

const PAGE_SIZE = 20

/** Cancelled bookings, remembered on this device (the booking response has no status field). */
function useCancelled(userId) {
  const key = `servora.cancelled.${userId}`
  const [ids, setIds] = useState(() => {
    try {
      return new Set(JSON.parse(localStorage.getItem(key) ?? '[]'))
    } catch {
      return new Set()
    }
  })
  const add = (id) =>
    setIds((prev) => {
      const next = new Set(prev).add(id)
      localStorage.setItem(key, JSON.stringify([...next]))
      return next
    })
  return [ids, add]
}

function statusOf(b, cancelled) {
  if (cancelled.has(b.id) || String(b.status ?? '').toUpperCase() === 'INACTIVE') return { label: 'Cancelled', tone: 'danger' }
  return isPast(b) ? { label: 'Completed', tone: 'past' } : { label: 'Confirmed', tone: 'ok' }
}

function isPast(b) {
  const d = toDate(b.date)
  if (!d) return false
  const end = toMinutes(b.endTime ?? b.startTime) ?? 0
  d.setMinutes(end)
  return d.getTime() < Date.now()
}

function BookingRow({ b, status, onOpen, onReschedule, onCancel }) {
  const d = toDate(b.date)
  const total = (b.bookingItems ?? []).reduce((s, i) => s + (Number(i.price) || 0), 0)
  const editable = status.tone === 'ok'
  return (
    <motion.li variants={stagger.item} className={`bk-row ${status.tone === 'danger' ? 'is-cancelled' : ''}`}>
      <button type="button" className="bk-row__date" onClick={onOpen} aria-label={`Open pass ${b.reference}`}>
        <span className="bk-row__dow">{d ? d.toLocaleDateString(undefined, { weekday: 'short' }) : '—'}</span>
        <span className="bk-row__day serif">{d ? d.getDate() : '—'}</span>
        <span className="bk-row__mon">{d ? d.toLocaleDateString(undefined, { month: 'short' }) : ''}</span>
      </button>

      <div className="bk-row__main">
        <div className="bk-row__title">
          <strong>{b.businessName}</strong>
          <span className={`ticket__status ticket__status--${status.tone}`}>{status.label}</span>
        </div>
        <p className="bk-row__sub">
          {b.branchName} · {time(b.startTime)}
          {b.endTime && ` – ${time(b.endTime)}`}
        </p>
        <p className="bk-row__items">{(b.bookingItems ?? []).map((i) => i.serviceName).join(' · ') || 'No services'}</p>
      </div>

      <div className="bk-row__side">
        <span className="mono bk-row__price">{money(total)}</span>
        <span className="mono bk-row__ref">{b.reference}</span>
      </div>

      <div className="bk-row__actions">
        <Button size="sm" variant="light" icon={TicketIcon} onClick={onOpen}>
          Pass
        </Button>
        {editable && (
          <>
            <Button size="sm" variant="ghost" icon={CalendarClock} onClick={onReschedule}>
              Reschedule
            </Button>
            <Button size="sm" variant="ghost" icon={XCircle} onClick={onCancel} aria-label="Cancel booking" />
          </>
        )}
      </div>
    </motion.li>
  )
}

function RescheduleDialog({ booking, onClose, onDone }) {
  const toast = useToast()
  const start = toMinutes(booking?.startTime) ?? 0
  const length = Math.max((toMinutes(booking?.endTime) ?? start) - start, 0)
  const [day, setDay] = useState(() => {
    const d = toDate(booking?.date)
    return d && d.getTime() >= new Date().setHours(0, 0, 0, 0) ? isoDate(d) : firstBookableDay()
  })
  const [slot, setSlot] = useState(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const save = async () => {
    setBusy(true)
    setError(null)
    try {
      await api.booking.reschedule({ id: booking.id, date: day, startTime: fromMinutes(slot) })
      toast.success('Rescheduled', `${date(day, { weekday: 'short', day: 'numeric', month: 'short' })} at ${time(fromMinutes(slot))}`)
      onDone({ ...booking, date: day, startTime: fromMinutes(slot), endTime: fromMinutes(slot + length) })
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <Modal open={!!booking} onClose={onClose} title="Pick a new time" description={`${booking?.businessName} · ${booking?.reference}`} wide>
      <div style={{ display: 'grid', gap: 20 }}>
        <DayStrip
          value={day}
          onChange={(d) => {
            setDay(d)
            setSlot(null)
          }}
        />
        <Slots dateIso={day} value={slot} onChange={setSlot} length={length} />
        <FormError error={error} />
        <div className="form-actions">
          <Button variant="ghost" onClick={onClose}>
            Never mind
          </Button>
          <Button variant="accent" disabled={slot === null} loading={busy} onClick={save} arrow>
            Move booking
          </Button>
        </div>
      </div>
    </Modal>
  )
}

export default function MyBookings() {
  const { userId } = useAuth()
  const toast = useToast()
  const [page, setPage] = useState(0)
  const [tab, setTab] = useState('upcoming')
  const [cancelled, markCancelled] = useCancelled(userId)
  const [viewing, setViewing] = useState(null)
  const [moving, setMoving] = useState(null)
  const [cancelling, setCancelling] = useState(null)
  const [busy, setBusy] = useState(false)

  const res = useAsync(() => api.users.bookings({ pageNo: page, size: PAGE_SIZE }), [page])

  const { upcoming, past } = useMemo(() => {
    const all = res.data?.content ?? []
    const up = []
    const done = []
    for (const b of all) {
      const s = statusOf(b, cancelled)
      if (s.tone === 'ok') up.push(b)
      else done.push(b)
    }
    const key = (b) => `${b.date ?? ''} ${String(b.startTime ?? '')}`
    up.sort((a, b) => key(a).localeCompare(key(b)))
    done.sort((a, b) => key(b).localeCompare(key(a)))
    return { upcoming: up, past: done }
  }, [res.data, cancelled])

  const list = tab === 'upcoming' ? upcoming : past
  const next = upcoming[0]

  const replace = (updated) =>
    res.setData((d) => (d ? { ...d, content: d.content.map((x) => (x.id === updated.id ? updated : x)) } : d))

  const cancel = async () => {
    setBusy(true)
    try {
      await api.booking.setStatus(cancelling.id, 'inactive')
      markCancelled(cancelling.id)
      toast.success('Booking cancelled', cancelling.reference)
      setCancelling(null)
    } catch (err) {
      toast.error("Couldn't cancel", errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Bookings</p>
          <h1 className="page-head__title">
            Your <em>appointments</em>
          </h1>
          <p className="page-head__sub">
            {next
              ? `Next up: ${next.businessName}, ${date(next.date, { weekday: 'long', day: 'numeric', month: 'long' })} at ${time(next.startTime)}.`
              : 'Everything you book shows up here, with a pass for each visit.'}
          </p>
        </div>
        <div className="page-head__actions">
          <Button to="/explore" variant="accent" icon={Compass}>
            Book something new
          </Button>
        </div>
      </header>

      <Tabs
        value={tab}
        onChange={setTab}
        tabs={[
          { value: 'upcoming', label: 'Upcoming', count: res.data ? upcoming.length : undefined },
          { value: 'past', label: 'Past & cancelled', count: res.data ? past.length : undefined },
        ]}
      />

      <div style={{ marginTop: 24 }}>
        {res.loading && !res.data ? (
          <ul className="bk-list">
            {[0, 1, 2].map((i) => (
              <li key={i}>
                <Skeleton h={112} r={20} />
              </li>
            ))}
          </ul>
        ) : res.error ? (
          <ErrorState error={res.error} onRetry={res.reload} />
        ) : list.length === 0 ? (
          <Empty
            icon={tab === 'upcoming' ? CalendarClock : CalendarX2}
            title={tab === 'upcoming' ? 'Nothing on the calendar' : 'No history yet'}
            action={
              tab === 'upcoming' && (
                <Button to="/explore" variant="outline" arrow>
                  Find a business
                </Button>
              )
            }
          >
            {tab === 'upcoming' ? 'When you book an appointment, its pass appears here.' : 'Finished and cancelled bookings collect here.'}
          </Empty>
        ) : (
          <motion.ul key={tab} className="bk-list" variants={stagger.container} initial="hidden" animate="show">
            {list.map((b) => (
              <BookingRow
                key={b.id}
                b={b}
                status={statusOf(b, cancelled)}
                onOpen={() => setViewing(b)}
                onReschedule={() => setMoving(b)}
                onCancel={() => setCancelling(b)}
              />
            ))}
          </motion.ul>
        )}

        <Pagination
          page={page}
          totalPages={res.data?.totalPages}
          totalElements={res.data?.totalElements}
          onChange={setPage}
          noun="bookings"
        />
      </div>

      <Modal open={!!viewing} onClose={() => setViewing(null)} title="Booking pass" description="Show this at the front desk.">
        {viewing && (
          <div className="pass-modal">
            <Ticket booking={viewing} status={statusOf(viewing, cancelled)} />
          </div>
        )}
      </Modal>

      {moving && <RescheduleDialog booking={moving} onClose={() => setMoving(null)} onDone={(b) => (replace(b), setMoving(null))} />}

      <ConfirmDialog
        open={!!cancelling}
        onClose={() => setCancelling(null)}
        onConfirm={cancel}
        busy={busy}
        title="Cancel this booking?"
        confirmLabel="Cancel booking"
      >
        {cancelling && (
          <>
            {cancelling.businessName} on {date(cancelling.date, { weekday: 'long', day: 'numeric', month: 'long' })} at{' '}
            {time(cancelling.startTime)}. The business will see it as cancelled.
          </>
        )}
      </ConfirmDialog>
    </Page>
  )
}
