/** How each booking status is shown. `tone` picks the ticket__status colour. */
export const BOOKING_STATUS = {
  REQUESTED: { label: 'Requested', tone: 'muted' },
  ACCEPTED: { label: 'Accepted', tone: 'ok' },
  COMPLETED: { label: 'Completed', tone: 'past' },
  REJECTED: { label: 'Rejected', tone: 'danger' },
  CANCELLED: { label: 'Cancelled', tone: 'muted' },
}

/** Rejected by the business or cancelled by the customer: nothing more can happen to it. */
export const isCalledOff = (status) => status === 'REJECTED' || status === 'CANCELLED'

export const bookingStatus = (status) => BOOKING_STATUS[status] ?? { label: status ?? 'Unknown', tone: 'muted' }
