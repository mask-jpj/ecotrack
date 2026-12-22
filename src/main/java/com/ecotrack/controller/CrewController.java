package com.ecotrack.controller;

import com.ecotrack.model.entity.User;
import com.ecotrack.model.enums.WasteCategory;
import com.ecotrack.service.BinService;
import com.ecotrack.service.RouteService;
import com.ecotrack.service.UserService;
import com.ecotrack.util.FormParser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping("/crew")
public class CrewController extends BaseController {
    private final RouteService routes;
    private final BinService bins;

    public CrewController(UserService userService, RouteService routes, BinService bins) {
        super(userService);
        this.routes = routes;
        this.bins = bins;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User u = me(principal);
        model.addAttribute("user", u);
        model.addAttribute("routes", routes.viewsForDriver(u.id));
        model.addAttribute("bins", u.zone != null ? bins.inZone(u.zone.id) : bins.active());
        model.addAttribute("categories", WasteCategory.values());
        return "crew/dashboard";
    }

    @PostMapping("/route/{id}/start")
    public String start(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        return act(ra, "/crew/dashboard", () -> {
            routes.start(id, me(principal));
            return "Route started.";
        });
    }

    @PostMapping("/stop/{id}/collect")
    public String collect(@PathVariable Long id, @RequestParam Map<String, String> params,
                          Principal principal, RedirectAttributes ra) {
        return act(ra, "/crew/dashboard", () -> {
            routes.recordPickup(id, me(principal), FormParser.categoryMap(params, "kg_"),
                    FormParser.dbl(params.get("lat")), FormParser.dbl(params.get("lon")));
            return "Pickup recorded and waste classified.";
        });
    }

    @PostMapping("/stop/{id}/skip")
    public String skip(@PathVariable Long id, @RequestParam String reason, Principal principal, RedirectAttributes ra) {
        return act(ra, "/crew/dashboard", () -> {
            routes.skip(id, me(principal), reason);
            return "Stop skipped; the request returns to the pending queue.";
        });
    }

    @PostMapping("/inspect")
    public String inspect(@RequestParam Long binId, @RequestParam int level, Principal principal, RedirectAttributes ra) {
        return act(ra, "/crew/dashboard", () -> bins.updateFillLevel(binId, level, me(principal))
                .map(r -> "Inspection saved; overflow threshold reached, collection task #" + r.id + " created.")
                .orElse("Inspection saved."));
    }
}
