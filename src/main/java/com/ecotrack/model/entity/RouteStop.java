package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "route_stops", uniqueConstraints = @UniqueConstraint(columnNames = {"route_id", "stop_order"}))
public class RouteStop {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public CollectionRoute route;
    @Column(name = "stop_order", nullable = false)
    public int stopOrder;
    @ManyToOne(optional = false)
    public PickupRequest request;
    public double latitude;
    public double longitude;
    public double plannedKg;
    public Double collectedKg;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public StopStatus status = StopStatus.PENDING;
    public LocalDateTime collectedAt;
    @Size(max = 255)
    public String note;
}
