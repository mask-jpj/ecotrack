package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

/** Append-only: Hibernate refuses updates, and no delete/update method is exposed by the repository. */
@Entity
@org.hibernate.annotations.Immutable
@Table(name = "ledger_events", indexes = {@Index(name = "idx_ledger_batch", columnList = "batch_id"),
        @Index(name = "idx_ledger_time", columnList = "occurred_at")})
public class LedgerEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public WasteBatch batch;
    @Column(nullable = false, length = 20)
    public String batchCode;
    @Enumerated(EnumType.STRING) @Column(length = 20)
    public BatchStatus previousStatus;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public BatchStatus newStatus;
    @Column(name = "occurred_at", nullable = false)
    public LocalDateTime occurredAt;
    @ManyToOne
    public User actor;
    public Double latitude;
    public Double longitude;
    public Double weightKg;
    @Enumerated(EnumType.STRING) @Column(length = 20)
    public WasteCategory category;
    @Size(max = 200)
    public String destination;
    @Size(max = 1000)
    @Column(length = 1000)
    public String details;
}
