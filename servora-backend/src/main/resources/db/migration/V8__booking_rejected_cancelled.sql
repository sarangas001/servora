-- A business can now reject a booking, and a customer can cancel one.
ALTER TABLE booking MODIFY status
  ENUM('ACCEPTED','CANCELLED','COMPLETED','REJECTED','REQUESTED');
