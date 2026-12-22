package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface PickupRequestRepository extends JpaRepository<PickupRequest, Long> {
    List<PickupRequest> findByCitizenIdOrderByCreatedAtDesc(Long citizenId);
    List<PickupRequest> findByStatusInOrderByCreatedAtAsc(Collection<RequestStatus> statuses);
    List<PickupRequest> findByZoneIdAndStatusOrderByCreatedAtAsc(Long zoneId, RequestStatus status);
    boolean existsByBinIdAndStatusIn(Long binId, Collection<RequestStatus> statuses);
    long countByStatus(RequestStatus status);
    List<PickupRequest> findAllByOrderByCreatedAtDesc();
}
