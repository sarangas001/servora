import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { motion } from 'motion/react'
import { AtSign, LockKeyhole } from 'lucide-react'
import { useAuth } from '../../auth/AuthContext'
import { homeFor } from '../../auth/roles'
import { Button, FormError, Input, PasswordInput } from '../../components/ui'
import { useToast } from '../../components/Toast'

export default function Login() {
  const { login } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const [form, setForm] = useState({ email: '', password: '' })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const submit = async (e) => {
    e.preventDefault()
    if (!form.email || !form.password) {
      setError('Enter your email and password.')
      return
    }
    setBusy(true)
    setError(null)
    try {
      const claims = await login(form.email, form.password)
      toast.success('Welcome back')
      navigate(params.get('next') || homeFor(claims.role), { replace: true })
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
          Sign in
        </p>
        <h1>
          Welcome <em className="accent">back.</em>
        </h1>
        <p>Pick up where you left off — your bookings and businesses are waiting.</p>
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
        />
        <PasswordInput
          icon={LockKeyhole}
          autoComplete="current-password"
          placeholder="Your password"
          value={form.password}
          onChange={set('password')}
        />
        <FormError error={error} />
        <Button type="submit" variant="accent" size="lg" block arrow loading={busy}>
          Sign in
        </Button>
      </form>

      <p className="auth-switch">
        <Link to={`/forgot-password${params.get('next') ? `?next=${encodeURIComponent(params.get('next'))}` : ''}`}>Forgot your password?</Link>
      </p>
      <p className="auth-switch">
        New to Servora? <Link to={`/register${params.get('next') ? `?next=${encodeURIComponent(params.get('next'))}` : ''}`}>Create an account</Link>
      </p>
    </motion.div>
  )
}
