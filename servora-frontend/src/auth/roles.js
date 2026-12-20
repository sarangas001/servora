export function homeFor(role) {
  if (role === 'BUSINESS') return '/studio'
  if (role === 'CUSTOMER') return '/account/bookings'
  return '/account/profile'
}
