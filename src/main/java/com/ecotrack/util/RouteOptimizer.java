package com.ecotrack.util;

import java.util.ArrayList;
import java.util.List;

/** Nearest-neighbour heuristic. Fast and practical, but NOT guaranteed to be globally optimal. */
public final class RouteOptimizer {
    private RouteOptimizer() {}

    public record GeoPoint(long id, double lat, double lon) {}

    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * r * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    public static List<GeoPoint> nearestNeighbor(List<GeoPoint> points, double startLat, double startLon) {
        List<GeoPoint> remaining = new ArrayList<>(points);
        List<GeoPoint> ordered = new ArrayList<>();
        double curLat = startLat;
        double curLon = startLon;
        while (!remaining.isEmpty()) {
            GeoPoint best = null;
            double bestDist = Double.MAX_VALUE;
            for (GeoPoint p : remaining) {
                double d = distanceKm(curLat, curLon, p.lat(), p.lon());
                if (d < bestDist) { bestDist = d; best = p; }
            }
            ordered.add(best);
            remaining.remove(best);
            curLat = best.lat();
            curLon = best.lon();
        }
        return ordered;
    }

    public static double totalDistanceKm(List<GeoPoint> ordered, double startLat, double startLon) {
        double total = 0, lat = startLat, lon = startLon;
        for (GeoPoint p : ordered) {
            total += distanceKm(lat, lon, p.lat(), p.lon());
            lat = p.lat();
            lon = p.lon();
        }
        return total;
    }
}
