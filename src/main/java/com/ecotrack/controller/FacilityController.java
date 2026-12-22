package com.ecotrack.controller;

import com.ecotrack.model.enums.BatchStatus;
import com.ecotrack.service.*;
import com.ecotrack.util.FormParser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping("/facility")
public class FacilityController extends BaseController {
    private final FacilityService facility;
    private final MasterDataService master;
    private final DisposalService disposal;
    private final AnalyticsService analytics;

    public FacilityController(UserService userService, FacilityService facility, MasterDataService master,
                              DisposalService disposal, AnalyticsService analytics) {
        super(userService);
        this.facility = facility;
        this.master = master;
        this.disposal = disposal;
        this.analytics = analytics;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("incoming", facility.views(BatchStatus.COLLECTED));
        model.addAttribute("sorted", facility.views(BatchStatus.SORTED));
        model.addAttribute("flagged", facility.flagged());
        model.addAttribute("recent", facility.recent(15));
        model.addAttribute("facilities", master.facilities());
        model.addAttribute("sites", master.sites());
        model.addAttribute("vehicles", master.vehicles());
        model.addAttribute("categories", com.ecotrack.model.enums.WasteCategory.values());
        model.addAttribute("stats", analytics.stats());
        return "facility/dashboard";
    }

    @PostMapping("/receive/{id}")
    public String receive(@PathVariable Long id, @RequestParam Long facilityId, RedirectAttributes ra) {
        return act(ra, "/facility/dashboard", () -> { facility.receive(id, facilityId); return "Batch received."; });
    }

    @PostMapping("/verify/{id}")
    public String verify(@PathVariable Long id, @RequestParam Map<String, String> params,
                         Principal principal, RedirectAttributes ra) {
        return act(ra, "/facility/dashboard", () -> {
            var b = facility.verify(id, FormParser.categoryMap(params, "kg_"), me(principal));
            return "Batch " + b.batchCode + " verified."
                    + (b.weightDiscrepancy ? " Weight discrepancy flagged." : "")
                    + (b.categoryMismatch ? " Category mismatch flagged." : "");
        });
    }

    @PostMapping("/recycle/{id}")
    public String recycle(@PathVariable Long id, @RequestParam Map<String, String> params,
                          @RequestParam String destination, Principal principal, RedirectAttributes ra) {
        return act(ra, "/facility/dashboard", () -> {
            facility.recycle(id, FormParser.categoryMap(params, "kg_"), destination, me(principal));
            return "Recycling outcome recorded.";
        });
    }

    @PostMapping("/dispose/{id}")
    public String dispose(@PathVariable Long id, @RequestParam Long siteId,
                          @RequestParam(required = false) String vehicleId, Principal principal, RedirectAttributes ra) {
        return act(ra, "/facility/dashboard", () -> {
            facility.dispose(id, siteId, FormParser.lng(vehicleId), me(principal));
            return "Batch disposed and intake recorded.";
        });
    }

    @PostMapping("/intake")
    public String intake(@RequestParam Long siteId, @RequestParam(required = false) String vehicleId,
                         @RequestParam double weightKg, Principal principal, RedirectAttributes ra) {
        return act(ra, "/facility/dashboard", () -> {
            disposal.recordIntake(siteId, FormParser.lng(vehicleId), weightKg, null, me(principal));
            return "Disposal intake recorded.";
        });
    }
}
