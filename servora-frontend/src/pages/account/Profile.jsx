import { useEffect, useRef, useState } from 'react'
import { Camera, AtSign, CalendarDays, Phone } from 'lucide-react'
import * as api from '../../api'
import { errorMessage } from '../../api/client'
import { useAuth } from '../../auth/AuthContext'
import { Avatar, Badge, Button, ErrorState, FormError, Input, Page, Skeleton, StatusBadge } from '../../components/ui'
import { useToast } from '../../components/Toast'
import { date, toDate, isoDate } from '../../lib/format'

const ROLE_LABEL = { CUSTOMER: 'Customer', BUSINESS: 'Business owner', ADMIN: 'Platform admin', EMPLOYEE: 'Staff' }

function toForm(p) {
  const dob = toDate(p?.dateOfBirth)
  return {
    firstName: p?.firstName ?? '',
    lastName: p?.lastName ?? '',
    email: p?.email ?? '',
    phoneNumber: p?.phoneNumber ?? '',
    dateOfBirth: dob ? isoDate(dob) : '',
  }
}

export default function Profile() {
  const { userId, profile, setProfile, refreshProfile, role } = useAuth()
  const toast = useToast()
  const fileRef = useRef(null)
  const [form, setForm] = useState(() => toForm(profile))
  const [loadError, setLoadError] = useState(null)
  const [saving, setSaving] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (!profile) {
      refreshProfile().then((p) => !p && setLoadError(new Error("Your profile couldn't be loaded.")))
    }
  }, [profile, refreshProfile])

  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => setForm(toForm(profile)), [profile])

  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))
  const dirty = JSON.stringify(form) !== JSON.stringify(toForm(profile))

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    setError(null)
    try {
      const updated = await api.users.update({
        id: userId,
        ...form,
        dateOfBirth: form.dateOfBirth || null,
        role: profile?.role,
        status: profile?.status,
      })
      setProfile((p) => ({ ...p, ...updated }))
      toast.success('Profile saved')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  const upload = async (file) => {
    if (!file) return
    if (!file.type.startsWith('image/')) {
      toast.error('That isn’t an image', 'Choose a JPG, PNG or WebP file.')
      return
    }
    if (file.size > 5 * 1024 * 1024) {
      toast.error('That image is too large', 'The limit is 5 MB.')
      return
    }
    setUploading(true)
    try {
      const updated = await api.users.uploadImage(userId, file)
      setProfile((p) => ({ ...p, ...updated }))
      toast.success('Photo updated')
    } catch (err) {
      toast.error("Couldn't upload the photo", errorMessage(err))
    } finally {
      setUploading(false)
      if (fileRef.current) fileRef.current.value = ''
    }
  }

  if (loadError && !profile) {
    return <ErrorState error={loadError} onRetry={() => (setLoadError(null), refreshProfile())} />
  }

  return (
    <Page>
      <header className="page-head">
        <div>
          <p className="label page-head__eyebrow">Profile</p>
          <h1 className="page-head__title">
            How you <em>appear</em>
          </h1>
          <p className="page-head__sub">Businesses see your name and contact details when you book with them.</p>
        </div>
      </header>

      <div className="profile">
        <aside className="card card--pad profile__card">
          <div className="profile__avatar">
            {profile ? <Avatar profile={profile} size={112} /> : <Skeleton w={112} h={112} r={56} />}
            <button
              type="button"
              className="profile__cam"
              onClick={() => fileRef.current?.click()}
              aria-label="Change photo"
              disabled={uploading}
            >
              {uploading ? <span className="spinner" /> : <Camera />}
            </button>
            <input ref={fileRef} type="file" accept="image/*" hidden onChange={(e) => upload(e.target.files?.[0])} />
          </div>
          <h2 className="profile__name serif">
            {profile ? [profile.firstName, profile.lastName].filter(Boolean).join(' ') || 'Unnamed' : <Skeleton w={160} h={30} />}
          </h2>
          <p className="muted">{profile?.email}</p>
          <div className="profile__badges">
            <Badge tone="ember" plain>
              {ROLE_LABEL[role] ?? 'Member'}
            </Badge>
            <StatusBadge status={profile?.status} />
          </div>
          {profile?.dateOfBirth && (
            <p className="profile__meta">
              <CalendarDays size={15} /> Born {date(profile.dateOfBirth, { day: 'numeric', month: 'long', year: 'numeric' })}
            </p>
          )}
        </aside>

        <form className="card card--pad form-grid" onSubmit={save}>
          <div className="card__head" style={{ marginBottom: 0 }}>
            <div>
              <h2 className="card__title">Personal details</h2>
              <p className="card__sub">Keep these current so businesses can reach you.</p>
            </div>
          </div>
          <div className="form-grid form-grid--2">
            <Input label="First name" value={form.firstName} onChange={set('firstName')} autoComplete="given-name" />
            <Input label="Last name" value={form.lastName} onChange={set('lastName')} autoComplete="family-name" />
          </div>
          <Input
            label="Email"
            type="email"
            icon={AtSign}
            value={form.email}
            onChange={set('email')}
            hint="You'll sign in with this email."
            autoComplete="email"
          />
          <div className="form-grid form-grid--2">
            <Input label="Phone" type="tel" icon={Phone} value={form.phoneNumber} onChange={set('phoneNumber')} autoComplete="tel" />
            <Input label="Date of birth" type="date" icon={CalendarDays} value={form.dateOfBirth} onChange={set('dateOfBirth')} />
          </div>
          <FormError error={error} />
          <div className="form-actions">
            <Button variant="ghost" disabled={!dirty || saving} onClick={() => setForm(toForm(profile))}>
              Discard
            </Button>
            <Button type="submit" variant="accent" disabled={!dirty} loading={saving}>
              Save changes
            </Button>
          </div>
        </form>
      </div>
    </Page>
  )
}
