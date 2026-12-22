package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints", indexes = @Index(name = "idx_complaint_status", columnList = "status"))
public class Complaint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public User citizen;
    @ManyToOne
    public Zone zone;
    @NotBlank @Size(max = 150)
    @Column(nullable = false, length = 150)
    public String subject;
    @NotBlank @Size(max = 2000)
    @Column(nullable = false, length = 2000)
    public String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public ComplaintStatus status = ComplaintStatus.OPEN;
    @Column(nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
    public LocalDateTime resolvedAt;
    @Size(max = 1000)
    @Column(length = 1000)
    public String resolutionNote;
    @ManyToOne
    public User handledBy;
}
