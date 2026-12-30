import { useState } from 'react'
import * as api from '../api'
import { errorMessage } from '../api/client'
import { date as fmtDate, fromMinutes, time, toMinutes } from '../lib/format'
import { firstBookableDay } from '../lib/schedule'
import { useAsync } from '../lib/useAsync'
import { DayStrip, Slots } from './Schedule'
import { Button, ErrorState, FormError, Modal, Skeleton } from './ui'

/** Lets a customer move a booking the business hasn't answered yet. */
export default function RescheduleDialog({ booking, onClose, onDone }) {
  // The list leaves out times and services, so load the full booking.
  const res = useAsync(() => api.booking.get(booking.id), [booking.id])
  const [day, setDay] = useState(() => {
    const first = firstBookableDay()
    return booking.date > first ? booking.date : first
  })
  const [slot, setSlot] = useState(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const length = (res.data?.serviceList ?? []).reduce((sum, s) => sum + (toMinutes(s.duration) ?? 0), 0)

  const save = async () => {
    setBusy(true)
    setError(null)
    try {
      await api.booking.reschedule(booking.id, { date: day, startTime: fromMinutes(slot) })
      onDone(booking)
    } catch (err) {
      setError(errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <Modal open wide onClose={onClose} title="Pick a new time" description={`${booking.businessName} · ${booking.branchName}`}>
      {res.error ? (
        <ErrorState error={res.error} onRetry={res.reload} />
      ) : !res.data ? (
        <Skeleton h={360} r={20} />
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'minmax(0, 1fr)', gap: 20 }}>
          <p className="muted">
            Currently {fmtDate(res.data.date)}, {time(res.data.startTime)} – {time(res.data.endTime)}.
          </p>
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
              Keep current time
            </Button>
            <Button variant="accent" disabled={slot === null} loading={busy} onClick={save}>
              Move booking
            </Button>
          </div>
        </div>
      )}
    </Modal>
  )
}
