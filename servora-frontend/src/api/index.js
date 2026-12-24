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
  /** Changes the signed-in user's password; the server checks both fields match. */
  changePassword: (newPassword, confirmPassword) =>
    request('/api/auth/reset-pass', { method: 'POST', body: { newPassword, confirmPassword } }),
}

export const users = {
  get: (id) => request(`/api/users/me/${id}`),
  update: (dto) => request('/api/users/me', { method: 'PUT', body: dto }),
  uploadImage: (id, file) => {
    const form = new FormData()
    form.append('image', file)
    return request(`/api/users/profile/${id}`, { method: 'POST', form })
  },
  activate: (id) => request(`/api/users/active/${id}`, { method: 'PATCH' }),
  deactivate: (id) => request(`/api/users/in-active/${id}`, { method: 'DELETE' }),
  bookings: ({ pageNo = 0, size = 10 } = {}) => request('/api/users/bookings', { params: { pageNo, size } }),
}

export const publicApi = {
  businesses: () => request('/api/public/all-business', { auth: false }),
}

export const business = {
  /** `sort` is sent as the `status` param, which the backend uses as the sort direction. */
  mine: ({ sort = 'desc', pageNo = 0, size = 12 } = {}) =>
    request('/api/business/me', { params: { status: sort, pageNo, size } }),
  get: (id, opts = {}) => request(`/api/business/${id}`, { auth: false, ...opts }),
  create: (dto) => request('/api/business/add', { method: 'POST', body: dto }),
  update: (id, dto) => request(`/api/business/${id}`, { method: 'PUT', body: dto }),
  setStatus: (id, status) => request(`/api/business/${id}/${status}`, { method: 'PATCH' }),
  attachServices: (id, serviceIds) => request(`/api/business/${id}/services`, { method: 'POST', body: serviceIds }),
  services: (id, { sort = 'asc', pageNo = 0, size = 50 } = {}) =>
    request(`/api/business/${id}/services`, { params: { status: sort, pageNo, size }, auth: false }),
  branches: (id, { pageNo = 0, size = 50 } = {}) => request(`/api/business/${id}/branch`, { params: { pageNo, size } }),
  createBranch: (dto) => request('/api/business/branch', { method: 'POST', body: dto }),
  updateBranch: (dto) => request('/api/business/update/branch', { method: 'PUT', body: dto }),
}

export const branch = {
  get: (id) => request(`/api/branch/${id}`),
  services: (id) => request(`/api/branch/${id}/services`, { auth: false }),
}

export const service = {
  all: () => request('/api/service/get-all', { auth: false }),
  get: (id) => request(`/api/service/${id}`),
  create: (dto) => request('/api/service/add', { method: 'POST', body: dto }),
  update: (id, dto) => request(`/api/service/${id}`, { method: 'PUT', body: dto }),
  setStatus: (id, status) => request(`/api/service/${id}/${status}`, { method: 'PATCH' }),
}

export const category = {
  all: () => request('/api/category/get-all', { auth: false }),
  get: (id) => request(`/api/category/get/${id}`),
  create: (dto) => request('/api/category/add', { method: 'POST', body: dto }),
  update: (dto) => request(`/api/category/update/${dto.id}`, { method: 'PATCH', body: dto }),
  remove: (id) => request(`/api/category/${id}`, { method: 'DELETE' }),
}

export const booking = {
  create: (dto) => request('/api/booking/add', { method: 'POST', body: dto }),
  get: (id) => request(`/api/booking/${id}`),
  setStatus: (id, status) => request(`/api/booking/${id}`, { method: 'PATCH', params: { status } }),
  reschedule: (dto) => request('/api/booking/reschedule', { method: 'PUT', body: dto }),
}
