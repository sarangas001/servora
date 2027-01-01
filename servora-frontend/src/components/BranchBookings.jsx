import { useState } from 'react'
import { CalendarClock, Check, CheckCheck, GitBranch, X } from 'lucide-react'
import * as api from '../api'
import { errorMessage } from '../api/client'
import { allBranches } from '../api/discovery'
import { BOOKING_STATUS, bookingStatus, isCalledOff } from '../lib/bookings'
import { money, toDate } from '../lib/format'
import { useAsync } from '../lib/useAsync'
import { useToast } from './Toast'
import { Button, ConfirmDialog, Empty, ErrorState, Input, Pagination, Select, Skeleton } from './ui'

/** What the business can do next with a booking. */
const NEXT = {
  REQUESTED: [
    { status: 'ACCEPTED', label: 'Accept', icon: Check, variant: 'accent', done: 'Booking accepted' },
    { status: 'REJECTED', label: 'Reject', icon: X, variant: 'light', done: 'Booking rejected', confirm: true },
  ],
  ACCEPTED: [{ status: 'COMPLETED', label: 'Mark completed', icon: CheckCheck, variant: 'accent', done: 'Booking completed' }],
}

function BookingRow({ b, busy, onMove }) {
  const d = toDate(b.date)
  const status = bookingStatus(b.status)
  const moves = NEXT[b.status] ?? []
  return (
    <li className={`bk-row ${isCalledOff(b.status) ? 'is-cancelled' : ''}`}>
      <div className="bk-row__date">
        <span className="bk-row__dow">{d ? d.toLocaleDateString(undefined, { weekday: 'short' }) : '—'}</span>
        <span className="bk-row__day serif">{d ? d.getDate() : '—'}</span>
        <span className="bk-row__mon">{d ? d.toLocaleDateString(undefined, { month: 'short' }) : ''}</span>
      </div>
      <div className="bk-row__main">
        <div className="bk-row__title">
          <strong className="mono" style={{ overflowWrap: 'anywhere' }}>
            {b.reference}
          </strong>
          <span className={`ticket__status ticket__status--${status.tone}`}>{status.label}</span>
        </div>
        <p className="bk-row__sub">{b.branchName}</p>
      </div>
      <div className="bk-row__side">
        <span className="mono bk-row__price">{money(b.totalPrice)}</span>
      </div>
      {moves.length > 0 && (
        <div className="bk-row__actions">
          {moves.map((m) => (
            <Button
              key={m.status}
              size="sm"
              variant={m.variant}
              icon={m.icon}
              loading={busy === m.status}
              disabled={!!busy}
              onClick={() => onMove(b, m)}
            >
              {m.label}
            </Button>
          ))}
        </div>
      )}
    </li>
  )
}

/** Bookings at one of the owner's branches, newest date first. */
export default function BranchBookings({ businessId }) {
  const toast = useToast()
  const [picked, setPicked] = useState(null)
  const [status, setStatus] = useState('')
  const [date, setDate] = useState('')
  const [page, setPage] = useState(0)
  const [pending, setPending] = useState(null)
  const [confirming, setConfirming] = useState(null)

  const branches = useAsync(() => allBranches(businessId), [businessId])
  const list = branches.data ?? []
  const branchId = picked ?? list[0]?.id

  const res = useAsync(
    () => (branchId ? api.booking.forBranch(branchId, { status, date, pageNo: page }) : Promise.resolve(undefined)),
    [branchId, status, date, page],
  )
  const bookings = res.data?.content ?? []

  const filter = (set) => (e) => {
    set(e.target.value)
    setPage(0)
  }

  const move = async (b, next) => {
    setPending({ id: b.id, status: next.status })
    try {
      await api.booking.setStatus(b.id, next.status)
      toast.success(next.done, b.reference)
    } catch (err) {
      toast.error("Couldn't update the booking", errorMessage(err))
    }
    // Reload after an error too: the customer may have just cancelled it.
    setConfirming(null)
    await res.reload()
    setPending(null)
  }

  const onMove = (b, next) => (next.confirm ? setConfirming({ b, next }) : move(b, next))

  if (branches.loading && !branches.data) return <Skeleton h={112} r={20} />
  if (branches.error) return <ErrorState error={branches.error} onRetry={branches.reload} />
  if (!list.length) {
    return (
      <Empty icon={GitBranch} title="No branches yet">
        Customers book at a branch. Open one to start taking bookings.
      </Empty>
    )
  }

  return (
    <>
      <div className="toolbar">
        <Select label="Branch" value={branchId} onChange={filter((v) => setPicked(Number(v)))}>
          {list.map((b) => (
            <option key={b.id} value={b.id}>
              {b.name}
            </option>
          ))}
        </Select>
        <Select label="Status" value={status} onChange={filter(setStatus)}>
          <option value="">All</option>
          {Object.entries(BOOKING_STATUS).map(([value, s]) => (
            <option key={value} value={value}>
              {s.label}
            </option>
          ))}
        </Select>
        <Input label="Date" type="date" value={date} onChange={filter(setDate)} />
      </div>

      {res.loading && !res.data ? (
        <Skeleton h={112} r={20} />
      ) : res.error ? (
        <ErrorState error={res.error} onRetry={res.reload} />
      ) : !bookings.length ? (
        <Empty icon={CalendarClock} title="No bookings here">
          {status || date ? 'Nothing matches these filters.' : 'New requests for this branch show up here.'}
        </Empty>
      ) : (
        <ul className="bk-list">
          {bookings.map((b) => (
            <BookingRow key={b.id} b={b} busy={pending?.id === b.id ? pending.status : null} onMove={onMove} />
          ))}
        </ul>
      )}

      <Pagination
        page={page}
        totalPages={res.data?.totalPages}
        totalElements={res.data?.totalElements}
        onChange={setPage}
        noun="bookings"
      />

      <ConfirmDialog
        open={!!confirming}
        onClose={() => setConfirming(null)}
        onConfirm={() => move(confirming.b, confirming.next)}
        busy={!!pending}
        title="Reject this booking?"
        confirmLabel="Reject booking"
      >
        The customer will see it as rejected and the time opens up again. This can't be undone.
      </ConfirmDialog>
    </>
  )
}
