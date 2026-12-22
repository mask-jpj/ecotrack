package com.ecotrack.service;

import com.ecotrack.dto.RouteView;
import com.ecotrack.exception.BusinessException;
import com.ecotrack.exception.CapacityExceededException;
import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import com.ecotrack.repository.*;
import com.ecotrack.util.Check;
import com.ecotrack.util.RouteOptimizer;
import com.ecotrack.util.RouteOptimizer.GeoPoint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RouteService {
    private static final Set<RouteStatus> ACTIVE = EnumSet.of(RouteStatus.PLANNED, RouteStatus.IN_PROGRESS);

    private final CollectionRouteRepository routes;
    private final RouteStopRepository stops;
    private final PickupRequestRepository requests;
    private final ZoneRepository zones;
    private final VehicleRepository vehicles;
    private final UserRepository users;
    private final WasteBatchRepository batches;
    private final BatchCompositionRepository comps;
    private final BinRepository bins;
    private final BatchService batchService;

    public RouteService(CollectionRouteRepository routes, RouteStopRepository stops, PickupRequestRepository requests,
                        ZoneRepository zones, VehicleRepository vehicles, UserRepository users,
                        WasteBatchRepository batches, BatchCompositionRepository comps, BinRepository bins,
                        BatchService batchService) {
        this.routes = routes;
        this.stops = stops;
        this.requests = requests;
        this.zones = zones;
        this.vehicles = vehicles;
        this.users = users;
        this.batches = batches;
        this.comps = comps;
        this.bins = bins;
        this.batchService = batchService;
    }

    public static void validateCapacity(double totalKg, double capacityKg) {
        if (totalKg > capacityKg + 1e-9) {
            throw new CapacityExceededException(String.format(
                    "Load of %.1f kg exceeds vehicle capacity of %.1f kg", totalKg, capacityKg));
        }
    }

    /**
     * Groups pending requests of one zone, selects those that fit the vehicle (highest fill first),
     * orders them with a nearest-neighbour heuristic from the zone depot and creates the route.
     */
    @Transactional
    public CollectionRoute generate(Long zoneId, Long vehicleId, Long driverId, User actor) {
        Zone zone = zones.findById(zoneId).orElseThrow(() -> new ResourceNotFoundException("Zone", zoneId));
        Vehicle vehicle = vehicles.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        User driver = users.findById(driverId).orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));
        Check.that(vehicle.active, "Vehicle is not active");
        Check.that(driver.role == Role.COLLECTION_CREW && driver.enabled, "Driver must be an enabled collection crew member");
        Check.that(!routes.existsByVehicleIdAndStatusIn(vehicleId, ACTIVE), "Vehicle is already on an active route");
        Check.that(!routes.existsByDriverIdAndStatusIn(driverId, ACTIVE), "Crew member already has an active route");

        List<PickupRequest> pending = new ArrayList<>(requests.findByZoneIdAndStatusOrderByCreatedAtAsc(zoneId, RequestStatus.PENDING));
        if (pending.isEmpty()) throw new BusinessException("No pending pickup requests in this zone");
        pending.sort(Comparator.comparingInt((PickupRequest r) -> r.bin == null ? 0 : -r.bin.fillLevel)
                .thenComparing(r -> r.createdAt));

        List<PickupRequest> selected = new ArrayList<>();
        double total = 0;
        for (PickupRequest r : pending) {
            if (total + r.estimatedKg <= vehicle.capacityKg) {
                selected.add(r);
                total += r.estimatedKg;
            }
        }
        if (selected.isEmpty()) {
            validateCapacity(pending.get(0).estimatedKg, vehicle.capacityKg); // throws CapacityExceededException
        }
        validateCapacity(total, vehicle.capacityKg);

        double startLat = zone.depotLatitude != null ? zone.depotLatitude
                : selected.stream().mapToDouble(r -> r.latitude).average().orElse(0);
        double startLon = zone.depotLongitude != null ? zone.depotLongitude
                : selected.stream().mapToDouble(r -> r.longitude).average().orElse(0);
        List<GeoPoint> points = selected.stream().map(r -> new GeoPoint(r.id, r.latitude, r.longitude)).toList();
        List<GeoPoint> ordered = RouteOptimizer.nearestNeighbor(points, startLat, startLon);

        CollectionRoute route = new CollectionRoute();
        route.zone = zone;
        route.vehicle = vehicle;
        route.driver = driver;
        route.plannedKg = total;
        route.plannedDistanceKm = Math.round(RouteOptimizer.totalDistanceKm(ordered, startLat, startLon) * 100.0) / 100.0;
        route = routes.save(route);

        Map<Long, PickupRequest> byId = selected.stream().collect(Collectors.toMap(r -> r.id, r -> r));
        int order = 1;
        for (GeoPoint p : ordered) {
            PickupRequest r = byId.get(p.id());
            RouteStop s = new RouteStop();
            s.route = route;
            s.stopOrder = order++;
            s.request = r;
            s.latitude = r.latitude;
            s.longitude = r.longitude;
            s.plannedKg = r.estimatedKg;
            stops.save(s);
            r.status = RequestStatus.SCHEDULED;
            requests.save(r);
            WasteBatch b = batches.findByRequestId(r.id).orElseThrow(() -> new ResourceNotFoundException("Batch for request", r.id));
            b.route = route;
            b.vehicle = vehicle;
            if (b.status == BatchStatus.REPORTED) {
                batchService.transition(b, BatchStatus.SCHEDULED, actor, r.latitude, r.longitude, null, null,
                        "Route #" + route.id, "Assigned to vehicle " + vehicle.plate + ", driver " + driver.fullName
                                + ", stop " + (order - 1));
            } else {
                batches.save(b);
            }
        }
        return route;
    }

    @Transactional
    public void start(Long routeId, User crew) {
        CollectionRoute r = ownedRoute(routeId, crew);
        Check.that(r.status == RouteStatus.PLANNED, "Route has already been started");
        r.status = RouteStatus.IN_PROGRESS;
        r.startedAt = LocalDateTime.now();
        routes.save(r);
    }

    @Transactional
    public void recordPickup(Long stopId, User crew, Map<WasteCategory, Double> kgByCategory, Double lat, Double lon) {
        RouteStop stop = stops.findById(stopId).orElseThrow(() -> new ResourceNotFoundException("Stop", stopId));
        CollectionRoute route = ownedRoute(stop.route.id, crew);
        Check.that(stop.status == StopStatus.PENDING, "This stop has already been processed");
        Check.that(route.status != RouteStatus.COMPLETED, "Route is completed");
        Check.coordinates(lat, lon);
        Check.that(!kgByCategory.isEmpty(), "Enter the collected weight for at least one waste category");
        double total = kgByCategory.values().stream().mapToDouble(Double::doubleValue).sum();
        double already = stops.findByRouteIdOrderByStopOrderAsc(route.id).stream()
                .filter(s -> s.status == StopStatus.COLLECTED && s.collectedKg != null)
                .mapToDouble(s -> s.collectedKg).sum();
        validateCapacity(already + total, route.vehicle.capacityKg);

        if (route.status == RouteStatus.PLANNED) {
            route.status = RouteStatus.IN_PROGRESS;
            route.startedAt = LocalDateTime.now();
        }
        stop.status = StopStatus.COLLECTED;
        stop.collectedKg = total;
        stop.collectedAt = LocalDateTime.now();
        stops.save(stop);

        PickupRequest req = stop.request;
        req.status = RequestStatus.COMPLETED;
        req.completedAt = LocalDateTime.now();
        requests.save(req);
        if (req.bin != null) {
            Bin bin = req.bin;
            bin.fillLevel = 0;
            bin.lastUpdated = LocalDateTime.now();
            bins.save(bin);
        }

        WasteBatch batch = batches.findByRequestId(req.id).orElseThrow(() -> new ResourceNotFoundException("Batch for request", req.id));
        batch.declaredWeightKg = total;
        batches.save(batch);
        WasteCategory dominant = null;
        double max = -1;
        StringBuilder summary = new StringBuilder("Declared composition: ");
        for (Map.Entry<WasteCategory, Double> e : kgByCategory.entrySet()) {
            BatchComposition c = new BatchComposition();
            c.batch = batch;
            c.category = e.getKey();
            c.declaredKg = e.getValue();
            comps.save(c);
            if (e.getValue() > max) { max = e.getValue(); dominant = e.getKey(); }
            summary.append(e.getKey().getLabel()).append(' ').append(String.format("%.1f", e.getValue())).append(" kg; ");
        }
        batchService.transition(batch, BatchStatus.COLLECTED, crew,
                lat != null ? lat : stop.latitude, lon != null ? lon : stop.longitude,
                total, dominant, null, summary.toString());
        completeIfDone(route);
    }

    @Transactional
    public void skip(Long stopId, User crew, String reason) {
        RouteStop stop = stops.findById(stopId).orElseThrow(() -> new ResourceNotFoundException("Stop", stopId));
        CollectionRoute route = ownedRoute(stop.route.id, crew);
        Check.that(stop.status == StopStatus.PENDING, "This stop has already been processed");
        stop.status = StopStatus.SKIPPED;
        stop.note = Check.text(reason, "Reason", 255);
        stops.save(stop);
        PickupRequest req = stop.request;
        req.status = RequestStatus.PENDING; // returns to the queue for re-dispatch
        requests.save(req);
        completeIfDone(route);
    }

    private void completeIfDone(CollectionRoute route) {
        boolean anyPending = stops.findByRouteIdOrderByStopOrderAsc(route.id).stream()
                .anyMatch(s -> s.status == StopStatus.PENDING);
        if (!anyPending) {
            route.status = RouteStatus.COMPLETED;
            route.completedAt = LocalDateTime.now();
            routes.save(route);
        } else {
            routes.save(route);
        }
    }

    private CollectionRoute ownedRoute(Long routeId, User crew) {
        CollectionRoute r = routes.findById(routeId).orElseThrow(() -> new ResourceNotFoundException("Route", routeId));
        Check.that(r.driver.id.equals(crew.id), "This route is not assigned to you");
        return r;
    }

    public List<RouteView> viewsForDriver(Long driverId) {
        return routes.findByDriverIdOrderByCreatedAtDesc(driverId).stream()
                .map(r -> new RouteView(r, stops.findByRouteIdOrderByStopOrderAsc(r.id))).toList();
    }

    public List<RouteView> allViews() {
        return routes.findAllByOrderByCreatedAtDesc().stream()
                .map(r -> new RouteView(r, stops.findByRouteIdOrderByStopOrderAsc(r.id))).toList();
    }
}
