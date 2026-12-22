package com.ecotrack.config;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import com.ecotrack.repository.*;
import com.ecotrack.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Development demo data (enabled by ecotrack.seed-data). Runs only on an empty database. */
@Component
public class DataSeeder implements CommandLineRunner {
    public static final String DEV_PASSWORD = "EcoTrack@123";
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EcoTrackProperties props;
    private final UserRepository userRepo;
    private final UserService users;
    private final MasterDataService master;
    private final BinService binService;
    private final PickupService pickups;
    private final RouteService routes;
    private final FacilityService facilityService;
    private final DisposalService disposal;
    private final ComplaintService complaints;
    private final WasteBatchRepository batches;
    private final BatchCompositionRepository comps;
    private final PickupRequestRepository requestRepo;

    public DataSeeder(EcoTrackProperties props, UserRepository userRepo, UserService users, MasterDataService master,
                      BinService binService, PickupService pickups, RouteService routes, FacilityService facilityService,
                      DisposalService disposal, ComplaintService complaints, WasteBatchRepository batches,
                      BatchCompositionRepository comps, PickupRequestRepository requestRepo) {
        this.props = props;
        this.userRepo = userRepo;
        this.users = users;
        this.master = master;
        this.binService = binService;
        this.pickups = pickups;
        this.routes = routes;
        this.facilityService = facilityService;
        this.disposal = disposal;
        this.complaints = complaints;
        this.batches = batches;
        this.comps = comps;
        this.requestRepo = requestRepo;
    }

    @Override
    public void run(String... args) {
        if (!props.seedData() || userRepo.count() > 0) return;
        try {
            seed();
            log.info("Demo data seeded. Development password for all demo users: {}", DEV_PASSWORD);
        } catch (RuntimeException e) {
            log.error("Demo data seeding failed part-way; the application will still start.", e);
        }
    }

    private void seed() {
        Zone z1 = master.createZone("Saddar", "Central commercial zone", 33.5985, 73.0450);
        Zone z2 = master.createZone("Satellite Town", "Residential zone", 33.6380, 73.0700);
        Zone z3 = master.createZone("Chaklala", "Eastern zone", 33.6010, 73.0990);

        User admin = users.create("admin", DEV_PASSWORD, "System Administrator", "admin@ecotrack.local", Role.ADMINISTRATOR, null);
        users.create("supervisor", DEV_PASSWORD, "Sana Supervisor", "supervisor@ecotrack.local", Role.SUPERVISOR, null);
        users.create("regulator", DEV_PASSWORD, "Raza Regulator", "regulator@ecotrack.local", Role.REGULATOR, null);
        User operator = users.create("operator", DEV_PASSWORD, "Omar Operator", "operator@ecotrack.local", Role.FACILITY_OPERATOR, null);
        User crew1 = users.create("crew1", DEV_PASSWORD, "Chaudhry Ali", null, Role.COLLECTION_CREW, z1.id);
        users.create("crew2", DEV_PASSWORD, "Chaudhry Bilal", null, Role.COLLECTION_CREW, z2.id);
        User citizen1 = users.create("citizen1", DEV_PASSWORD, "Ayesha Khan", "ayesha@example.com", Role.CITIZEN, null);
        users.create("citizen2", DEV_PASSWORD, "Hamza Malik", "hamza@example.com", Role.CITIZEN, null);

        Vehicle v1 = master.createVehicle("RWP-101", "Isuzu compactor", 800);
        master.createVehicle("RWP-202", "Hino tipper", 1200);
        master.createVehicle("RWP-303", "Mercedes compactor", 1500);
        Facility f1 = master.createFacility("Green Loop Recycling Plant", "Industrial Area, Rawalpindi");
        master.createFacility("City Sorting Facility", "Peshawar Road, Rawalpindi");
        master.createSite("Dhok Landfill", "North bypass", 50000);
        DisposalSite eastern = master.createSite("Eastern Landfill", "Chaklala outskirts", 20000);

        String[] codes = {"SAD", "SAT", "CHK"};
        Zone[] zs = {z1, z2, z3};
        double[][] base = {{33.5985, 73.0450}, {33.6380, 73.0700}, {33.6010, 73.0990}};
        int[][] levels = {{85, 92, 40, 15}, {88, 30, 60, 82}, {20, 55, 81, 10}};
        for (int z = 0; z < 3; z++) {
            for (int i = 0; i < 4; i++) {
                Bin b = binService.create(codes[z] + "-0" + (i + 1), "Street " + (i + 1) + ", " + zs[z].name,
                        base[z][0] + (i % 2 == 0 ? 1 : -1) * 0.004 * (i + 1), base[z][1] + (i < 2 ? 1 : -1) * 0.005 * (i + 1),
                        zs[z].id, 120);
                binService.updateFillLevel(b.id, levels[z][i], admin);
            }
        }
        pickups.request(citizen1, null, z1.id, 33.5995, 73.0470, "Bulk garden waste near the market");

        complaints.submit(citizen1, z1.id, "Missed collection", "The bin on my street was not emptied this week.");
        complaints.submit(citizen1, z2.id, "Litter around bin", "Waste is scattered around bin SAT-04.");

        // Demo lifecycle: dispatch, collect, verify, recycle / dispose in zone 1.
        routes.generate(z1.id, v1.id, crew1.id, admin);
        List<RouteStop> stops = routes.viewsForDriver(crew1.id).get(0).stops();
        routes.start(stops.get(0).route.id, crew1);
        double[][] weights = {{30, 12, 8, 0, 0}, {0, 25, 0, 10, 6}, {5, 0, 20, 0, 0}};
        WasteCategory[] cats = {WasteCategory.ORGANIC, WasteCategory.PLASTIC, WasteCategory.PAPER, WasteCategory.METAL, WasteCategory.GLASS};
        for (int i = 0; i < Math.min(3, stops.size()); i++) {
            Map<WasteCategory, Double> m = new EnumMap<>(WasteCategory.class);
            for (int c = 0; c < cats.length; c++) if (weights[i][c] > 0) m.put(cats[c], weights[i][c]);
            routes.recordPickup(stops.get(i).id, crew1, m, null, null);
        }

        List<WasteBatch> collected = batches.findByStatusOrderByUpdatedAtAsc(BatchStatus.COLLECTED);
        for (int i = 0; i < collected.size(); i++) {
            WasteBatch b = collected.get(i);
            facilityService.receive(b.id, f1.id);
            Map<WasteCategory, Double> verified = new EnumMap<>(WasteCategory.class);
            for (BatchComposition c : comps.findByBatchId(b.id)) {
                verified.put(c.category, i == 2 ? c.declaredKg * 0.8 : c.declaredKg);
            }
            if (i == 1) { // demonstrates a category mismatch alert
                verified.put(WasteCategory.GLASS, 2.0);
                verified.put(WasteCategory.HAZARDOUS, 3.0);
            }
            facilityService.verify(b.id, verified, operator);
        }
        List<WasteBatch> sorted = batches.findByStatusOrderByUpdatedAtAsc(BatchStatus.SORTED);
        if (sorted.size() >= 3) {
            Map<WasteCategory, Double> rec0 = new EnumMap<>(WasteCategory.class);
            for (BatchComposition c : comps.findByBatchId(sorted.get(0).id)) rec0.put(c.category, Math.round(c.verifiedKg * 0.9 * 10) / 10.0);
            facilityService.recycle(sorted.get(0).id, rec0, "Green Loop Material Recovery", operator);
            Map<WasteCategory, Double> rec1 = new EnumMap<>(WasteCategory.class);
            rec1.put(WasteCategory.PLASTIC, 20.0);
            rec1.put(WasteCategory.METAL, 9.0);
            facilityService.recycle(sorted.get(1).id, rec1, "Metal & Plastics Reclaimers", operator);
            facilityService.dispose(sorted.get(2).id, eastern.id, v1.id, operator);
        }
        disposal.recordIntake(eastern.id, v1.id, 18100, null, operator); // pushes site above the 90% alert threshold

        requestRepo.findByZoneIdAndStatusOrderByCreatedAtAsc(z3.id, RequestStatus.PENDING).stream().findFirst().ifPresent(r -> {
            r.createdAt = LocalDateTime.now().minusHours(72); // demo: an overdue request
            requestRepo.save(r);
        });
    }
}
