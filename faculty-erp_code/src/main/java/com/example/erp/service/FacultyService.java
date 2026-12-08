package com.example.erp.service;

import com.example.erp.dto.FacultyEditForm;
import com.example.erp.entity.*;
import com.example.erp.exception.BusinessException;
import com.example.erp.exception.NotFoundException;
import com.example.erp.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
public class FacultyService {
    private static final String FACULTY_DEPT = "Faculty";

    private final EmployeeRepository employees;
    private final CourseRepository courses;
    private final FacultyCourseRepository facultyCourses;
    private final EmployeeSalaryRepository salaries;
    private final AppUserRepository users;
    private final FileStorageService storage;

    public FacultyService(EmployeeRepository e, CourseRepository c, FacultyCourseRepository fc,
                          EmployeeSalaryRepository s, AppUserRepository u, FileStorageService f) {
        this.employees = e; this.courses = c; this.facultyCourses = fc; this.salaries = s; this.users = u; this.storage = f;
    }

    // ------------------------------------------------------------------ reads
    public List<Employee> listFaculty() { return employees.findByDepartment_NameOrderByEmployeeId(FACULTY_DEPT); }
    public List<Course> allCourses() { return courses.findAll(Sort.by("courseCode")); }

    public Employee get(String id) {
        Employee e = employees.findById(id).orElseThrow(() -> new NotFoundException("Faculty " + id + " not found."));
        if (!FACULTY_DEPT.equals(e.getDepartment().getName())) throw new NotFoundException("Faculty " + id + " not found.");
        return e;
    }

    public Employee getByEmail(String email) {
        return employees.findByEmail(email).orElseThrow(() -> new NotFoundException("No faculty profile exists for this account."));
    }

    public List<Course> coursesOf(String employeeId) {
        return facultyCourses.findByEmployee_EmployeeId(employeeId).stream().map(FacultyCourse::getCourse).toList();
    }

    public List<EmployeeSalary> salariesOf(String employeeId) {
        return salaries.findByEmployee_EmployeeIdOrderByPaymentDateDesc(employeeId);
    }

    public FacultyEditForm toForm(Employee e) {
        FacultyEditForm f = new FacultyEditForm();
        f.setEmployeeId(e.getEmployeeId());
        f.setFirstName(e.getFirstName());
        f.setLastName(e.getLastName());
        f.setEmail(e.getEmail());
        f.setTitle(e.getTitle());
        f.setCourseIds(coursesOf(e.getEmployeeId()).stream().map(Course::getId).toList());
        return f;
    }

    // ------------------------------------------------------------------ 3.2 MODIFY
    /**
     * One atomic unit of work: either EVERYTHING below succeeds or NOTHING changes.
     * Order matters: (1) validate, (2) store photo, (3) change PK (cascade), (4) update fields,
     * (5) sync login account, (6) diff the courses.
     */
    @Transactional
    public Employee update(String currentId, FacultyEditForm f, MultipartFile photo) {
        Employee e = get(currentId);

        String newId = f.getEmployeeId().trim();
        String newEmail = f.getEmail().trim().toLowerCase();
        String oldEmail = e.getEmail();
        String oldPhoto = e.getPhotographPath();
        boolean idChanged = !newId.equals(currentId);
        boolean emailChanged = !newEmail.equals(oldEmail);

        // ---- (1) validation: nothing is written yet ----
        if (idChanged && employees.existsById(newId))
            throw new BusinessException("Employee id " + newId + " is already used by another employee.");
        if (employees.existsByEmailAndEmployeeIdNot(newEmail, currentId) || (emailChanged && users.existsByEmail(newEmail)))
            throw new BusinessException("Email " + newEmail + " is already in use.");

        Set<Long> ids = new LinkedHashSet<>(f.getCourseIds());
        List<Course> chosen = courses.findAllById(ids);
        if (chosen.size() != ids.size()) throw new BusinessException("One or more selected courses do not exist.");
        checkNoTimeClash(chosen);                                   // same rule as 3.1

        // ---- (2) photo: file is written now, cleaned up automatically if the DB transaction fails ----
        String newPhoto = storage.store(photo);                     // may throw before any DB change
        registerFileCleanup(oldPhoto, newPhoto);

        // ---- (3) primary key change, cascaded by ON UPDATE CASCADE ----
        if (idChanged) {
            employees.changeEmployeeId(currentId, newId);           // clears the persistence context
            e = employees.findById(newId).orElseThrow(() -> new IllegalStateException("Employee vanished after id change"));
            chosen = courses.findAllById(ids);                      // re-attach after the clear
        }

        // ---- (4) plain columns (Hibernate dirty-checking issues the UPDATE at commit) ----
        e.setFirstName(f.getFirstName().trim());
        e.setLastName(f.getLastName().trim());
        e.setEmail(newEmail);
        e.setTitle(f.getTitle());
        if (newPhoto != null) e.setPhotographPath(newPhoto);

        // ---- (5) referenced table without an FK: the login account is keyed by email ----
        if (emailChanged) users.findByEmail(oldEmail).ifPresent(u -> u.setEmail(newEmail));

        // ---- (6) courses: diff instead of delete-all/insert-all (avoids unique-key clashes in flush order) ----
        Set<Long> already = new HashSet<>();
        for (FacultyCourse fc : facultyCourses.findByEmployee_EmployeeId(newId)) {
            if (ids.contains(fc.getCourse().getId())) already.add(fc.getCourse().getId());
            else facultyCourses.delete(fc);
        }
        for (Course c : chosen)
            if (!already.contains(c.getId())) facultyCourses.save(new FacultyCourse(e, c));

        return e;
    }

    /** Two courses clash if any of their slots are on the same day and the time ranges overlap. */
    private void checkNoTimeClash(List<Course> cs) {
        for (int i = 0; i < cs.size(); i++)
            for (int j = i + 1; j < cs.size(); j++) {
                Course a = cs.get(i), b = cs.get(j);
                for (CourseSchedule x : a.getSchedules())
                    for (CourseSchedule y : b.getSchedules())
                        if (x.getDayOfWeek().equals(y.getDayOfWeek())
                                && x.getStartTime().isBefore(y.getEndTime())
                                && y.getStartTime().isBefore(x.getEndTime()))
                            throw new BusinessException(a.getCourseCode() + " and " + b.getCourseCode()
                                    + " clash on " + x.getDayOfWeek() + " (" + x.getStartTime() + "-" + x.getEndTime()
                                    + " vs " + y.getStartTime() + "-" + y.getEndTime() + "). Choose only one.");
            }
    }

    /** Commit -> delete the OLD photo. Rollback -> delete the NEW photo. Files never leak. */
    private void registerFileCleanup(String oldPath, String newPath) {
        if (newPath == null) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) {
                storage.delete(status == STATUS_COMMITTED ? oldPath : newPath);
            }
        });
    }
}
