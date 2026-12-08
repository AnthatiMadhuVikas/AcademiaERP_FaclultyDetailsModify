package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity @Table(name = "courses") @Getter @Setter @NoArgsConstructor
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "course_code", nullable = false, unique = true) private String courseCode;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private Integer credits;
    @Column(nullable = false) private Integer capacity;

    @OneToMany(mappedBy = "course") private List<CourseSchedule> schedules = new ArrayList<>();

    /** Display helper, e.g. "Mon 09:00-10:30, Fri 14:00-15:30" */
    public String getSlotSummary() {
        if (schedules.isEmpty()) return "no schedule";
        return schedules.stream()
                .map(s -> s.getDayOfWeek() + " " + s.getStartTime() + "-" + s.getEndTime())
                .collect(Collectors.joining(", "));
    }
}
