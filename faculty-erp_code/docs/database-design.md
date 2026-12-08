# Database design for 3.2 Faculty Details Modify

## Conceptual design (class diagram) - paste into https://mermaid.live to export PNG for the PDF
```mermaid
classDiagram
  class Department { +Long id +String name +int capacity }
  class Employee { +String employeeId +String firstName +String lastName +String email +String title +String photographPath }
  class Course { +Long id +String courseCode +String name +int credits +int capacity }
  class CourseSchedule { +Long id +String dayOfWeek +Time startTime +Time endTime +String room +String building }
  class FacultyCourse { +Long id }
  class EmployeeSalary { +Long id +Date paymentDate +Decimal amount +String description }
  class AppUser { +Long id +String email +Role role }
  Department "1" --> "0..*" Employee : employs
  Employee "1" --> "0..*" FacultyCourse : teaches
  Course "1" --> "0..*" FacultyCourse : taught by
  Course "1" *-- "1..*" CourseSchedule : scheduled at
  Employee "1" --> "0..*" EmployeeSalary : paid
  Employee "1" .. "0..1" AppUser : logs in as (email)
```

## Logical design (OR mapping)
| Class | Table | Mapping notes |
|---|---|---|
| Department | departments | PK id (auto) |
| Employee | employees | PK employee_id (business key, editable); FK department_id |
| Course | courses | PK id; course_code UNIQUE |
| CourseSchedule | course_schedule | FK course_id (1 course : many slots), ON DELETE CASCADE |
| FacultyCourse (M:N Employee-Course) | faculty_courses | FK faculty_id -> employees.employee_id ON UPDATE CASCADE; FK course_id; UNIQUE(faculty_id, course_id) |
| EmployeeSalary | employee_salary | FK employee_id ON UPDATE CASCADE, ON DELETE RESTRICT |
| AppUser | app_user | email UNIQUE; role ADMIN/USER |

## Implementation design
sql/create_faculty.sql -> sql/alter_faculty.sql -> sql/insert_faculty.sql
