ALTER TABLE booking DROP CHECK booking_chk_1;
ALTER TABLE booking RENAME COLUMN user_id TO customer_id;
ALTER TABLE booking ADD COLUMN total_price DOUBLE;
ALTER TABLE booking ADD COLUMN status_new ENUM('ACCEPTED','COMPLETED','REQUESTED');
-- You decide what old 0 (ACTIVE) and 1 (INACTIVE) mean:
UPDATE booking SET status_new = IF(status = 0, 'REQUESTED', 'COMPLETED') WHERE status IS NOT NULL;
ALTER TABLE booking DROP COLUMN status;
ALTER TABLE booking RENAME COLUMN status_new TO status;

CREATE TABLE booking_service (
  booking_id INT NOT NULL, service_id INT NOT NULL,
  FOREIGN KEY (booking_id) REFERENCES booking(id),
  FOREIGN KEY (service_id) REFERENCES bservice(id));
INSERT INTO booking_service SELECT booking_id, service_id FROM booking_item
  WHERE booking_id IS NOT NULL AND service_id IS NOT NULL;
UPDATE booking b SET total_price =
  (SELECT SUM(price) FROM booking_item i WHERE i.booking_id = b.id);

CREATE TABLE employee_branch_list (
  employee_id INT NOT NULL, branch_list_id INT NOT NULL,
  FOREIGN KEY (employee_id) REFERENCES employee(id),
  FOREIGN KEY (branch_list_id) REFERENCES branch(id));

CREATE TABLE payment (
  id INT NOT NULL PRIMARY KEY, amount DOUBLE, status TINYINT,
  paid_at DATETIME(6), booking_id INT UNIQUE,
  FOREIGN KEY (booking_id) REFERENCES booking(id));
CREATE TABLE payment_seq (next_val BIGINT);
INSERT INTO payment_seq VALUES (1);

ALTER TABLE branch ADD COLUMN status TINYINT DEFAULT 0;