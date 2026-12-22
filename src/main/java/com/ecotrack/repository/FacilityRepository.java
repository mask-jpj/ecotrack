package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findAllByOrderByNameAsc();
    boolean existsByName(String name);
}
