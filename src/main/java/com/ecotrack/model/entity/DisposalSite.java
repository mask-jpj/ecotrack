package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disposal_sites")
public class DisposalSite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @NotBlank @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    public String name;
    @Size(max = 200)
    public String address;
    @Positive
    public double capacityKg;
    @PositiveOrZero
    public double currentLoadKg;
    public boolean active = true;

    public double utilizationPercent() {
        return capacityKg <= 0 ? 0 : Math.round(currentLoadKg / capacityKg * 10000.0) / 100.0;
    }

    public boolean atOrAbove(int thresholdPercent) {
        return capacityKg > 0 && currentLoadKg / capacityKg * 100.0 >= thresholdPercent;
    }
}
