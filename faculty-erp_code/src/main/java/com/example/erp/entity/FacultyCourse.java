package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.*;

/** Associative entity: which faculty teaches which course. References employees.employee_id. */
@Entity @Table(name = "faculty_courses") @Getter @Setter @NoArgsConstructor
public class FacultyCourse {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "faculty_id", referencedColumnName = "employee_id") private Employee employee;
    @ManyToOne(optional = false) @JoinColumn(name = "course_id") private Course course;
    public FacultyCourse(Employee e, Course c) { this.employee = e; this.course = c; }
}
