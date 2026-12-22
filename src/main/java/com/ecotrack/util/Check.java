package com.ecotrack.util;

import com.ecotrack.exception.BusinessException;

public final class Check {
    private Check() {}

    public static void that(boolean condition, String message) {
        if (!condition) throw new BusinessException(message);
    }

    public static String text(String s, String field, int max) {
        if (s == null || s.isBlank()) throw new BusinessException(field + " is required");
        String t = s.trim();
        if (t.length() > max) throw new BusinessException(field + " must be at most " + max + " characters");
        return t;
    }

    public static void coordinates(Double lat, Double lon) {
        if (lat == null && lon == null) return;
        that(lat != null && lon != null, "Provide both latitude and longitude");
        that(lat >= -90 && lat <= 90, "Latitude must be between -90 and 90");
        that(lon >= -180 && lon <= 180, "Longitude must be between -180 and 180");
    }
}
