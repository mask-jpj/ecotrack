package com.ecotrack.service;

import com.ecotrack.dto.DashboardStats;
import com.ecotrack.dto.DashboardStats.Performance;
import com.ecotrack.dto.DashboardStats.SiteUtilization;
import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import com.ecotrack.repository.*;
import com.ecotrack.util.RecyclingCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Computes dashboard figures from real database records. */
@Service
@Transactional(readOnly = true)
public class AnalyticsService {
    private final WasteBatchRepository batches;
    private final BatchCompositionRepository comps;
    private final PickupRequestRepository requests;
    private final ComplaintRepository complaints;
    private final CollectionRouteRepository routes;
    private final DisposalSiteRepository sites;
    private final DisposalRecordRepository disposals;
    private final ZoneRepository zones;
    private final PickupService pickups;
    private final SettingsService settings;

    public AnalyticsService(WasteBatchRepository batches, BatchCompositionRepository comps,
                            PickupRequestRepository requests, ComplaintRepository complaints,
                            CollectionRouteRepository routes, DisposalSiteRepository sites,
                            DisposalRecordRepository disposals, ZoneRepository zones,
                            PickupService pickups, SettingsService settings) {
        this.batches = batches;
        this.comps = comps;
        this.requests = requests;
        this.complaints = complaints;
        this.routes = routes;
        this.sites = sites;
        this.disposals = disposals;
        this.zones = zones;
        this.pickups = pickups;
        this.settings = settings;
    }

    private static boolean processed(WasteBatch b) {
        return (b.status == BatchStatus.RECYCLED || b.status == BatchStatus.DISPOSED) && b.verifiedWeightKg != null;
    }

    public DashboardStats stats() {
        List<WasteBatch> all = batches.findAll();
        double collected = all.stream().filter(b -> b.declaredWeightKg != null).mapToDouble(b -> b.declaredWeightKg).sum();
        double processedKg = all.stream().filter(AnalyticsService::processed).mapToDouble(b -> b.verifiedWeightKg).sum();
        double recycled = all.stream().filter(b -> b.status == BatchStatus.RECYCLED).mapToDouble(b -> b.recycledKg).sum();
        double disposed = disposals.findAll().stream().mapToDouble(d -> d.weightKg).sum();

        Map<String, Double> zoneRates = new LinkedHashMap<>();
        Map<String, Long> zoneMismatch = new LinkedHashMap<>();
        for (Zone z : zones.findAllByOrderByNameAsc()) {
            double den = all.stream().filter(b -> processed(b) && b.zone.id.equals(z.id)).mapToDouble(b -> b.verifiedWeightKg).sum();
            double num = all.stream().filter(b -> b.status == BatchStatus.RECYCLED && b.zone.id.equals(z.id)).mapToDouble(b -> b.recycledKg).sum();
            zoneRates.put(z.name, RecyclingCalculator.percent(num, den));
            zoneMismatch.put(z.name, all.stream().filter(b -> b.zone.id.equals(z.id) && (b.weightDiscrepancy || b.categoryMismatch)).count());
        }

        Map<String, Double> materialRates = new LinkedHashMap<>();
        List<BatchComposition> allComps = comps.findAll().stream()
                .filter(c -> c.batch.status.isFinal() && c.verifiedKg != null).toList();
        for (WasteCategory cat : WasteCategory.values()) {
            double den = allComps.stream().filter(c -> c.category == cat).mapToDouble(c -> c.verifiedKg).sum();
            double num = allComps.stream().filter(c -> c.category == cat).mapToDouble(c -> c.recycledKg).sum();
            materialRates.put(cat.getLabel(), RecyclingCalculator.percent(num, den));
        }

        List<CollectionRoute> allRoutes = routes.findAllByOrderByCreatedAtDesc();
        Map<String, long[]> vCount = new TreeMap<>();
        Map<String, double[]> vKg = new TreeMap<>();
        Map<String, long[]> cCount = new TreeMap<>();
        Map<String, double[]> cKg = new TreeMap<>();
        for (CollectionRoute r : allRoutes) {
            vCount.computeIfAbsent(r.vehicle.plate, k -> new long[1]);
            vKg.computeIfAbsent(r.vehicle.plate, k -> new double[1]);
            cCount.computeIfAbsent(r.driver.fullName, k -> new long[1]);
            cKg.computeIfAbsent(r.driver.fullName, k -> new double[1]);
            if (r.status == RouteStatus.COMPLETED) {
                vCount.get(r.vehicle.plate)[0]++;
                cCount.get(r.driver.fullName)[0]++;
            }
        }
        for (WasteBatch b : all) {
            if (b.route != null && b.declaredWeightKg != null) {
                vKg.get(b.route.vehicle.plate)[0] += b.declaredWeightKg;
                cKg.get(b.route.driver.fullName)[0] += b.declaredWeightKg;
            }
        }
        List<Performance> vehiclePerf = new ArrayList<>();
        vCount.forEach((k, v) -> vehiclePerf.add(new Performance(k, v[0], vKg.get(k)[0])));
        List<Performance> crewPerf = new ArrayList<>();
        cCount.forEach((k, v) -> crewPerf.add(new Performance(k, v[0], cKg.get(k)[0])));

        int pct = settings.disposalAlertPercent();
        List<SiteUtilization> siteUtil = sites.findAllByOrderByNameAsc().stream()
                .map(s -> new SiteUtilization(s.name, s.currentLoadKg, s.capacityKg, s.utilizationPercent(), s.atOrAbove(pct)))
                .toList();

        long overdue = pickups.overdue().size();
        long unresolved = complaints.countByStatusNot(ComplaintStatus.RESOLVED);
        long mismatch = all.stream().filter(b -> b.weightDiscrepancy || b.categoryMismatch).count();

        List<String> alerts = new ArrayList<>();
        if (overdue > 0) alerts.add(overdue + " pickup request(s) overdue (older than " + settings.overdueHours() + " h)");
        for (SiteUtilization s : siteUtil) {
            if (s.alert()) alerts.add("Disposal site " + s.name() + " at " + s.percent() + "% capacity (alert threshold " + pct + "%)");
        }
        if (unresolved > 0) alerts.add(unresolved + " unresolved complaint(s)");
        if (mismatch > 0) alerts.add(mismatch + " batch(es) with weight or category mismatch");

        return new DashboardStats(collected, processedKg, recycled, disposed,
                RecyclingCalculator.percent(recycled, processedKg), zoneRates, materialRates,
                requests.countByStatus(RequestStatus.PENDING), overdue, unresolved,
                routes.countByStatus(RouteStatus.COMPLETED), mismatch, zoneMismatch, vehiclePerf, crewPerf, siteUtil, alerts);
    }
}
