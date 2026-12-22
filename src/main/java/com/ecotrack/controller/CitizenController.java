package com.ecotrack.controller;

import com.ecotrack.model.entity.User;
import com.ecotrack.service.*;
import com.ecotrack.util.FormParser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/citizen")
public class CitizenController extends BaseController {
    private final PickupService pickups;
    private final BinService bins;
    private final ComplaintService complaints;
    private final MasterDataService master;
    private final SettingsService settings;

    public CitizenController(UserService userService, PickupService pickups, BinService bins,
                             ComplaintService complaints, MasterDataService master, SettingsService settings) {
        super(userService);
        this.pickups = pickups;
        this.bins = bins;
        this.complaints = complaints;
        this.master = master;
        this.settings = settings;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User u = me(principal);
        model.addAttribute("user", u);
        model.addAttribute("requests", pickups.forCitizen(u.id));
        model.addAttribute("complaints", complaints.forCitizen(u.id));
        model.addAttribute("bins", bins.active());
        model.addAttribute("zones", master.zones());
        model.addAttribute("overdueHours", settings.overdueHours());
        model.addAttribute("threshold", settings.overflowThreshold());
        return "citizen/dashboard";
    }

    @PostMapping("/request")
    public String request(Principal principal, @RequestParam(required = false) String binId,
                          @RequestParam(required = false) String zoneId, @RequestParam(required = false) String lat,
                          @RequestParam(required = false) String lon, @RequestParam(required = false) String notes,
                          RedirectAttributes ra) {
        return act(ra, "/citizen/dashboard", () -> {
            pickups.request(me(principal), FormParser.lng(binId), FormParser.lng(zoneId),
                    FormParser.dbl(lat), FormParser.dbl(lon), notes);
            return "Pickup request submitted.";
        });
    }

    @PostMapping("/bin-report")
    public String binReport(Principal principal, @RequestParam Long binId, @RequestParam int level, RedirectAttributes ra) {
        return act(ra, "/citizen/dashboard", () -> bins.updateFillLevel(binId, level, me(principal))
                .map(r -> "Report saved. The bin is at or above the overflow threshold: collection task #" + r.id + " created.")
                .orElse("Bin status report saved."));
    }

    @PostMapping("/complaint")
    public String complaint(Principal principal, @RequestParam(required = false) String zoneId,
                            @RequestParam String subject, @RequestParam String description, RedirectAttributes ra) {
        return act(ra, "/citizen/dashboard", () -> {
            complaints.submit(me(principal), FormParser.lng(zoneId), subject, description);
            return "Complaint submitted.";
        });
    }
}
