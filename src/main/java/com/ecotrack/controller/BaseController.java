package com.ecotrack.controller;

import com.ecotrack.exception.BusinessException;
import com.ecotrack.model.entity.User;
import com.ecotrack.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.function.Supplier;

/** Shared helpers: resolves the current user and turns business errors into flash messages. */
public abstract class BaseController {
    protected final UserService userService;

    protected BaseController(UserService userService) {
        this.userService = userService;
    }

    protected User me(Principal principal) {
        return userService.byUsername(principal.getName());
    }

    /** Runs the action; the supplier returns the success message. */
    protected String act(RedirectAttributes ra, String redirect, Supplier<String> action) {
        try {
            ra.addFlashAttribute("msg", action.get());
        } catch (BusinessException e) {
            ra.addFlashAttribute("err", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("err", "The data conflicts with an existing record.");
        }
        return "redirect:" + redirect;
    }
}
