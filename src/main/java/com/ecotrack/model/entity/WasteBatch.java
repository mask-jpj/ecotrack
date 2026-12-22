package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "waste_batches", indexes = {@Index(name = "idx_batch_status", columnList = "status"),
        @Index(name = "idx_batch_zone", columnList = "zone_id")})
public class WasteBatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 20)
    public String batchCode;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public BatchStatus status = BatchStatus.REPORTED;
    @ManyToOne(optional = false)
    public Zone zone;
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    public PickupRequest request;
    @ManyToOne
    public CollectionRoute route;
    @ManyToOne
    public Vehicle vehicle;
    @ManyToOne
    public Facility facility;
    public Double declaredWeightKg;
    public Double verifiedWeightKg;
    public boolean weightDiscrepancy;
    public boolean categoryMismatch;
    public double recycledKg;
    @Size(max = 200)
    public String destination;
    public LocalDateTime createdAt = LocalDateTime.now();
    public LocalDateTime updatedAt = LocalDateTime.now();
    public LocalDateTime receivedAt;
}
