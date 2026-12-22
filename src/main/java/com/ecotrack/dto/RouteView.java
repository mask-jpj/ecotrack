package com.ecotrack.dto;

import com.ecotrack.model.entity.CollectionRoute;
import com.ecotrack.model.entity.RouteStop;
import com.ecotrack.model.enums.StopStatus;

import java.util.List;

public record RouteView(CollectionRoute route, List<RouteStop> stops) {
    public long pending() {
        return stops.stream().filter(s -> s.status == StopStatus.PENDING).count();
    }
}
