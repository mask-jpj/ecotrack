package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface DisposalSiteRepository extends JpaRepository<DisposalSite, Long> {
    List<DisposalSite> findAllByOrderByNameAsc();
    boolean existsByName(String name);
}
