-- 1. Booking.user: OneToOne → ManyToOne (allow many bookings per user)
--    MySQL won't drop an index a foreign key depends on,
--    so add a normal index first, then drop the unique one.
CREATE INDEX idx_booking_user_id ON booking (user_id);
ALTER TABLE booking DROP INDEX UKjx9a9qmksuasu3taidjqyp0co;

-- 2. BookingItem.service: OneToOne → ManyToOne
CREATE INDEX idx_booking_item_service_id ON booking_item (service_id);
ALTER TABLE booking_item DROP INDEX UKy8xt0a3fxkdgs1g97nv78fxx;

-- 3. Copy links from the extra join table into booking_item.booking_id (if any are missing)
UPDATE booking_item bi
JOIN booking_booking_items bbi ON bbi.booking_items_id = bi.id
SET bi.booking_id = bbi.booking_id
WHERE bi.booking_id IS NULL;

-- 4. Remove the extra join table
DROP TABLE booking_booking_items;