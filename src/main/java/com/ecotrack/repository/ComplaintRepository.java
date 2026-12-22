package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByCitizenIdOrderByCreatedAtDesc(Long citizenId);
    List<Complaint> findAllByOrderByCreatedAtDesc();
    List<Complaint> findByStatusNotOrderByCreatedAtAsc(ComplaintStatus status);
    long countByStatusNot(ComplaintStatus status);
}
