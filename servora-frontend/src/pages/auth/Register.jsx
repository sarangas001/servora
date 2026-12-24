import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { motion } from 'motion/react'
import { AtSign, CalendarDays, Check, Phone, Store, UserRound } from 'lucide-react'
import { useAuth } from '../../auth/AuthContext'
import { homeFor } from '../../auth/roles'
import { Button, FormError, Input, PasswordInput } from '../../components/ui'
import { useToast } from '../../components/Toast'

const ROLES = [
  { value: 'customer', title: 'I want to book', text: 'Find businesses and manage appointments.', icon: UserRound },
  { value: 'business', title: 'I run a business', text: 'List services, branches and take bookings.', icon: Store },
]

function validate(f) {
  const e = {}
  if (!f.firstName.trim()) e.firstName = 'Add your first name.'
  if (!f.lastName.trim()) e.lastName = 'Add your last name.'
  if (!/^\S+@\S+\.\S+$/.test(f.email.trim())) e.email = 'Enter a valid email address.'
  if (!f.phoneNumber.trim()) e.phoneNumber = 'Add a phone number.'
  if (!f.dateOfBirth) e.dateOfBirth = 'Add your date of birth.'
  if (f.password.length < 6) e.password = 'Use at least 6 characters.'
  else if (f.password.length > 72) e.password = 'Use 72 characters or fewer.'
  if (f.confirm !== f.password) e.confirm = "The passwords don't match."
  return e
}

export default function Register() {
  const { register } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const [form, setForm] = useState({
    role: params.get('role') === 'business' ? 'business' : 'customer',
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    dateOfBirth: '',
    password: '',
    confirm: '',
  })
  const [errors, setErrors] = useState({})
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const set = (k) => (e) => {
    setForm((f) => ({ ...f, [k]: e.target.value }))
    if (errors[k]) setErrors((x) => ({ ...x, [k]: undefined }))
  }

  const submit = async (e) => {
    e.preventDefault()
    const v = validate(form)
    setErrors(v)
    if (Object.keys(v).length) return
    setBusy(true)
    setError(null)
    try {
      const dto = { ...form }
      delete dto.confirm
      const claims = await register({ ...dto, email: dto.email.trim() })
      toast.success('Account created', 'Welcome to Servora.')
      navigate(params.get('next') || homeFor(claims.role), { replace: true })
    } catch (err) {
      setError(err)
    } finally {
      setBusy(false)
    }
  }

  const today = new Date().toISOString().slice(0, 10)

  return (
    <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}>
      <div className="auth-head">
        <p className="label" style={{ marginBottom: 14 }}>
          Create account
        </p>
        <h1>
          Let’s get you <em className="accent">set up.</em>
        </h1>
        <p>It takes a minute. You can book or start listing straight after.</p>
      </div>

      <form className="form-grid" onSubmit={submit} noValidate>
        <div className="role-pick" role="radiogroup" aria-label="Account type">
          {ROLES.map((r) => {
            const on = form.role === r.value
            return (
              <button
                key={r.value}
                type="button"
                role="radio"
                aria-checked={on}
                className={`role-pick__opt ${on ? 'is-on' : ''}`}
                onClick={() => setForm((f) => ({ ...f, role: r.value }))}
              >
                <span className="role-pick__icon">
                  <r.icon aria-hidden />
                </span>
                <strong>{r.title}</strong>
                <span>{r.text}</span>
                <span className="role-pick__tick" aria-hidden>
                  <Check />
                </span>
              </button>
            )
          })}
        </div>

        <div className="form-grid form-grid--2">
          <Input label="First name" autoComplete="given-name" value={form.firstName} onChange={set('firstName')} error={errors.firstName} />
          <Input label="Last name" autoComplete="family-name" value={form.lastName} onChange={set('lastName')} error={errors.lastName} />
        </div>
        <Input
          label="Email"
          type="email"
          icon={AtSign}
          autoComplete="email"
          placeholder="you@example.com"
          value={form.email}
          onChange={set('email')}
          error={errors.email}
        />
        <div className="form-grid form-grid--2">
          <Input
            label="Phone"
            type="tel"
            icon={Phone}
            autoComplete="tel"
            placeholder="+94 77 123 4567"
            value={form.phoneNumber}
            onChange={set('phoneNumber')}
            error={errors.phoneNumber}
          />
          <Input
            label="Date of birth"
            type="date"
            icon={CalendarDays}
            max={today}
            value={form.dateOfBirth}
            onChange={set('dateOfBirth')}
            error={errors.dateOfBirth}
          />
        </div>
        <div className="form-grid form-grid--2">
          <PasswordInput autoComplete="new-password" value={form.password} onChange={set('password')} error={errors.password} />
          <PasswordInput label="Confirm password" autoComplete="new-password" value={form.confirm} onChange={set('confirm')} error={errors.confirm} />
        </div>

        <FormError error={error} />

        <Button type="submit" variant="accent" size="lg" block arrow loading={busy}>
          {form.role === 'business' ? 'Create business account' : 'Create account'}
        </Button>
      </form>

      <p className="auth-switch">
        Already have an account? <Link to="/login">Sign in</Link>
      </p>
    </motion.div>
  )
}
