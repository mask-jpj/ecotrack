package com.ecotrack.dto;

import com.ecotrack.model.entity.BatchComposition;
import com.ecotrack.model.entity.WasteBatch;
import com.ecotrack.model.enums.WasteCategory;

import java.util.List;

public record BatchView(WasteBatch batch, List<BatchComposition> comps) {
    public double declared(WasteCategory c) {
        return comps.stream().filter(x -> x.category == c).mapToDouble(x -> x.declaredKg).sum();
    }

    public double verified(WasteCategory c) {
        return comps.stream().filter(x -> x.category == c && x.verifiedKg != null).mapToDouble(x -> x.verifiedKg).sum();
    }
}
