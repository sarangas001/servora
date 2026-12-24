import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { motion } from 'motion/react'
import { AtSign, LockKeyhole } from 'lucide-react'
import * as api from '../../api'
import { Button, FormError, Input, PasswordInput } from '../../components/ui'
import { useToast } from '../../components/Toast'

function validate(f) {
  const e = {}
  if (!/^\S+@\S+\.\S+$/.test(f.email.trim())) e.email = 'Enter a valid email address.'
  if (f.password.length < 6) e.password = 'Use at least 6 characters.'
  else if (f.password.length > 72) e.password = 'Use 72 characters or fewer.'
  if (f.confirm !== f.password) e.confirm = "The passwords don't match."
  return e
}

export default function ForgotPassword() {
  const toast = useToast()
  const navigate = useNavigate()
  const { search } = useLocation()
  const [form, setForm] = useState({ email: '', password: '', confirm: '' })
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
      await api.auth.forgotPassword(form.email.trim(), form.password)
      toast.success('Password changed', 'Sign in with your new password.')
      navigate(`/login${search}`, { replace: true })
    } catch (err) {
      setError(err)
    } finally {
      setBusy(false)
    }
  }

  return (
    <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}>
      <div className="auth-head">
        <p className="label" style={{ marginBottom: 14 }}>
          Forgot password
        </p>
        <h1>
          Set a new <em className="accent">password.</em>
        </h1>
        <p>Enter your account email and choose a new password.</p>
      </div>

      <form className="form-grid" onSubmit={submit} noValidate>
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
        <PasswordInput
          label="New password"
          icon={LockKeyhole}
          autoComplete="new-password"
          value={form.password}
          onChange={set('password')}
          error={errors.password}
        />
        <PasswordInput
          label="Confirm new password"
          icon={LockKeyhole}
          autoComplete="new-password"
          value={form.confirm}
          onChange={set('confirm')}
          error={errors.confirm}
        />
        <FormError error={error} />
        <Button type="submit" variant="accent" size="lg" block arrow loading={busy}>
          Change password
        </Button>
      </form>

      <p className="auth-switch">
        Remembered it? <Link to={`/login${search}`}>Sign in</Link>
      </p>
    </motion.div>
  )
}
