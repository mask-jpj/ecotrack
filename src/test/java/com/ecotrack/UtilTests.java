package com.ecotrack;

import com.ecotrack.exception.CapacityExceededException;
import com.ecotrack.model.enums.BatchStatus;
import com.ecotrack.model.enums.WasteCategory;
import com.ecotrack.repository.LedgerEventRepository;
import com.ecotrack.service.RouteService;
import com.ecotrack.util.*;
import com.ecotrack.util.RouteOptimizer.GeoPoint;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UtilTests {

    @Test
    void sevenWasteCategoriesExist() {
        assertEquals(7, WasteCategory.values().length);
        for (WasteCategory c : WasteCategory.values()) assertFalse(c.getGuidance().isBlank());
    }

    @Test
    void lifecycleAllowsOnlyDefinedTransitions() {
        assertTrue(BatchStatus.REPORTED.canTransitionTo(BatchStatus.SCHEDULED));
        assertTrue(BatchStatus.SORTED.canTransitionTo(BatchStatus.RECYCLED));
        assertTrue(BatchStatus.SORTED.canTransitionTo(BatchStatus.DISPOSED));
        assertFalse(BatchStatus.REPORTED.canTransitionTo(BatchStatus.COLLECTED));
        assertFalse(BatchStatus.COLLECTED.canTransitionTo(BatchStatus.RECYCLED));
        assertFalse(BatchStatus.RECYCLED.canTransitionTo(BatchStatus.SORTED));
        assertTrue(BatchStatus.DISPOSED.allowedNext().isEmpty());
    }

    @Test
    void nearestNeighbourOrdersByProximity() {
        List<GeoPoint> pts = List.of(new GeoPoint(1, 33.70, 73.0), new GeoPoint(2, 33.601, 73.0), new GeoPoint(3, 33.62, 73.0));
        List<GeoPoint> ordered = RouteOptimizer.nearestNeighbor(pts, 33.60, 73.0);
        assertEquals(List.of(2L, 3L, 1L), ordered.stream().map(GeoPoint::id).toList());
        assertTrue(RouteOptimizer.distanceKm(33.60, 73.0, 33.61, 73.0) > 1.0);
    }

    @Test
    void vehicleCapacityIsEnforced() {
        assertThrows(CapacityExceededException.class, () -> RouteService.validateCapacity(120, 100));
        assertDoesNotThrow(() -> RouteService.validateCapacity(100, 100));
    }

    @Test
    void recyclingRateUsesOnlyVerifiedProcessedWeight() {
        assertEquals(50.0, RecyclingCalculator.percent(50, 100), 0.001);
        assertEquals(0.0, RecyclingCalculator.percent(10, 0), 0.001);
        assertEquals(100.0, RecyclingCalculator.percent(150, 100), 0.001);
    }

    @Test
    void discrepancyDetection() {
        assertFalse(DiscrepancyAnalyzer.weightDiscrepancy(100, 95));
        assertTrue(DiscrepancyAnalyzer.weightDiscrepancy(100, 70));
        Map<WasteCategory, Double> declared = new EnumMap<>(WasteCategory.class);
        declared.put(WasteCategory.PLASTIC, 20.0);
        Map<WasteCategory, Double> verified = new EnumMap<>(WasteCategory.class);
        verified.put(WasteCategory.PLASTIC, 20.0);
        assertTrue(DiscrepancyAnalyzer.categoryMismatches(declared, verified).isEmpty());
        verified.put(WasteCategory.HAZARDOUS, 4.0);
        assertEquals(List.of(WasteCategory.HAZARDOUS), DiscrepancyAnalyzer.categoryMismatches(declared, verified));
    }

    @Test
    void csvEscapesQuotesAndFormulas() {
        assertEquals("\"a\"\"b\"", CsvWriter.escape("a\"b"));
        assertEquals("\"'=SUM(A1)\"", CsvWriter.escape("=SUM(A1)"));
    }

    @Test
    void ledgerRepositoryExposesNoDeleteOrUpdate() {
        assertTrue(Arrays.stream(LedgerEventRepository.class.getMethods())
                .noneMatch(m -> m.getName().startsWith("delete") || m.getName().startsWith("update")));
    }
}
