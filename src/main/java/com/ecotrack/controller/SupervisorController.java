package com.ecotrack.controller;

import com.ecotrack.model.enums.ComplaintStatus;
import com.ecotrack.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/supervisor")
public class SupervisorController extends BaseController {
    private final AnalyticsService analytics;
    private final PickupService pickups;
    private final ComplaintService complaints;
    private final FacilityService facility;
    private final SettingsService settings;

    public SupervisorController(UserService userService, AnalyticsService analytics, PickupService pickups,
                                ComplaintService complaints, FacilityService facility, SettingsService settings) {
        super(userService);
        this.analytics = analytics;
        this.pickups = pickups;
        this.complaints = complaints;
        this.facility = facility;
        this.settings = settings;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", analytics.stats());
        model.addAttribute("overdue", pickups.overdue());
        model.addAttribute("complaints", complaints.unresolved());
        model.addAttribute("flagged", facility.flagged());
        model.addAttribute("overdueHours", settings.overdueHours());
        model.addAttribute("statuses", ComplaintStatus.values());
        return "supervisor/dashboard";
    }

    @PostMapping("/complaints/{id}")
    public String complaint(@PathVariable Long id, @RequestParam ComplaintStatus status,
                            @RequestParam(required = false) String note, Principal principal, RedirectAttributes ra) {
        return act(ra, "/supervisor/dashboard", () -> {
            complaints.updateStatus(id, status, note, me(principal));
            return "Complaint updated.";
        });
    }
}
