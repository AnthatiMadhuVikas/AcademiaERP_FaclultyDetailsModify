package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "app_user") @Getter @Setter @NoArgsConstructor
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String email;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Role role;
}
