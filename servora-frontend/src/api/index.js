import { request } from './client'

/* One function per backend endpoint. Paths, verbs and params mirror the Spring controllers. */

export const auth = {
  register: (dto) => request('/api/auth/register', { method: 'POST', body: dto, auth: false }),
  login: (email, password) =>
    request('/api/auth/login', { method: 'POST', body: { email, password }, auth: false }),
  logout: () => request('/api/auth/logout', { method: 'POST' }),
  /** Sets a new password for a signed-out user. The server doesn't verify who is asking yet. */
  forgotPassword: (email, newPassword) =>
    request('/api/auth/forget-pass', { method: 'POST', body: { email, newPassword }, auth: false }),
  /** Changes the signed-in user's password; the server checks the current one and that both new ones match. */
  changePassword: (currentPassword, newPassword, confirmPassword) =>
    request('/api/auth/reset-pass', { method: 'POST', body: { currentPassword, newPassword, confirmPassword } }),
}

export const users = {
  get: (id) => request(`/api/users/me/${id}`),
  update: (dto) => request('/api/users/me', { method: 'PUT', body: dto }),
  uploadImage: (id, file) => {
    const form = new FormData()
    form.append('image', file)
    return request(`/api/users/profile/${id}`, { method: 'POST', form })
  },
  activate: (id) => request(`/api/users/admin/active/${id}`, { method: 'PATCH' }),
  deactivate: (id) => request(`/api/users/in-active/${id}`, { method: 'DELETE' }),
}

export const business = {
  /* Public: active businesses only. At most 50 per page. */
  all: ({ pageNo = 0, size = 50 } = {}) => request('/api/business/all', { params: { pageNo, size }, auth: false }),
  /** One active business with its branches and their services. */
  get: (id) => request(`/api/business/get/${id}`, { auth: false }),

  /* Owner */
  mine: () => request('/api/business/own/all'),
  /** Answers 404 while the business is paused; `ownBusiness` in discovery.js handles that. */
  getOwn: (id) => request(`/api/business/own/${id}`),
  create: (dto) => request('/api/business/own/add', { method: 'POST', body: dto }),
  /** Answers with a message, not the updated business. */
  update: (id, dto) => request(`/api/business/own/${id}`, { method: 'PUT', body: dto }),
  setStatus: (id, status) => request(`/api/business/${id}/${status}`, { method: 'PATCH' }),
  branches: (id, { pageNo = 0, size = 50 } = {}) => request(`/api/business/${id}/branch`, { params: { pageNo, size } }),
  /** The server requires an `id` even for a new branch, then ignores it. */
  createBranch: (dto) => request('/api/business/own/add/branch', { method: 'POST', body: { id: 0, ...dto } }),
  updateBranch: (dto) => request('/api/business/update/branch', { method: 'PUT', body: dto }),
}

export const branch = {
  get: (id) => request(`/api/branch/${id}`),
  services: (id) => request(`/api/branch/${id}/services`, { auth: false }),
}

export const service = {
  /** Active services, for everyone. */
  all: () => request('/api/service/get-all', { auth: false }),
  /* Admin */
  adminAll: () => request('/api/service/admin/get-all'),
  create: (dto) => request('/api/service/admin/add', { method: 'POST', body: dto }),
  update: (id, dto) => request(`/api/service/admin/${id}`, { method: 'PUT', body: dto }),
  setStatus: (id, status) => request(`/api/service/admin/${id}/${status}`, { method: 'PATCH' }),
}

export const category = {
  all: () => request('/api/category/get-all', { auth: false }),
  get: (id) => request(`/api/category/get/${id}`),
  /* Admin */
  create: (dto) => request('/api/category/admin/add', { method: 'POST', body: dto }),
  update: (dto) => request(`/api/category/admin/update/${dto.id}`, { method: 'PATCH', body: dto }),
  remove: (id) => request(`/api/category/admin/${id}`, { method: 'DELETE' }),
}

/*
 * REQUESTED → ACCEPTED → COMPLETED, then the customer pays.
 * The business can reject a REQUESTED booking. The customer can cancel until it is COMPLETED.
 */
export const booking = {
  /* Customer */
  /** Answers with the booking reference as plain text. */
  create: (dto) => request('/api/booking/customer/add', { method: 'POST', body: dto }),
  mine: () => request('/api/booking/customer/get-all'),
  get: (id) => request(`/api/booking/customer/get/${id}`),
  /** The server sets the amount, status and time itself. */
  pay: (id) => request(`/api/booking/customer/pay/${id}`, { method: 'POST' }),
  cancel: (id) => request(`/api/booking/customer/${id}/cancel`, { method: 'PATCH' }),
  /** Only while REQUESTED. Takes `{ date, startTime }`; the server works out the end time. */
  reschedule: (id, dto) => request(`/api/booking/customer/${id}/reschedule`, { method: 'PATCH', body: dto }),

  /* Business owner */
  /** `status` and `date` (yyyy-mm-dd) are optional filters. At most 50 per page. */
  forBranch: (branchId, { status, date, pgNo = 0, size = 10 } = {}) =>
    request(`/api/booking/business/${branchId}`, { params: { status, date, pgNo, size } }),
  setStatus: (id, status) => request(`/api/booking/business/${id}`, { method: 'PATCH', params: { status } }),
}
