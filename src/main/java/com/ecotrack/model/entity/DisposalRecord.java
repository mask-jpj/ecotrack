package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disposal_records", indexes = {@Index(name = "idx_disp_site", columnList = "site_id"),
        @Index(name = "idx_disp_time", columnList = "recorded_at")})
public class DisposalRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public DisposalSite site;
    @ManyToOne
    public Vehicle vehicle;
    @ManyToOne
    public WasteBatch batch;
    @Positive
    public double weightKg;
    @Column(name = "recorded_at", nullable = false)
    public LocalDateTime recordedAt = LocalDateTime.now();
    @ManyToOne
    public User recordedBy;
}
