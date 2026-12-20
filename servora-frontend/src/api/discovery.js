/**
 * Discovery helpers.
 *
 * Some responses don't carry the record ids the UI needs to link to things
 * (the public business list, the service catalogue), and customers can't list
 * a business's branches directly. These helpers fill the gaps on the client:
 *
 *  - They always try the direct endpoint first and use real ids when present,
 *    so the moment the API returns ids, the probing below stops running.
 *  - Otherwise they look records up by id with the public "get by id" endpoints,
 *    in small batches, and cache what they find for the session.
 *
 * Everything that works around the API lives in this one file.
 */
import * as api from './index'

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

/**
 * Finds existing ids by asking for them one by one.
 * Ids are allocated in blocks of 50 per server start, so each block's start is checked
 * and a block is left after a run of misses.
 */
async function probeIds(fetchOne, { expected = Infinity, blocks = 6, blockSize = 50, chunk = 10, missLimit = 10 } = {}) {
  const found = new Map()
  for (let b = 0; b < blocks; b++) {
    const base = b * blockSize
    let offset = 1
    let misses = 0
    while (offset <= blockSize) {
      const count = Math.min(chunk, blockSize - offset + 1)
      const ids = Array.from({ length: count }, (_, i) => base + offset + i)
      const results = await Promise.all(
        ids.map((id) =>
          fetchOne(id).then(
            (data) => [id, data],
            () => [id, null],
          ),
        ),
      )
      for (const [id, data] of results) {
        if (data) {
          found.set(id, data)
          misses = 0
        } else {
          misses++
        }
      }
      if (found.size >= expected) return found
      if (misses >= missLimit) break
      offset += count
    }
  }
  return found
}

const businessKey = (b) =>
  [b?.name, b?.email, b?.address, b?.phoneNumber].map((v) => (v ?? '').toString().trim().toLowerCase()).join('|')

/** The public business list, with an `id` on every business that could be matched. */
export function publicBusinesses() {
  return cached('businesses', 60_000, async () => {
    const list = (await api.publicApi.businesses()) ?? []
    if (list.every((b) => b.id != null)) return list

    const found = await probeIds((id) => api.business.get(id), { expected: list.length })
    const byKey = new Map()
    for (const [id, data] of found) {
      const k = businessKey(data)
      if (!byKey.has(k)) byKey.set(k, [])
      byKey.get(k).push(id)
    }
    return list.map((b) => ({ ...b, id: b.id ?? byKey.get(businessKey(b))?.shift() ?? null }))
  })
}

/** Every branch the signed-in user can open, keyed by id. */
function allBranches() {
  return cached('branches:all', 5 * 60_000, async () => {
    const found = await probeIds((id) => api.branch.get(id))
    return [...found.values()]
  })
}

/** Branches of one business. Uses the owner endpoint when allowed, otherwise discovery. */
export function branchesOfBusiness(businessId) {
  return cached(`branches:${businessId}`, 5 * 60_000, async () => {
    try {
      const page = await api.business.branches(businessId, { pageNo: 0, size: 100 })
      return page?.content ?? []
    } catch (err) {
      if (err?.status !== 403) throw err
      const all = await allBranches()
      return all.filter((b) => Number(b.businessId) === Number(businessId))
    }
  })
}

/**
 * A branch's services with their ids.
 * The branch carries `serviceIds` and its services endpoint returns the same list in the same order.
 */
export function branchServices(branchId) {
  return cached(`branch-services:${branchId}`, 60_000, async () => {
    const [detail, list] = await Promise.all([api.branch.get(branchId), api.branch.services(branchId)])
    const ids = detail?.serviceIds ?? []
    const services = list?.serviceResponse ?? []
    return services.map((s, i) => ({ ...s, id: s.id ?? ids[i] ?? null }))
  })
}

/** The full service catalogue with ids (business accounts). */
export function servicesWithIds() {
  return cached('services:ids', 30_000, async () => {
    const list = (await api.service.all()) ?? []
    if (list.every((s) => s.id != null)) return list
    const found = await probeIds((id) => api.service.get(id), { expected: list.length })
    return [...found.entries()].map(([id, s]) => ({ ...s, id })).sort((a, b) => a.id - b.id)
  })
}
