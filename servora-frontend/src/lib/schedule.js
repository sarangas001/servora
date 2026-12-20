import { isoDate } from './format'

/** Bookable hours shown in the time picker (minutes since midnight). */
export const OPEN = 8 * 60
export const CLOSE = 20 * 60
export const SLOT = 30

/** Today, unless the last slot has already passed — then tomorrow. */
export function firstBookableDay() {
  const now = new Date()
  const mins = now.getHours() * 60 + now.getMinutes()
  if (mins + 15 < CLOSE - SLOT) return isoDate(now)
  return isoDate(new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1))
}
