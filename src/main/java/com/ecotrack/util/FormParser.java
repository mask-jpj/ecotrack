package com.ecotrack.util;

import com.ecotrack.exception.BusinessException;
import com.ecotrack.model.enums.WasteCategory;

import java.util.EnumMap;
import java.util.Map;

public final class FormParser {
    private FormParser() {}

    public static Double dbl(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            double d = Double.parseDouble(s.trim());
            if (Double.isNaN(d) || Double.isInfinite(d)) throw new NumberFormatException();
            return d;
        } catch (NumberFormatException e) {
            throw new BusinessException("Invalid number: " + s);
        }
    }

    public static Long lng(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("Invalid id: " + s);
        }
    }

    /** Reads parameters named prefix + CATEGORY (e.g. kg_PLASTIC); blank or zero values are skipped. */
    public static Map<WasteCategory, Double> categoryMap(Map<String, String> params, String prefix) {
        Map<WasteCategory, Double> map = new EnumMap<>(WasteCategory.class);
        for (WasteCategory c : WasteCategory.values()) {
            Double v = dbl(params.get(prefix + c.name()));
            if (v == null) continue;
            if (v < 0) throw new BusinessException("Weights cannot be negative");
            if (v > 0) map.put(c, v);
        }
        return map;
    }
}
