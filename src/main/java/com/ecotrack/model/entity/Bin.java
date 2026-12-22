package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bins", indexes = {@Index(name = "idx_bin_zone", columnList = "zone_id"),
        @Index(name = "idx_bin_fill", columnList = "fill_level")})
public class Bin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(max = 40)
    @Column(nullable = false, unique = true, length = 40)
    public String code;
    @Size(max = 200)
    public String address;
    @Column(nullable = false)
    public double latitude;
    @Column(nullable = false)
    public double longitude;
    @ManyToOne(optional = false)
    public Zone zone;
    @Min(0) @Max(100)
    @Column(name = "fill_level")
    public int fillLevel;
    @Positive
    public double capacityKg = 120;
    public boolean active = true;
    /** MANUAL now; a SENSOR value can be added later without schema change. */
    @Column(length = 20)
    public String readingSource = "MANUAL";
    public LocalDateTime lastUpdated = LocalDateTime.now();
}
