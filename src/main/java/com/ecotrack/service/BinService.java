package com.ecotrack.service;

import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.Bin;
import com.ecotrack.model.entity.PickupRequest;
import com.ecotrack.model.entity.User;
import com.ecotrack.model.entity.Zone;
import com.ecotrack.repository.BinRepository;
import com.ecotrack.repository.ZoneRepository;
import com.ecotrack.util.Check;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BinService {
    private final BinRepository bins;
    private final ZoneRepository zones;
    private final PickupService pickups;
    private final SettingsService settings;

    public BinService(BinRepository bins, ZoneRepository zones, PickupService pickups, SettingsService settings) {
        this.bins = bins;
        this.zones = zones;
        this.pickups = pickups;
        this.settings = settings;
    }

    @Transactional
    public Bin create(String code, String address, double lat, double lon, Long zoneId, double capacityKg) {
        String c = Check.text(code, "Bin code", 40);
        Check.that(!bins.existsByCode(c), "A bin with this code already exists");
        Check.that(capacityKg > 0, "Capacity must be positive");
        Check.coordinates(lat, lon);
        Zone z = zones.findById(zoneId).orElseThrow(() -> new ResourceNotFoundException("Zone", zoneId));
        Bin b = new Bin();
        b.code = c;
        b.address = address == null ? null : address.trim();
        b.latitude = lat;
        b.longitude = lon;
        b.zone = z;
        b.capacityKg = capacityKg;
        return bins.save(b);
    }

    /**
     * Records a manual fill-level reading (citizen report, crew inspection or admin).
     * Reaching the overflow threshold automatically creates a collection task.
     */
    @Transactional
    public Optional<PickupRequest> updateFillLevel(Long binId, int level, User actor) {
        Check.that(level >= 0 && level <= 100, "Fill level must be between 0 and 100");
        Bin bin = bins.findById(binId).orElseThrow(() -> new ResourceNotFoundException("Bin", binId));
        Check.that(bin.active, "This bin is not active");
        bin.fillLevel = level;
        bin.lastUpdated = LocalDateTime.now();
        bins.save(bin);
        if (level >= settings.overflowThreshold()) {
            return pickups.createOverflowTask(bin, actor);
        }
        return Optional.empty();
    }

    @Transactional
    public void toggle(Long id) {
        Bin b = bins.findById(id).orElseThrow(() -> new ResourceNotFoundException("Bin", id));
        b.active = !b.active;
        bins.save(b);
    }

    public List<Bin> active() { return bins.findByActiveTrueOrderByCodeAsc(); }
    public List<Bin> all() { return bins.findAll(); }
    public List<Bin> inZone(Long zoneId) { return bins.findByZoneIdAndActiveTrueOrderByCodeAsc(zoneId); }
}
