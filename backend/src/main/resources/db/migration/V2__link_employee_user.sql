ALTER TABLE users
  ADD COLUMN employee_id BIGINT NULL;

ALTER TABLE users
  ADD CONSTRAINT fk_user_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE;

CREATE UNIQUE INDEX uk_user_employee ON users(employee_id);
