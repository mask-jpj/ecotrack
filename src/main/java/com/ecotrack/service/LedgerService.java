package com.ecotrack.service;

import com.ecotrack.model.entity.LedgerEvent;
import com.ecotrack.model.entity.User;
import com.ecotrack.model.entity.WasteBatch;
import com.ecotrack.model.enums.BatchStatus;
import com.ecotrack.model.enums.WasteCategory;
import com.ecotrack.repository.LedgerEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Append-only ledger. There is intentionally no update or delete operation. */
@Service
public class LedgerService {
    private final LedgerEventRepository events;

    public LedgerService(LedgerEventRepository events) {
        this.events = events;
    }

    @Transactional
    public LedgerEvent record(WasteBatch batch, BatchStatus from, BatchStatus to, User actor,
                              Double lat, Double lon, Double weightKg, WasteCategory category,
                              String destination, String details) {
        LedgerEvent e = new LedgerEvent();
        e.batch = batch;
        e.batchCode = batch.batchCode;
        e.previousStatus = from;
        e.newStatus = to;
        e.occurredAt = LocalDateTime.now();
        e.actor = actor;
        e.latitude = lat;
        e.longitude = lon;
        e.weightKg = weightKg;
        e.category = category;
        e.destination = destination;
        e.details = details != null && details.length() > 1000 ? details.substring(0, 1000) : details;
        return events.save(e);
    }

    public List<LedgerEvent> historyOf(Long batchId) { return events.findByBatchIdOrderByOccurredAtAsc(batchId); }
    public List<LedgerEvent> historyOf(String batchCode) { return events.findByBatchCodeOrderByOccurredAtAsc(batchCode); }
    public List<LedgerEvent> all() { return events.findAllByOrderByOccurredAtDesc(); }
    public long count() { return events.count(); }
}
