package com.ecotrack.util;

import com.ecotrack.model.enums.WasteCategory;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DiscrepancyAnalyzer {
    public static final double WEIGHT_TOLERANCE_PERCENT = 10.0;
    public static final double CATEGORY_TOLERANCE_PERCENT = 10.0;
    public static final double CATEGORY_MIN_KG = 0.5;

    private DiscrepancyAnalyzer() {}

    public static boolean weightDiscrepancy(double declaredKg, double verifiedKg) {
        if (declaredKg <= 0) return verifiedKg > 0;
        return Math.abs(verifiedKg - declaredKg) / declaredKg * 100.0 > WEIGHT_TOLERANCE_PERCENT;
    }

    public static List<WasteCategory> categoryMismatches(Map<WasteCategory, Double> declared,
                                                         Map<WasteCategory, Double> verified) {
        Set<WasteCategory> all = EnumSet.noneOf(WasteCategory.class);
        all.addAll(declared.keySet());
        all.addAll(verified.keySet());
        List<WasteCategory> result = new ArrayList<>();
        for (WasteCategory c : all) {
            double d = declared.getOrDefault(c, 0.0);
            double v = verified.getOrDefault(c, 0.0);
            double allowed = Math.max(CATEGORY_MIN_KG, Math.max(d, v) * CATEGORY_TOLERANCE_PERCENT / 100.0);
            if (Math.abs(d - v) > allowed) result.add(c);
        }
        return result;
    }
}
