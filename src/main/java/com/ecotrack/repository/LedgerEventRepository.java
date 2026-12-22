package com.ecotrack.repository;

import com.ecotrack.model.entity.LedgerEvent;
import org.springframework.data.repository.Repository;

import java.util.List;

/** Deliberately NOT a JpaRepository: only append (save) and read operations exist. */
public interface LedgerEventRepository extends Repository<LedgerEvent, Long> {
    LedgerEvent save(LedgerEvent event);
    List<LedgerEvent> findByBatchIdOrderByOccurredAtAsc(Long batchId);
    List<LedgerEvent> findByBatchCodeOrderByOccurredAtAsc(String batchCode);
    List<LedgerEvent> findAllByOrderByOccurredAtDesc();
    long count();
}
