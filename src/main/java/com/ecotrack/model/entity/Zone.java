package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "zones")
public class Zone {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(max = 80)
    @Column(nullable = false, unique = true, length = 80)
    public String name;
    @Size(max = 255)
    public String description;
    public Double depotLatitude;
    public Double depotLongitude;
}
