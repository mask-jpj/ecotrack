package com.ecotrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.ecotrack.model.enums.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "batch_compositions", uniqueConstraints = @UniqueConstraint(columnNames = {"batch_id", "category"}))
public class BatchComposition {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public WasteBatch batch;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public WasteCategory category;
    public double declaredKg;
    public Double verifiedKg;
    public double recycledKg;
}
