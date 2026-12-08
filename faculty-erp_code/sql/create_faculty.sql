CREATE DATABASE IF NOT EXISTS academic_erp_faculty;
USE academic_erp_faculty;

CREATE TABLE departments (
  id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  name     VARCHAR(100) NOT NULL UNIQUE,
  capacity INT NOT NULL
);

-- employee_id is the business primary key (as in the ER diagram) and is EDITABLE,
-- so every table that references it uses ON UPDATE CASCADE.
CREATE TABLE employees (
  employee_id     VARCHAR(20)  PRIMARY KEY,
  first_name      VARCHAR(50)  NOT NULL,
  last_name       VARCHAR(50)  NOT NULL,
  email           VARCHAR(100) NOT NULL UNIQUE,
  title           VARCHAR(50)  NOT NULL,
  photograph_path VARCHAR(255),                       -- path only, NOT a blob
  department_id   BIGINT       NOT NULL,
  CONSTRAINT fk_emp_dept FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE courses (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  course_code VARCHAR(10)  NOT NULL UNIQUE,
  name        VARCHAR(100) NOT NULL,
  credits     INT          NOT NULL,
  capacity    INT          NOT NULL
);

CREATE TABLE course_schedule (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  course_id   BIGINT      NOT NULL,
  day_of_week VARCHAR(3)  NOT NULL,
  start_time  TIME        NOT NULL,
  end_time    TIME        NOT NULL,
  room        VARCHAR(20) NOT NULL,
  building    VARCHAR(50) NOT NULL,
  CONSTRAINT fk_sched_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

CREATE TABLE faculty_courses (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  faculty_id VARCHAR(20) NOT NULL,
  course_id  BIGINT      NOT NULL,
  CONSTRAINT uq_faculty_course UNIQUE (faculty_id, course_id),
  CONSTRAINT fk_fc_faculty FOREIGN KEY (faculty_id) REFERENCES employees(employee_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_fc_course  FOREIGN KEY (course_id)  REFERENCES courses(id) ON DELETE CASCADE
);

CREATE TABLE employee_salary (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_id  VARCHAR(20)   NOT NULL,
  payment_date DATE          NOT NULL,
  amount       DECIMAL(12,2) NOT NULL,
  description  VARCHAR(200),
  -- financial history must survive: id changes propagate, deletes are blocked
  CONSTRAINT fk_sal_emp FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE app_user (
  id    BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(100) NOT NULL UNIQUE,
  role  VARCHAR(10)  NOT NULL                         -- ADMIN / USER
);
