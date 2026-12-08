USE academic_erp_faculty;
-- CHANGE the three emails to your real Google accounts (admin + two faculty)
INSERT INTO app_user(email, role) VALUES
 ('your.admin@gmail.com','ADMIN'),
 ('faculty1@gmail.com','USER'),
 ('faculty2@gmail.com','USER');

INSERT INTO departments(name, capacity) VALUES ('Faculty',50),('Accounts',10),('Admin',10);

INSERT INTO employees(employee_id, first_name, last_name, email, title, department_id) VALUES
 ('EMP1001','Anita','Rao','faculty1@gmail.com','Professor',(SELECT id FROM departments WHERE name='Faculty')),
 ('EMP1002','Vikram','Iyer','faculty2@gmail.com','Associate Professor',(SELECT id FROM departments WHERE name='Faculty')),
 ('EMP1003','Meera','Nair','meera.nair@example.com','Assistant Professor',(SELECT id FROM departments WHERE name='Faculty'));

INSERT INTO courses(course_code,name,credits,capacity) VALUES
 ('CS101','Programming',4,60),('CS102','Data Structures',4,60),('CS201','Algorithms',4,50),
 ('CS202','Databases',4,50),('CS203','Operating Systems',4,50),('MA101','Discrete Maths',3,60);

-- deliberate clashes: CS101/CS102 (Mon) and CS201/MA101 (Tue)
INSERT INTO course_schedule(course_id,day_of_week,start_time,end_time,room,building) VALUES
 ((SELECT id FROM courses WHERE course_code='CS101'),'Mon','09:00','10:30','A101','Main'),
 ((SELECT id FROM courses WHERE course_code='CS102'),'Mon','10:00','11:30','A102','Main'),
 ((SELECT id FROM courses WHERE course_code='CS201'),'Tue','09:00','10:30','A101','Main'),
 ((SELECT id FROM courses WHERE course_code='MA101'),'Tue','10:00','11:30','A103','Main'),
 ((SELECT id FROM courses WHERE course_code='CS202'),'Wed','11:00','12:30','B201','Annex'),
 ((SELECT id FROM courses WHERE course_code='CS203'),'Thu','14:00','15:30','B202','Annex'),
 ((SELECT id FROM courses WHERE course_code='CS203'),'Fri','14:00','15:30','B202','Annex');

INSERT INTO faculty_courses(faculty_id, course_id) VALUES
 ('EMP1001',(SELECT id FROM courses WHERE course_code='CS101')),
 ('EMP1001',(SELECT id FROM courses WHERE course_code='CS201')),
 ('EMP1002',(SELECT id FROM courses WHERE course_code='CS202')),
 ('EMP1003',(SELECT id FROM courses WHERE course_code='CS203'));

INSERT INTO employee_salary(employee_id,payment_date,amount,description) VALUES
 ('EMP1001','2026-09-30',120000.00,'September salary'),
 ('EMP1001','2026-10-31',120000.00,'October salary'),
 ('EMP1001','2026-11-30',125000.00,'November salary'),
 ('EMP1002','2026-11-30',98000.00,'November salary');
