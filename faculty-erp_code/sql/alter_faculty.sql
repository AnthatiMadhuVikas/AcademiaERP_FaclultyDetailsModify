USE academic_erp_faculty;
ALTER TABLE courses         ADD CONSTRAINT chk_course_credits CHECK (credits BETWEEN 1 AND 6);
ALTER TABLE course_schedule ADD CONSTRAINT chk_sched_time     CHECK (end_time > start_time);
ALTER TABLE employee_salary ADD CONSTRAINT chk_salary_amount  CHECK (amount > 0);
ALTER TABLE app_user        ADD CONSTRAINT chk_role           CHECK (role IN ('ADMIN','USER'));
ALTER TABLE employees       ADD CONSTRAINT chk_emp_email      CHECK (email LIKE '%@%');
-- audit column: when was this employee row last modified
ALTER TABLE employees ADD COLUMN updated_at TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
CREATE INDEX idx_fc_course  ON faculty_courses(course_id);
CREATE INDEX idx_emp_dept   ON employees(department_id);
