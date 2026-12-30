import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { KeyRound, LockKeyhole, PowerOff } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { useAuth } from '../../auth/AuthContext'
import { Button, ConfirmDialog, FormError, Page, PasswordInput } from '../../components/ui'
import { useToast } from '../../components/Toast'

export default function Settings() {
  const { userId, signOutLocal } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [pw, setPw] = useState({ current: '', next: '', confirm: '' })
  const [pwErr, setPwErr] = useState(null)
  const [pwBusy, setPwBusy] = useState(false)
  const [confirmOff, setConfirmOff] = useState(false)
  const [offBusy, setOffBusy] = useState(false)

  const changePassword = async (e) => {
    e.preventDefault()
    if (pw.next.length < 6) return setPwErr('Use at least 6 characters.')
    if (pw.next.length > 72) return setPwErr('Use 72 characters or fewer.')
    if (pw.next !== pw.confirm) return setPwErr("The passwords don't match.")
    setPwBusy(true)
    setPwErr(null)
    try {
      await api.auth.changePassword(pw.current, pw.next, pw.confirm)
      // The server cancels every token on a password change, including this one.
      signOutLocal()
      toast.success('Password changed', 'Sign in with your new password.')
      navigate('/login')
    } catch (err) {
      setPwErr(errorMessage(err))
    } finally {
      setPwBusy(false)
    }
  }

  const deactivate = async () => {
    setOffBusy(true)
    try {
      await api.users.deactivate(userId)
      signOutLocal()
      toast.info('Account deactivated', 'Ask support if you want it back.')
      navigate('/')
    } catch (err) {
      toast.error("Couldn't deactivate", errorMessage(err))
      setOffBusy(false)
    }
  }

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Settings</p>
          <h1 className="page-head__title">
            Security & <em>account</em>
          </h1>
        </div>
      </header>

      <div className="settings">
        <section className="card card--pad settings__row">
          <div className="settings__intro">
            <span className="settings__icon">
              <KeyRound />
            </span>
            <div>
              <h2 className="card__title">Password</h2>
              <p className="card__sub">Pick something long that you don't use anywhere else.</p>
            </div>
          </div>
          <form className="form-grid" onSubmit={changePassword}>
            <PasswordInput
              label="Current password"
              icon={LockKeyhole}
              autoComplete="current-password"
              value={pw.current}
              onChange={(e) => setPw((p) => ({ ...p, current: e.target.value }))}
            />
            <div className="form-grid form-grid--2">
              <PasswordInput
                label="New password"
                icon={LockKeyhole}
                autoComplete="new-password"
                value={pw.next}
                onChange={(e) => setPw((p) => ({ ...p, next: e.target.value }))}
              />
              <PasswordInput
                label="Confirm new password"
                icon={LockKeyhole}
                autoComplete="new-password"
                value={pw.confirm}
                onChange={(e) => setPw((p) => ({ ...p, confirm: e.target.value }))}
              />
            </div>
            <FormError error={pwErr} />
            <div className="form-actions">
              <Button type="submit" variant="accent" loading={pwBusy} disabled={!pw.current || !pw.next || !pw.confirm}>
                Update password
              </Button>
            </div>
          </form>
        </section>

        <section className="card card--pad settings__row settings__danger">
          <div className="settings__intro">
            <span className="settings__icon settings__icon--danger">
              <PowerOff />
            </span>
            <div>
              <h2 className="card__title">Deactivate account</h2>
              <p className="card__sub">You'll be signed out and won't be able to sign in until the account is reactivated.</p>
            </div>
          </div>
          <div className="form-actions">
            <Button variant="danger" onClick={() => setConfirmOff(true)}>
              Deactivate my account
            </Button>
          </div>
        </section>
      </div>

      <ConfirmDialog
        open={confirmOff}
        onClose={() => setConfirmOff(false)}
        onConfirm={deactivate}
        busy={offBusy}
        title="Deactivate your account?"
        confirmLabel="Deactivate"
      >
        You'll be signed out straight away. Your bookings and businesses stay on record.
      </ConfirmDialog>
    </Page>
  )
}
