import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { ArrowLeft, Check, Clock, GitBranch, MapPin, Sparkles, Store } from 'lucide-react'
import * as api from '../api'
import { branchesOfBusiness, branchServices, invalidate } from '../api/discovery'
import { errorMessage } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { Button, Empty, ErrorState, FormError, Skeleton, Textarea } from '../components/ui'
import { useToast } from '../components/Toast'
import Ticket from '../components/Ticket'
import { DayStrip, Slots } from '../components/Schedule'
import { firstBookableDay } from '../lib/schedule'
import { date as fmtDate, duration, fromMinutes, isActive, money, time, toMinutes } from '../lib/format'
import { useAsync } from '../lib/useAsync'

const STEPS = ['Branch', 'Services', 'Time', 'Confirm']
const ease = [0.16, 1, 0.3, 1]

function Stepper({ step, onJump, canJump }) {
  return (
    <ol className="stepper">
      {STEPS.map((s, i) => (
        <li key={s} className={`stepper__item ${i === step ? 'is-current' : ''} ${i < step ? 'is-done' : ''}`}>
          <button type="button" onClick={() => canJump(i) && onJump(i)} disabled={!canJump(i)}>
            <span className="stepper__dot">{i < step ? <Check aria-hidden /> : i + 1}</span>
            <span className="stepper__label">{s}</span>
          </button>
        </li>
      ))}
    </ol>
  )
}

export default function Book() {
  const { businessId } = useParams()
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const toast = useToast()
  const { role } = useAuth()

  const presetBranch = params.get('branch')
  const [step, setStep] = useState(presetBranch ? 1 : 0)
  const [branchId, setBranchId] = useState(presetBranch ? Number(presetBranch) : null)
  const [picked, setPicked] = useState([])
  const [day, setDay] = useState(firstBookableDay)
  const [slot, setSlot] = useState(null)
  const [note, setNote] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState(null)
  const [done, setDone] = useState(null)
  const topRef = useRef(null)

  const biz = useAsync(() => api.business.get(businessId), [businessId])
  const branches = useAsync(() => branchesOfBusiness(businessId), [businessId])
  const services = useAsync(() => (branchId ? branchServices(branchId) : Promise.resolve([])), [branchId])

  // With exactly one branch there's nothing to choose.
  useEffect(() => {
    if (step === 0 && !branchId && branches.data?.length === 1) {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setBranchId(branches.data[0].id)
    }
  }, [branches.data, branchId, step])

  const firstStep = useRef(true)
  useEffect(() => {
    if (firstStep.current) {
      firstStep.current = false
      return
    }
    topRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }, [step])

  const branch = branches.data?.find((b) => Number(b.id) === Number(branchId))
  const chosen = (services.data ?? []).filter((s) => picked.includes(s.id))
  const totalMins = chosen.reduce((sum, s) => sum + (toMinutes(s.duration) ?? 0), 0)
  const totalPrice = chosen.reduce((sum, s) => sum + (Number(s.price) || 0), 0)

  const canJump = (i) => {
    if (done) return false
    if (i === 0) return true
    if (i === 1) return !!branchId
    if (i === 2) return !!branchId && picked.length > 0
    if (i === 3) return !!branchId && picked.length > 0 && slot !== null
    return false
  }

  const toggle = (id) => setPicked((p) => (p.includes(id) ? p.filter((x) => x !== id) : [...p, id]))

  const chooseBranch = (id) => {
    if (id !== branchId) {
      setPicked([])
    }
    setBranchId(id)
    setStep(1)
  }

  const submit = async () => {
    setSubmitting(true)
    setSubmitError(null)
    try {
      const res = await api.booking.create({
        businessId: Number(businessId),
        branchId: Number(branchId),
        date: day,
        startTime: fromMinutes(slot),
        specialNote: note.trim() || null,
        bookingItem: chosen.map((s) => ({ ServiceId: s.id, serviceId: s.id, employeeId: null })),
      })
      invalidate('bookings')
      setDone(res)
      toast.success('You’re booked', res?.reference ? `Reference ${res.reference}` : undefined)
    } catch (err) {
      setSubmitError(errorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }

  const preview = done ?? {
    reference: 'BK ·····',
    businessName: biz.data?.name,
    branchName: branch?.name ?? 'Choose a branch',
    date: slot !== null || step >= 2 ? day : null,
    startTime: slot !== null ? fromMinutes(slot) : null,
    endTime: slot !== null && totalMins ? fromMinutes(slot + totalMins) : null,
    bookingItems: chosen.map((s) => ({ id: s.id, serviceName: s.name, price: s.price })),
  }

  if (biz.error) {
    return (
      <div className="container book">
        <ErrorState title="We couldn't open this business" error={biz.error} onRetry={biz.reload} />
      </div>
    )
  }

  /* ── Success ─────────────────────────────── */
  if (done) {
    return (
      <div className="container book-done">
        <motion.div
          className="book-done__copy"
          initial={{ opacity: 0, y: 16 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8, ease }}
        >
          <span className="book-done__check">
            <Check aria-hidden />
          </span>
          <h1 className="h1">
            You’re <em className="accent">booked.</em>
          </h1>
          <p className="lead">
            {fmtDate(done.date, { weekday: 'long', day: 'numeric', month: 'long' })} at {time(done.startTime)}. Keep the
            reference handy — you can reschedule or cancel from your bookings.
          </p>
          <div className="hero__ctas">
            <Button to="/account/bookings" variant="accent" arrow>
              See my bookings
            </Button>
            <Button to={`/business/${businessId}`} variant="ghost">
              Back to {done.businessName ?? 'business'}
            </Button>
          </div>
        </motion.div>
        <div className="book-done__slot">
          <div className="book-done__printer" aria-hidden />
          <motion.div
            className="book-done__ticket"
            initial={{ y: '-100%', opacity: 0.6 }}
            animate={{ y: 0, opacity: 1 }}
            transition={{ duration: 1.4, ease: [0.65, 0, 0.35, 1], delay: 0.15 }}
          >
            <Ticket booking={done} status={{ label: 'Confirmed', tone: 'ok' }} />
          </motion.div>
        </div>
      </div>
    )
  }

  return (
    <div className="container book" ref={topRef}>
      <Link to={`/business/${businessId}`} className="back-link">
        <ArrowLeft /> {biz.data?.name ?? 'Business'}
      </Link>

      <header className="book__head">
        <h1 className="h1">
          Book at <em className="accent">{biz.loading ? '…' : biz.data?.name}</em>
        </h1>
        {role === 'BUSINESS' && (
          <p className="muted book__note">You’re signed in with a business account. Bookings are usually made from a customer account.</p>
        )}
        {biz.data && !isActive(biz.data.status) && (
          <p className="alert alert--info" style={{ marginTop: 16 }}>
            This business has paused bookings, so the request may be declined.
          </p>
        )}
      </header>

      <Stepper step={step} onJump={setStep} canJump={canJump} />

      <div className="book__layout">
        <div className="book__panel">
          <AnimatePresence mode="wait">
            <motion.section
              key={step}
              initial={{ opacity: 0, x: 24 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -24 }}
              transition={{ duration: 0.4, ease }}
            >
              {/* Step 1: branch */}
              {step === 0 && (
                <>
                  <h2 className="book__q serif">Where would you like to go?</h2>
                  {branches.loading ? (
                    <div className="choice-list">
                      {[0, 1, 2].map((i) => (
                        <Skeleton key={i} h={86} r={18} />
                      ))}
                    </div>
                  ) : branches.error ? (
                    <ErrorState error={branches.error} onRetry={branches.reload} />
                  ) : !branches.data?.length ? (
                    <Empty icon={GitBranch} title="No branches to book at">
                      This business hasn’t opened a branch on Servora yet.
                    </Empty>
                  ) : (
                    <div className="choice-list">
                      {branches.data.map((b) => (
                        <button
                          key={b.id}
                          type="button"
                          className={`choice ${Number(branchId) === Number(b.id) ? 'is-on' : ''}`}
                          onClick={() => chooseBranch(b.id)}
                        >
                          <span className="choice__icon">
                            <Store aria-hidden />
                          </span>
                          <span className="choice__body">
                            <strong>{b.name}</strong>
                            <span>
                              {b.address && (
                                <>
                                  <MapPin aria-hidden /> {b.address}
                                </>
                              )}
                            </span>
                          </span>
                          <span className="choice__side mono">{b.serviceIds?.length ?? 0} services</span>
                        </button>
                      ))}
                    </div>
                  )}
                </>
              )}

              {/* Step 2: services */}
              {step === 1 && (
                <>
                  <h2 className="book__q serif">What are you booking?</h2>
                  <p className="muted book__hint">Pick one or more. Times add up in the order you choose them.</p>
                  {services.loading ? (
                    <div className="choice-list">
                      {[0, 1, 2].map((i) => (
                        <Skeleton key={i} h={78} r={18} />
                      ))}
                    </div>
                  ) : services.error ? (
                    <ErrorState error={services.error} onRetry={services.reload} />
                  ) : !services.data?.length ? (
                    <Empty icon={Sparkles} title="No services at this branch">
                      Try another branch, or check back once the menu is published.
                    </Empty>
                  ) : (
                    <div className="choice-list">
                      {services.data.map((s, i) => {
                        const on = picked.includes(s.id)
                        const unavailable = !isActive(s.status) || s.id == null
                        return (
                          <button
                            key={s.id ?? `x${i}`}
                            type="button"
                            className={`choice choice--check ${on ? 'is-on' : ''}`}
                            onClick={() => toggle(s.id)}
                            disabled={unavailable}
                            aria-pressed={on}
                          >
                            <span className="check" aria-hidden>
                              <Check />
                            </span>
                            <span className="choice__body">
                              <strong>{s.name}</strong>
                              <span>
                                <Clock aria-hidden /> {duration(s.duration)}
                                {s.serviceCategory?.name && ` · ${s.serviceCategory.name}`}
                                {unavailable && ' · Unavailable'}
                              </span>
                            </span>
                            <span className="choice__side mono">{money(s.price)}</span>
                          </button>
                        )
                      })}
                    </div>
                  )}
                </>
              )}

              {/* Step 3: date & time */}
              {step === 2 && (
                <>
                  <h2 className="book__q serif">When suits you?</h2>
                  <p className="muted book__hint">
                    About {duration(fromMinutes(totalMins))} in total. Pick a day, then a start time.
                  </p>
                  <DayStrip
                    value={day}
                    onChange={(d) => {
                      setDay(d)
                      setSlot(null)
                    }}
                  />
                  <Slots dateIso={day} value={slot} onChange={setSlot} length={totalMins} />
                </>
              )}

              {/* Step 4: confirm */}
              {step === 3 && (
                <>
                  <h2 className="book__q serif">Anything they should know?</h2>
                  <div className="review">
                    <div className="review__row">
                      <span className="label">Where</span>
                      <span>
                        {branch?.name}
                        {branch?.address && <span className="muted"> · {branch.address}</span>}
                      </span>
                      <button type="button" onClick={() => setStep(0)}>
                        Change
                      </button>
                    </div>
                    <div className="review__row">
                      <span className="label">What</span>
                      <span>{chosen.map((s) => s.name).join(', ')}</span>
                      <button type="button" onClick={() => setStep(1)}>
                        Change
                      </button>
                    </div>
                    <div className="review__row">
                      <span className="label">When</span>
                      <span>
                        {fmtDate(day, { weekday: 'long', day: 'numeric', month: 'long' })}, {time(fromMinutes(slot))} –{' '}
                        {time(fromMinutes(slot + totalMins))}
                      </span>
                      <button type="button" onClick={() => setStep(2)}>
                        Change
                      </button>
                    </div>
                  </div>
                  <Textarea
                    label="Note for the business"
                    optional
                    placeholder="Allergies, accessibility needs, a stylist you prefer…"
                    value={note}
                    maxLength={250}
                    onChange={(e) => setNote(e.target.value)}
                    hint={`${note.length}/250`}
                  />
                  <div style={{ marginTop: 16 }}>
                    <FormError error={submitError} />
                  </div>
                </>
              )}
            </motion.section>
          </AnimatePresence>

          <div className="book__nav">
            <Button variant="ghost" disabled={step === 0} onClick={() => setStep((s) => s - 1)} icon={ArrowLeft}>
              Back
            </Button>
            {step < 3 ? (
              <Button variant="accent" arrow disabled={!canJump(step + 1)} onClick={() => setStep((s) => s + 1)}>
                {step === 0 ? 'Choose services' : step === 1 ? 'Pick a time' : 'Review'}
              </Button>
            ) : (
              <Button variant="accent" arrow loading={submitting} onClick={submit}>
                Confirm booking · {money(totalPrice)}
              </Button>
            )}
          </div>
        </div>

        <aside className="book__aside" aria-label="Booking summary">
          <p className="label">Your pass</p>
          <div className="book__preview">
            <Ticket booking={preview} status={{ label: 'Draft', tone: 'muted' }} />
          </div>
          <button type="button" className="book__cancel" onClick={() => navigate(`/business/${businessId}`)}>
            Cancel and go back
          </button>
        </aside>
      </div>
    </div>
  )
}
