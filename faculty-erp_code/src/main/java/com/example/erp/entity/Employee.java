package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.*;

/** Faculty is an Employee that belongs to the "Faculty" department. PK is the business key employee_id. */
@Entity @Table(name = "employees") @Getter @Setter @NoArgsConstructor
public class Employee {
    @Id @Column(name = "employee_id", length = 20) private String employeeId;   // assigned, NOT generated
    @Column(name = "first_name", nullable = false) private String firstName;
    @Column(name = "last_name", nullable = false) private String lastName;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String title;
    @Column(name = "photograph_path") private String photographPath;
    @ManyToOne(optional = false) @JoinColumn(name = "department_id") private Department department;
}
