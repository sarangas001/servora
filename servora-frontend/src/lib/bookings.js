/** How each booking status is shown. `tone` picks the ticket__status colour. */
export const BOOKING_STATUS = {
  REQUESTED: { label: 'Requested', tone: 'muted' },
  ACCEPTED: { label: 'Accepted', tone: 'ok' },
  COMPLETED: { label: 'Completed', tone: 'past' },
}

export const bookingStatus = (status) => BOOKING_STATUS[status] ?? { label: status ?? 'Unknown', tone: 'muted' }
