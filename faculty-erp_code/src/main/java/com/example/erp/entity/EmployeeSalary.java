package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Read-only here. Exists to prove that an employee_id change cascades to referencing tables. */
@Entity @Table(name = "employee_salary") @Getter @Setter @NoArgsConstructor
public class EmployeeSalary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "employee_id", referencedColumnName = "employee_id") private Employee employee;
    @Column(name = "payment_date", nullable = false) private LocalDate paymentDate;
    @Column(nullable = false) private BigDecimal amount;
    private String description;
}
