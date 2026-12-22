package com.ecotrack.controller;

import com.ecotrack.exception.BusinessException;
import com.ecotrack.model.enums.WasteCategory;
import com.ecotrack.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController extends BaseController {

    public AuthController(UserService userService) {
        super(userService);
    }

    private static boolean loggedIn(Authentication a) {
        return a != null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken);
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        return loggedIn(auth) ? "redirect:/dashboard" : "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password,
                           @RequestParam String confirm, @RequestParam String fullName,
                           @RequestParam(required = false) String email, RedirectAttributes ra) {
        try {
            userService.registerCitizen(username, password, confirm, fullName, email);
            ra.addFlashAttribute("msg", "Registration successful. Please log in.");
            return "redirect:/login";
        } catch (BusinessException e) {
            ra.addFlashAttribute("err", e.getMessage());
            return "redirect:/register";
        }
    }

    /** Sends each role to its own dashboard. */
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        for (GrantedAuthority g : auth.getAuthorities()) {
            switch (g.getAuthority()) {
                case "ROLE_CITIZEN": return "redirect:/citizen/dashboard";
                case "ROLE_COLLECTION_CREW": return "redirect:/crew/dashboard";
                case "ROLE_ADMINISTRATOR": return "redirect:/admin/dashboard";
                case "ROLE_FACILITY_OPERATOR": return "redirect:/facility/dashboard";
                case "ROLE_SUPERVISOR": return "redirect:/supervisor/dashboard";
                case "ROLE_REGULATOR": return "redirect:/regulator/dashboard";
                default: break;
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/guidance")
    public String guidance(Model model) {
        model.addAttribute("categories", WasteCategory.values());
        return "guidance";
    }
}
