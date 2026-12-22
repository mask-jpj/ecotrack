package com.ecotrack.controller;

import com.ecotrack.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/regulator")
public class RegulatorController extends BaseController {
    private final AnalyticsService analytics;
    private final LedgerService ledger;
    private final DisposalService disposal;

    public RegulatorController(UserService userService, AnalyticsService analytics, LedgerService ledger,
                               DisposalService disposal) {
        super(userService);
        this.analytics = analytics;
        this.ledger = ledger;
        this.disposal = disposal;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String code, Model model) {
        model.addAttribute("stats", analytics.stats());
        model.addAttribute("events", ledger.all().stream().limit(100).toList());
        model.addAttribute("eventCount", ledger.count());
        model.addAttribute("disposals", disposal.records().stream().limit(50).toList());
        model.addAttribute("alertSites", disposal.alertSites());
        if (code != null && !code.isBlank()) {
            model.addAttribute("code", code.trim());
            model.addAttribute("trace", ledger.historyOf(code.trim()));
        }
        return "regulator/dashboard";
    }
}
