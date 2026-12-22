package com.ecotrack.service;

import com.ecotrack.dto.BatchView;
import com.ecotrack.exception.BusinessException;
import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import com.ecotrack.repository.*;
import com.ecotrack.util.Check;
import com.ecotrack.util.DiscrepancyAnalyzer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FacilityService {
    private final WasteBatchRepository batches;
    private final BatchCompositionRepository comps;
    private final FacilityRepository facilities;
    private final VehicleRepository vehicles;
    private final BatchService batchService;
    private final DisposalService disposal;

    public FacilityService(WasteBatchRepository batches, BatchCompositionRepository comps, FacilityRepository facilities,
                           VehicleRepository vehicles, BatchService batchService, DisposalService disposal) {
        this.batches = batches;
        this.comps = comps;
        this.facilities = facilities;
        this.vehicles = vehicles;
        this.batchService = batchService;
        this.disposal = disposal;
    }

    @Transactional
    public void receive(Long batchId, Long facilityId) {
        WasteBatch b = batchService.get(batchId);
        Check.that(b.status == BatchStatus.COLLECTED, "Only COLLECTED batches can be received");
        Facility f = facilities.findById(facilityId).orElseThrow(() -> new ResourceNotFoundException("Facility", facilityId));
        Check.that(f.active, "Facility is not active");
        b.facility = f;
        b.receivedAt = LocalDateTime.now();
        batches.save(b);
    }

    /** Compares verified against declared weight/composition, flags discrepancies and moves the batch to SORTED. */
    @Transactional
    public WasteBatch verify(Long batchId, Map<WasteCategory, Double> verifiedKg, User operator) {
        WasteBatch b = batchService.get(batchId);
        Check.that(b.status == BatchStatus.COLLECTED, "Only COLLECTED batches can be verified");
        Check.that(b.facility != null, "Receive the batch at a facility first");
        Check.that(!verifiedKg.isEmpty(), "Enter verified weights for at least one category");

        List<BatchComposition> existing = comps.findByBatchId(b.id);
        Map<WasteCategory, Double> declared = new EnumMap<>(WasteCategory.class);
        for (BatchComposition c : existing) declared.put(c.category, c.declaredKg);

        double verifiedTotal = verifiedKg.values().stream().mapToDouble(Double::doubleValue).sum();
        double declaredTotal = b.declaredWeightKg == null ? 0 : b.declaredWeightKg;
        boolean weightFlag = DiscrepancyAnalyzer.weightDiscrepancy(declaredTotal, verifiedTotal);
        List<WasteCategory> mismatches = DiscrepancyAnalyzer.categoryMismatches(declared, verifiedKg);

        for (Map.Entry<WasteCategory, Double> e : verifiedKg.entrySet()) {
            BatchComposition c = existing.stream().filter(x -> x.category == e.getKey()).findFirst().orElseGet(() -> {
                BatchComposition n = new BatchComposition();
                n.batch = b;
                n.category = e.getKey();
                n.declaredKg = 0;
                return n;
            });
            c.verifiedKg = e.getValue();
            comps.save(c);
        }
        for (BatchComposition c : existing) {
            if (c.verifiedKg == null) { c.verifiedKg = 0.0; comps.save(c); } // declared but not found on arrival
        }
        b.verifiedWeightKg = verifiedTotal;
        b.weightDiscrepancy = weightFlag;
        b.categoryMismatch = !mismatches.isEmpty();
        batches.save(b);

        StringBuilder d = new StringBuilder(String.format("Verified %.1f kg vs declared %.1f kg.", verifiedTotal, declaredTotal));
        if (weightFlag) d.append(" WEIGHT DISCREPANCY.");
        if (!mismatches.isEmpty()) {
            d.append(" CATEGORY MISMATCH: ");
            mismatches.forEach(m -> d.append(m.getLabel()).append(' '));
        }
        WasteCategory dominant = verifiedKg.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
        return batchService.transition(b, BatchStatus.SORTED, operator, null, null, verifiedTotal, dominant,
                b.facility.name, d.toString());
    }

    /** Confirms recycled quantities per category (never more than the verified quantity). */
    @Transactional
    public WasteBatch recycle(Long batchId, Map<WasteCategory, Double> recycledKg, String destination, User operator) {
        WasteBatch b = batchService.get(batchId);
        Check.that(b.status == BatchStatus.SORTED, "Only SORTED (verified) batches can be recycled");
        Check.that(!recycledKg.isEmpty(), "Enter recycled quantities for at least one category");
        String dest = Check.text(destination, "Recycling destination", 200);
        List<BatchComposition> existing = comps.findByBatchId(b.id);
        double total = 0;
        for (Map.Entry<WasteCategory, Double> e : recycledKg.entrySet()) {
            BatchComposition c = existing.stream().filter(x -> x.category == e.getKey()).findFirst()
                    .orElseThrow(() -> new BusinessException("Category " + e.getKey().getLabel() + " was not verified in this batch"));
            double verified = c.verifiedKg == null ? 0 : c.verifiedKg;
            if (e.getValue() > verified + 1e-9) {
                throw new BusinessException(String.format("Recycled %s (%.1f kg) exceeds verified quantity (%.1f kg)",
                        e.getKey().getLabel(), e.getValue(), verified));
            }
            c.recycledKg = e.getValue();
            comps.save(c);
            total += e.getValue();
        }
        double residue = (b.verifiedWeightKg == null ? 0 : b.verifiedWeightKg) - total;
        b.recycledKg = total;
        b.destination = dest;
        batches.save(b);
        WasteCategory dominant = recycledKg.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
        return batchService.transition(b, BatchStatus.RECYCLED, operator, null, null, total, dominant, dest,
                String.format("Recycled %.1f kg; unrecycled residue %.1f kg", total, Math.max(0, residue)));
    }

    @Transactional
    public WasteBatch dispose(Long batchId, Long siteId, Long vehicleId, User operator) {
        WasteBatch b = batchService.get(batchId);
        Check.that(b.status == BatchStatus.SORTED, "Only SORTED (verified) batches can be disposed");
        double weight = b.verifiedWeightKg == null ? 0 : b.verifiedWeightKg;
        Long vId = vehicleId != null ? vehicleId : (b.vehicle != null ? b.vehicle.id : null);
        DisposalRecord rec = disposal.recordIntake(siteId, vId, weight, b, operator);
        b.destination = rec.site.name;
        batches.save(b);
        return batchService.transition(b, BatchStatus.DISPOSED, operator, null, null, weight, null,
                rec.site.name, "Disposed at " + rec.site.name + (rec.vehicle != null ? " via " + rec.vehicle.plate : ""));
    }

    public List<BatchView> views(BatchStatus status) {
        return batches.findByStatusOrderByUpdatedAtAsc(status).stream()
                .map(b -> new BatchView(b, comps.findByBatchId(b.id))).toList();
    }

    public List<WasteBatch> flagged() {
        return batches.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> b.weightDiscrepancy || b.categoryMismatch).toList();
    }

    public List<WasteBatch> recent(int limit) {
        return batches.findAllByOrderByCreatedAtDesc().stream().limit(limit).toList();
    }

    public List<Vehicle> vehicles() { return vehicles.findAllByOrderByPlateAsc(); }
}
