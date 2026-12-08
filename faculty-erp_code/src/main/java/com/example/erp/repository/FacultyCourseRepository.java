package com.example.erp.repository;

import com.example.erp.entity.FacultyCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Long> {
    List<FacultyCourse> findByEmployee_EmployeeId(String employeeId);
}
