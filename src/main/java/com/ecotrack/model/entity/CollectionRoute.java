package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "collection_routes", indexes = @Index(name = "idx_route_status", columnList = "status"))
public class CollectionRoute {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Zone zone;
    @ManyToOne(optional = false)
    public Vehicle vehicle;
    @ManyToOne(optional = false)
    public User driver;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public RouteStatus status = RouteStatus.PLANNED;
    public double plannedKg;
    public double plannedDistanceKm;
    public LocalDateTime createdAt = LocalDateTime.now();
    public LocalDateTime startedAt;
    public LocalDateTime completedAt;
}
