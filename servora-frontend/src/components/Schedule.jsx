import { useMemo } from 'react'
import { fromMinutes, isoDate, time } from '../lib/format'

import { CLOSE, OPEN, SLOT } from '../lib/schedule'

export function DayStrip({ value, onChange }) {
  const days = useMemo(() => {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    return Array.from({ length: 21 }, (_, i) => new Date(today.getTime() + i * 86400000))
  }, [])
  return (
    <div className="days" role="listbox" aria-label="Choose a date">
      {days.map((d, i) => {
        const iso = isoDate(d)
        const on = iso === value
        return (
          <button
            key={iso}
            type="button"
            role="option"
            aria-selected={on}
            className={`day ${on ? 'is-on' : ''}`}
            onClick={() => onChange(iso)}
          >
            <span className="day__dow">{i === 0 ? 'Today' : d.toLocaleDateString(undefined, { weekday: 'short' })}</span>
            <span className="day__num serif">{d.getDate()}</span>
            <span className="day__mon">{d.toLocaleDateString(undefined, { month: 'short' })}</span>
          </button>
        )
      })}
    </div>
  )
}

export function Slots({ dateIso, value, onChange, length }) {
  const now = new Date()
  const isToday = dateIso === isoDate(now)
  const nowMins = now.getHours() * 60 + now.getMinutes()
  const groups = [
    { name: 'Morning', from: OPEN, to: 12 * 60 },
    { name: 'Afternoon', from: 12 * 60, to: 17 * 60 },
    { name: 'Evening', from: 17 * 60, to: CLOSE },
  ]
  return (
    <div className="slots">
      {groups.map((g) => {
        const slots = []
        for (let m = g.from; m < g.to; m += SLOT) slots.push(m)
        return (
          <div key={g.name} className="slots__group">
            <span className="label">{g.name}</span>
            <div className="slots__grid">
              {slots.map((m) => {
                const past = isToday && m <= nowMins + 15
                const tooLate = m + length > 23 * 60 + 59
                return (
                  <button
                    key={m}
                    type="button"
                    className={`slot ${value === m ? 'is-on' : ''}`}
                    disabled={past || tooLate}
                    onClick={() => onChange(m)}
                    aria-pressed={value === m}
                  >
                    {time(fromMinutes(m))}
                  </button>
                )
              })}
            </div>
          </div>
        )
      })}
    </div>
  )
}

