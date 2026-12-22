package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", indexes = @Index(name = "idx_user_role", columnList = "role"))
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(max = 50)
    @Column(nullable = false, unique = true, length = 50)
    public String username;
    @Column(nullable = false)
    public String passwordHash;
    @NotBlank @Size(max = 100)
    @Column(nullable = false, length = 100)
    public String fullName;
    @Email @Size(max = 120)
    public String email;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    public Role role;
    public boolean enabled = true;
    @ManyToOne
    public Zone zone;
    public LocalDateTime createdAt = LocalDateTime.now();
}
