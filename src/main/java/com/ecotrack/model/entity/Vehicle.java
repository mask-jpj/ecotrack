package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(max = 30)
    @Column(nullable = false, unique = true, length = 30)
    public String plate;
    @Size(max = 60)
    public String model;
    @Positive
    public double capacityKg;
    public boolean active = true;
}
