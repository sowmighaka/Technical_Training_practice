package com.example.queueless.controller;

import com.example.queueless.service.OrganisationService;
import com.example.queueless.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/super-admin")
public class AdminController {

    private final OrganisationService organisationService;
    private final UserService userService;

    public AdminController(OrganisationService organisationService, UserService userService) {
        this.organisationService = organisationService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pendingOrgs", organisationService.findPending());
        model.addAttribute("activeOrgs", organisationService.findAllActive());
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalOrgs", userService.countAllOrgs());
        return "admin/dashboard";
    }

    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            organisationService.approveOrganisation(id,
                    userService.findByUsername(principal.getName()));
            ra.addFlashAttribute("success", "Organisation approved.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/super-admin/dashboard";
    }

    @PostMapping("/reject/{id}")
    public String reject(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            organisationService.rejectOrganisation(id,
                    userService.findByUsername(principal.getName()));
            ra.addFlashAttribute("success", "Organisation rejected.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/super-admin/dashboard";
    }

    @PostMapping("/suspend/{id}")
    public String suspend(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            organisationService.suspendOrganisation(id,
                    userService.findByUsername(principal.getName()));
            ra.addFlashAttribute("success", "Organisation suspended.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/super-admin/dashboard";
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("pendingOrgs", organisationService.findPending());
        model.addAttribute("activeOrgs", organisationService.findAllActive());
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalOrgs", userService.countAllOrgs());
        return "admin/dashboard";
    }
}
