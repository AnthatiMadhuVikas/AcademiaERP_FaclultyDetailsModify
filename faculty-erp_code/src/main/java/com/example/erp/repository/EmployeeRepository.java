package com.example.erp.repository;

import com.example.erp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {

    Optional<Employee> findByEmail(String email);
    boolean existsByEmailAndEmployeeIdNot(String email, String employeeId);
    List<Employee> findByDepartment_NameOrderByEmployeeId(String departmentName);

    /**
     * Hibernate refuses to change an entity's @Id, so the PK change is a native UPDATE.
     * ON UPDATE CASCADE on faculty_courses / employee_salary then rewrites every referencing row inside MySQL.
     * flush first (so pending work is not lost) and clear after (so no stale entity keeps the old id).
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE employees SET employee_id = :newId WHERE employee_id = :oldId", nativeQuery = true)
    int changeEmployeeId(@Param("oldId") String oldId, @Param("newId") String newId);
}
