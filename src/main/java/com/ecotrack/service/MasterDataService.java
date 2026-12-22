package com.ecotrack.service;

import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.DisposalSite;
import com.ecotrack.model.entity.Facility;
import com.ecotrack.model.entity.Vehicle;
import com.ecotrack.model.entity.Zone;
import com.ecotrack.repository.DisposalSiteRepository;
import com.ecotrack.repository.FacilityRepository;
import com.ecotrack.repository.VehicleRepository;
import com.ecotrack.repository.ZoneRepository;
import com.ecotrack.util.Check;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Administrator-managed reference data: zones, vehicles, facilities, disposal sites. */
@Service
public class MasterDataService {
    private final ZoneRepository zones;
    private final VehicleRepository vehicles;
    private final FacilityRepository facilities;
    private final DisposalSiteRepository sites;

    public MasterDataService(ZoneRepository zones, VehicleRepository vehicles,
                             FacilityRepository facilities, DisposalSiteRepository sites) {
        this.zones = zones;
        this.vehicles = vehicles;
        this.facilities = facilities;
        this.sites = sites;
    }

    @Transactional
    public Zone createZone(String name, String description, Double depotLat, Double depotLon) {
        Check.coordinates(depotLat, depotLon);
        Zone z = new Zone();
        z.name = Check.text(name, "Zone name", 80);
        z.description = description == null ? null : description.trim();
        z.depotLatitude = depotLat;
        z.depotLongitude = depotLon;
        return zones.save(z);
    }

    @Transactional
    public Vehicle createVehicle(String plate, String model, double capacityKg) {
        String p = Check.text(plate, "Plate", 30);
        Check.that(capacityKg > 0, "Capacity must be positive");
        Check.that(!vehicles.existsByPlate(p), "A vehicle with this plate already exists");
        Vehicle v = new Vehicle();
        v.plate = p;
        v.model = model == null ? null : model.trim();
        v.capacityKg = capacityKg;
        return vehicles.save(v);
    }

    @Transactional
    public void toggleVehicle(Long id) {
        Vehicle v = vehicles.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        v.active = !v.active;
        vehicles.save(v);
    }

    @Transactional
    public Facility createFacility(String name, String address) {
        String n = Check.text(name, "Facility name", 100);
        Check.that(!facilities.existsByName(n), "A facility with this name already exists");
        Facility f = new Facility();
        f.name = n;
        f.address = address == null ? null : address.trim();
        return facilities.save(f);
    }

    @Transactional
    public DisposalSite createSite(String name, String address, double capacityKg) {
        String n = Check.text(name, "Site name", 100);
        Check.that(capacityKg > 0, "Capacity must be positive");
        Check.that(!sites.existsByName(n), "A site with this name already exists");
        DisposalSite s = new DisposalSite();
        s.name = n;
        s.address = address == null ? null : address.trim();
        s.capacityKg = capacityKg;
        return sites.save(s);
    }

    @Transactional
    public void toggleSite(Long id) {
        DisposalSite s = sites.findById(id).orElseThrow(() -> new ResourceNotFoundException("Disposal site", id));
        s.active = !s.active;
        sites.save(s);
    }

    public List<Zone> zones() { return zones.findAllByOrderByNameAsc(); }
    public List<Vehicle> vehicles() { return vehicles.findAllByOrderByPlateAsc(); }
    public List<Facility> facilities() { return facilities.findAllByOrderByNameAsc(); }
    public List<DisposalSite> sites() { return sites.findAllByOrderByNameAsc(); }
}
