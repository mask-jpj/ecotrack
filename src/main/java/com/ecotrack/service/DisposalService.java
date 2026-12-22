package com.ecotrack.service;

import com.ecotrack.exception.CapacityExceededException;
import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.*;
import com.ecotrack.repository.DisposalRecordRepository;
import com.ecotrack.repository.DisposalSiteRepository;
import com.ecotrack.repository.VehicleRepository;
import com.ecotrack.util.Check;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DisposalService {
    private final DisposalSiteRepository sites;
    private final DisposalRecordRepository records;
    private final VehicleRepository vehicles;
    private final SettingsService settings;

    public DisposalService(DisposalSiteRepository sites, DisposalRecordRepository records,
                           VehicleRepository vehicles, SettingsService settings) {
        this.sites = sites;
        this.records = records;
        this.vehicles = vehicles;
        this.settings = settings;
    }

    /** Records a vehicle's intake at a site. Rejects intake that would exceed site capacity. */
    @Transactional
    public DisposalRecord recordIntake(Long siteId, Long vehicleId, double weightKg, WasteBatch batch, User actor) {
        Check.that(weightKg > 0, "Weight must be positive");
        DisposalSite site = sites.findById(siteId).orElseThrow(() -> new ResourceNotFoundException("Disposal site", siteId));
        Check.that(site.active, "Disposal site is not active");
        if (site.currentLoadKg + weightKg > site.capacityKg + 1e-9) {
            throw new CapacityExceededException(String.format("Site %s has only %.1f kg of free capacity",
                    site.name, site.capacityKg - site.currentLoadKg));
        }
        Vehicle vehicle = vehicleId == null ? null
                : vehicles.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        site.currentLoadKg += weightKg;
        sites.save(site);
        DisposalRecord r = new DisposalRecord();
        r.site = site;
        r.vehicle = vehicle;
        r.batch = batch;
        r.weightKg = weightKg;
        r.recordedBy = actor;
        return records.save(r);
    }

    public List<DisposalSite> alertSites() {
        int pct = settings.disposalAlertPercent();
        return sites.findAllByOrderByNameAsc().stream().filter(s -> s.atOrAbove(pct)).toList();
    }

    public List<DisposalRecord> records() { return records.findAllByOrderByRecordedAtDesc(); }
}
