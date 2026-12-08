package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity @Table(name = "course_schedule") @Getter @Setter @NoArgsConstructor
public class CourseSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "course_id") private Course course;
    @Column(name = "day_of_week", nullable = false) private String dayOfWeek;
    @Column(name = "start_time", nullable = false) private LocalTime startTime;
    @Column(name = "end_time", nullable = false) private LocalTime endTime;
    @Column(nullable = false) private String room;
    @Column(nullable = false) private String building;
}
