-- 1. payment.status used to hold Status (0 = ACTIVE, 1 = INACTIVE).
--    It now holds PaymentStatus (0 = PENDING, 1 = PAID, 2 = FAILED).
--    Old payments were always saved as ACTIVE, which meant "paid".
UPDATE payment SET status = 1 WHERE status = 0;
ALTER TABLE payment ADD CONSTRAINT payment_chk_status CHECK (status BETWEEN 0 AND 2);

-- 2. The overlap check and the business booking list both search by branch and date.
CREATE INDEX idx_booking_branch_date ON booking (branch_id, date);
