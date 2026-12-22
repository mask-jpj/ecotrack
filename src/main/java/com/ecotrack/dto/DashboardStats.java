package com.ecotrack.dto;

import java.util.List;
import java.util.Map;

public record DashboardStats(
        double totalCollectedKg,
        double totalProcessedVerifiedKg,
        double totalRecycledKg,
        double totalDisposedKg,
        double recyclingPercent,
        Map<String, Double> zoneRates,
        Map<String, Double> materialRates,
        long pendingRequests,
        long overdueRequests,
        long unresolvedComplaints,
        long completedRoutes,
        long mismatchBatches,
        Map<String, Long> zoneMismatches,
        List<Performance> vehiclePerformance,
        List<Performance> crewPerformance,
        List<SiteUtilization> siteUtilization,
        List<String> alerts) {

    public record Performance(String name, long routes, double collectedKg) {}

    public record SiteUtilization(String name, double loadKg, double capacityKg, double percent, boolean alert) {}
}
