package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface BinRepository extends JpaRepository<Bin, Long> {
    List<Bin> findByActiveTrueOrderByCodeAsc();
    List<Bin> findByZoneIdAndActiveTrueOrderByCodeAsc(Long zoneId);
    boolean existsByCode(String code);
}
