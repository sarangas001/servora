/**
 * Helpers that combine endpoints or fill in fields the responses leave out,
 * so pages can work with one consistent shape.
 */
import * as api from './index'
import { tokenStore } from './client'

const memo = new Map()

function cached(key, ttlMs, fn) {
  const hit = memo.get(key)
  if (hit && Date.now() - hit.at < ttlMs) return hit.promise
  const promise = fn().catch((err) => {
    memo.delete(key)
    throw err
  })
  memo.set(key, { at: Date.now(), promise })
  return promise
}

export function invalidate(prefix) {
  for (const key of memo.keys()) if (key.startsWith(prefix)) memo.delete(key)
}

/** Every active business. The endpoint only returns active ones, so it sends no status. */
export function publicBusinesses() {
  return cached('businesses', 60_000, async () => {
    const all = []
    let pageNo = 0
    let totalPages = 1
    while (pageNo < totalPages) {
      const page = await api.business.all({ pageNo })
      all.push(...(page?.content ?? []))
      totalPages = page?.totalPages ?? 0
      pageNo++
    }
    return all.map((b) => ({ ...b, status: 'ACTIVE' }))
  })
}

/** One active business with its branches and services. */
export function publicBusiness(id) {
  return cached(`business:${id}`, 60_000, async () => ({ ...(await api.business.get(id)), status: 'ACTIVE' }))
}

/**
 * Branches of an active business: { id, name, services, address?, phoneNumber? }.
 * The address and phone come from an endpoint that needs a signed-in user.
 */
export function branchesOfBusiness(businessId) {
  const signedIn = !!tokenStore.get()
  return cached(`branches:${businessId}:${signedIn}`, 60_000, async () => {
    const biz = await publicBusiness(businessId)
    return Promise.all(
      (biz.branchServiceList ?? []).map(async (b) => {
        const contact = signedIn ? await api.branch.get(b.id).catch(() => null) : null
        return {
          id: b.id,
          name: b.name,
          services: b.serviceResponse ?? [],
          address: contact?.address,
          phoneNumber: contact?.phoneNumber,
        }
      }),
    )
  })
}

/** Lists each service once, however many branches offer it. */
export function menuOf(branches) {
  const byId = new Map()
  for (const b of branches) for (const s of b.services) byId.set(s.id, s)
  return [...byId.values()]
}

/** Every branch of one of the owner's businesses. The server allows at most 50 per page. */
export async function allBranches(businessId) {
  const all = []
  let pageNo = 0
  let totalPages = 1
  while (pageNo < totalPages) {
    const page = await api.business.branches(businessId, { pageNo, size: 50 })
    all.push(...(page?.content ?? []))
    totalPages = page?.totalPages ?? 0
    pageNo++
  }
  return all
}

/** The menu across an owner's branches. Works while the business is paused too. */
export async function ownMenu(businessId) {
  const branches = await allBranches(businessId)
  const lists = await Promise.all(branches.map((b) => api.branch.services(b.id)))
  return menuOf(lists.map((l) => ({ services: l?.serviceResponse ?? [] })))
}

/**
 * One of the owner's businesses, with a status.
 * The detail endpoint only finds active businesses, so a 404 for one that is in the owner's list means it's paused.
 */
export async function ownBusiness(id) {
  try {
    return { ...(await api.business.getOwn(id)), status: 'ACTIVE' }
  } catch (err) {
    if (err?.status !== 404) throw err
    const paused = ((await api.business.mine()) ?? []).find((b) => Number(b.id) === Number(id))
    if (!paused) throw err
    return { ...paused, status: 'INACTIVE' }
  }
}

/** All of the owner's businesses with their status, newest first. */
export async function ownBusinesses() {
  const list = (await api.business.mine()) ?? []
  const full = await Promise.all(
    list.map((b) =>
      api.business.getOwn(b.id).then(
        () => ({ ...b, status: 'ACTIVE' }),
        (err) => {
          if (err?.status !== 404) throw err
          return { ...b, status: 'INACTIVE' }
        },
      ),
    ),
  )
  return full.sort((a, b) => b.id - a.id)
}
