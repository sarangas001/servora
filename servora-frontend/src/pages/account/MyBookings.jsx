import { useMemo, useState } from 'react'
import { motion } from 'motion/react'
import { CalendarClock, CalendarX2, Compass, CreditCard, Ticket as TicketIcon } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { useAuth } from '../../auth/AuthContext'
import { Button, Empty, ErrorState, FormError, Modal, Page, Skeleton, Tabs } from '../../components/ui'
import { stagger } from '../../lib/motion'
import { useToast } from '../../components/Toast'
import Ticket from '../../components/Ticket'
import { date, fromMinutes, isoDate, money, toDate } from '../../lib/format'
import { useAsync } from '../../lib/useAsync'

/** Bookings paid from this device: the booking list doesn't say whether a booking has been paid. */
function usePaid(userId) {
  const key = `servora.paid.${userId}`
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

const STATUS = {
  REQUESTED: { label: 'Requested', tone: 'muted' },
  ACCEPTED: { label: 'Accepted', tone: 'ok' },
  COMPLETED: { label: 'Completed', tone: 'past' },
}

function statusOf(b, paid) {
  if (b.status === 'COMPLETED' && paid.has(b.id)) return { label: 'Paid', tone: 'ok' }
  return STATUS[b.status] ?? { label: b.status ?? 'Unknown', tone: 'muted' }
}

function BookingRow({ b, status, onOpen, onPay }) {
  const d = toDate(b.date)
  return (
    <motion.li variants={stagger.item} className="bk-row">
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
        <p className="bk-row__sub">{b.branchName}</p>
      </div>

      <div className="bk-row__side">
        <span className="mono bk-row__price">{money(b.totalPrice)}</span>
        <span className="mono bk-row__ref" title={b.reference}>
          {b.reference}
        </span>
      </div>

      <div className="bk-row__actions">
        <Button size="sm" variant="light" icon={TicketIcon} onClick={onOpen}>
          Pass
        </Button>
        {onPay && (
          <Button size="sm" variant="accent" icon={CreditCard} onClick={onPay}>
            Pay
          </Button>
        )}
      </div>
    </motion.li>
  )
}

/** The list leaves out times and services, so the pass loads the full booking. */
function Pass({ booking, status }) {
  const res = useAsync(() => api.booking.get(booking.id), [booking.id])
  if (res.loading) return <Skeleton h={420} r={20} />
  if (res.error) return <ErrorState error={res.error} onRetry={res.reload} />
  const items = (res.data.serviceList ?? []).map((s) => ({ id: s.id, serviceName: s.name, price: s.price }))
  return <Ticket booking={{ ...res.data, bookingItems: items }} status={status} />
}

function PayDialog({ booking, onClose, onPaid }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const pay = async () => {
    setBusy(true)
    setError(null)
    const now = new Date()
    try {
      await api.booking.pay({
        bookingId: booking.id,
        amount: booking.totalPrice ?? 0,
        status: 'ACTIVE',
        paidAt: `${isoDate(now)}T${fromMinutes(now.getHours() * 60 + now.getMinutes())}`,
      })
      onPaid(booking)
    } catch (err) {
      // One payment per booking: a second one breaks a database rule, which the server reports as a 400.
      setError(err?.status === 400 ? "The payment wasn't recorded. This booking may already be paid." : errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <Modal open onClose={onClose} title="Record your payment" description={`${booking.businessName} · ${booking.branchName}`}>
      <div className="form-grid">
        <p>
          Total: <strong className="mono">{money(booking.totalPrice)}</strong>
        </p>
        <p className="muted">This marks the booking as paid in Servora. No card is charged here.</p>
        <FormError error={error} />
        <div className="form-actions">
          <Button variant="ghost" onClick={onClose}>
            Not now
          </Button>
          <Button variant="accent" loading={busy} onClick={pay}>
            Mark as paid
          </Button>
        </div>
      </div>
    </Modal>
  )
}

export default function MyBookings() {
  const { userId } = useAuth()
  const toast = useToast()
  const [tab, setTab] = useState('open')
  const [paid, markPaid] = usePaid(userId)
  const [viewing, setViewing] = useState(null)
  const [paying, setPaying] = useState(null)

  const res = useAsync(() => api.booking.mine(), [])

  const { open, completed } = useMemo(() => {
    const all = res.data ?? []
    const byDate = (a, b) => String(a.date ?? '').localeCompare(String(b.date ?? '')) || a.id - b.id
    return {
      open: all.filter((b) => b.status !== 'COMPLETED').sort(byDate),
      completed: all.filter((b) => b.status === 'COMPLETED').sort((a, b) => byDate(b, a)),
    }
  }, [res.data])

  const list = tab === 'open' ? open : completed
  const today = isoDate(new Date())
  const next = open.find((b) => b.status === 'ACCEPTED' && b.date >= today)

  const onPaid = (b) => {
    markPaid(b.id)
    setPaying(null)
    toast.success('Payment recorded', b.businessName)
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
              ? `Next up: ${next.businessName}, ${date(next.date, { weekday: 'long', day: 'numeric', month: 'long' })}.`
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
          { value: 'open', label: 'Requested & accepted', count: res.data ? open.length : undefined },
          { value: 'completed', label: 'Completed', count: res.data ? completed.length : undefined },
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
            icon={tab === 'open' ? CalendarClock : CalendarX2}
            title={tab === 'open' ? 'Nothing on the calendar' : 'No history yet'}
            action={
              tab === 'open' && (
                <Button to="/explore" variant="outline" arrow>
                  Find a business
                </Button>
              )
            }
          >
            {tab === 'open' ? 'When you book an appointment, its pass appears here.' : 'Completed bookings collect here, ready to pay.'}
          </Empty>
        ) : (
          <motion.ul key={tab} className="bk-list" variants={stagger.container} initial="hidden" animate="show">
            {list.map((b) => (
              <BookingRow
                key={b.id}
                b={b}
                status={statusOf(b, paid)}
                onOpen={() => setViewing(b)}
                onPay={b.status === 'COMPLETED' && !paid.has(b.id) ? () => setPaying(b) : undefined}
              />
            ))}
          </motion.ul>
        )}
      </div>

      <Modal open={!!viewing} onClose={() => setViewing(null)} title="Booking pass" description="Show this at the front desk.">
        {viewing && (
          <div className="pass-modal">
            <Pass booking={viewing} status={statusOf(viewing, paid)} />
          </div>
        )}
      </Modal>

      {paying && <PayDialog booking={paying} onClose={() => setPaying(null)} onPaid={onPaid} />}
    </Page>
  )
}
