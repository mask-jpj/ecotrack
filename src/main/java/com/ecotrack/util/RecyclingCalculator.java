package com.ecotrack.util;

/**
 * Recycling rate = verified recycled kg / verified kg of batches with a final outcome
 * (RECYCLED or DISPOSED). Unverified material is never counted.
 */
public final class RecyclingCalculator {
    private RecyclingCalculator() {}

    public static double percent(double recycledKg, double processedVerifiedKg) {
        if (processedVerifiedKg <= 0) return 0;
        double p = recycledKg / processedVerifiedKg * 100.0;
        return Math.round(Math.min(p, 100.0) * 100.0) / 100.0;
    }
}
