package com.example.erp.repository;

import com.example.erp.entity.EmployeeSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeSalaryRepository extends JpaRepository<EmployeeSalary, Long> {
    List<EmployeeSalary> findByEmployee_EmployeeIdOrderByPaymentDateDesc(String employeeId);
}
