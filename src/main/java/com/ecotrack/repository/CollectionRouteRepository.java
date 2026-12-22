package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface CollectionRouteRepository extends JpaRepository<CollectionRoute, Long> {
    List<CollectionRoute> findByDriverIdOrderByCreatedAtDesc(Long driverId);
    List<CollectionRoute> findAllByOrderByCreatedAtDesc();
    boolean existsByVehicleIdAndStatusIn(Long vehicleId, Collection<RouteStatus> statuses);
    boolean existsByDriverIdAndStatusIn(Long driverId, Collection<RouteStatus> statuses);
    long countByStatus(RouteStatus status);
}
