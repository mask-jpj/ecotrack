package com.ecotrack.controller;

import com.ecotrack.model.enums.Role;
import com.ecotrack.service.*;
import com.ecotrack.util.FormParser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin")
public class AdminController extends BaseController {
    private final AnalyticsService analytics;
    private final MasterDataService master;
    private final BinService bins;
    private final RouteService routes;
    private final PickupService pickups;
    private final SettingsService settings;

    public AdminController(UserService userService, AnalyticsService analytics, MasterDataService master,
                           BinService bins, RouteService routes, PickupService pickups, SettingsService settings) {
        super(userService);
        this.analytics = analytics;
        this.master = master;
        this.bins = bins;
        this.routes = routes;
        this.pickups = pickups;
        this.settings = settings;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", analytics.stats());
        return "admin/dashboard";
    }

    @GetMapping("/manage")
    public String manage(Model model) {
        model.addAttribute("zones", master.zones());
        model.addAttribute("bins", bins.all());
        model.addAttribute("vehicles", master.vehicles());
        model.addAttribute("facilities", master.facilities());
        model.addAttribute("sites", master.sites());
        model.addAttribute("users", userService.all());
        model.addAttribute("roles", Role.values());
        model.addAttribute("overflow", settings.overflowThreshold());
        model.addAttribute("overdue", settings.overdueHours());
        model.addAttribute("disposalPct", settings.disposalAlertPercent());
        return "admin/manage";
    }

    @GetMapping("/routes")
    public String routes(Model model) {
        model.addAttribute("pending", pickups.pending());
        model.addAttribute("zones", master.zones());
        model.addAttribute("vehicles", master.vehicles());
        model.addAttribute("crew", userService.activeByRole(Role.COLLECTION_CREW));
        model.addAttribute("routes", routes.allViews());
        return "admin/routes";
    }

    @PostMapping("/zones")
    public String zone(@RequestParam String name, @RequestParam(required = false) String description,
                       @RequestParam(required = false) String depotLat, @RequestParam(required = false) String depotLon,
                       RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> {
            master.createZone(name, description, FormParser.dbl(depotLat), FormParser.dbl(depotLon));
            return "Zone created.";
        });
    }

    @PostMapping("/bins")
    public String bin(@RequestParam String code, @RequestParam(required = false) String address,
                      @RequestParam String lat, @RequestParam String lon, @RequestParam Long zoneId,
                      @RequestParam(defaultValue = "120") double capacityKg, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> {
            Double la = FormParser.dbl(lat);
            Double lo = FormParser.dbl(lon);
            if (la == null || lo == null) throw new com.ecotrack.exception.BusinessException("Coordinates are required");
            bins.create(code, address, la, lo, zoneId, capacityKg);
            return "Bin registered.";
        });
    }

    @PostMapping("/bins/{id}/toggle")
    public String toggleBin(@PathVariable Long id, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { bins.toggle(id); return "Bin updated."; });
    }

    @PostMapping("/bins/{id}/level")
    public String binLevel(@PathVariable Long id, @RequestParam int level, Principal principal, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> bins.updateFillLevel(id, level, me(principal))
                .map(r -> "Fill level updated; collection task #" + r.id + " created.").orElse("Fill level updated."));
    }

    @PostMapping("/vehicles")
    public String vehicle(@RequestParam String plate, @RequestParam(required = false) String model,
                          @RequestParam double capacityKg, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { master.createVehicle(plate, model, capacityKg); return "Vehicle added."; });
    }

    @PostMapping("/vehicles/{id}/toggle")
    public String toggleVehicle(@PathVariable Long id, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { master.toggleVehicle(id); return "Vehicle updated."; });
    }

    @PostMapping("/facilities")
    public String facility(@RequestParam String name, @RequestParam(required = false) String address, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { master.createFacility(name, address); return "Facility added."; });
    }

    @PostMapping("/sites")
    public String site(@RequestParam String name, @RequestParam(required = false) String address,
                       @RequestParam double capacityKg, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { master.createSite(name, address, capacityKg); return "Disposal site added."; });
    }

    @PostMapping("/sites/{id}/toggle")
    public String toggleSite(@PathVariable Long id, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { master.toggleSite(id); return "Disposal site updated."; });
    }

    @PostMapping("/users")
    public String user(@RequestParam String username, @RequestParam String password, @RequestParam String fullName,
                       @RequestParam(required = false) String email, @RequestParam Role role,
                       @RequestParam(required = false) String zoneId, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> {
            userService.create(username, password, fullName, email, role, FormParser.lng(zoneId));
            return "User created.";
        });
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, @RequestParam boolean enable, Principal principal, RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> {
            userService.setEnabled(id, enable, principal.getName());
            return "User updated.";
        });
    }

    @PostMapping("/settings")
    public String settings(@RequestParam int overflow, @RequestParam int overdue, @RequestParam int disposalPct,
                           RedirectAttributes ra) {
        return act(ra, "/admin/manage", () -> { settings.update(overflow, overdue, disposalPct); return "Settings saved."; });
    }

    @PostMapping("/routes/generate")
    public String generate(@RequestParam Long zoneId, @RequestParam Long vehicleId, @RequestParam Long driverId,
                           Principal principal, RedirectAttributes ra) {
        return act(ra, "/admin/routes", () -> {
            var r = routes.generate(zoneId, vehicleId, driverId, me(principal));
            return "Route #" + r.id + " generated (" + r.plannedKg + " kg planned, ~" + r.plannedDistanceKm + " km, nearest-neighbour order).";
        });
    }
}
