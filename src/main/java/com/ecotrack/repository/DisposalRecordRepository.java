package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface DisposalRecordRepository extends JpaRepository<DisposalRecord, Long> {
    List<DisposalRecord> findAllByOrderByRecordedAtDesc();
}
