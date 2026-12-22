package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface WasteBatchRepository extends JpaRepository<WasteBatch, Long> {
    Optional<WasteBatch> findByRequestId(Long requestId);
    Optional<WasteBatch> findByBatchCode(String batchCode);
    List<WasteBatch> findByStatusOrderByUpdatedAtAsc(BatchStatus status);
    List<WasteBatch> findAllByOrderByCreatedAtDesc();
}
