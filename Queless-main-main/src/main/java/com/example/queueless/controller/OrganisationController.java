package com.example.queueless.controller;

import com.example.queueless.dto.OrganisationRequest;
import com.example.queueless.service.OrganisationService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class OrganisationController {

    private final OrganisationService organisationService;

    public OrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    @GetMapping("/register-organisation")
    public String showRegisterForm(Model model) {
        model.addAttribute("orgRequest", new OrganisationRequest());
        return "org/register";
    }

    @PostMapping("/register-organisation")
    public String registerOrganisation(
            @Valid @ModelAttribute("orgRequest") OrganisationRequest request,
            BindingResult bindingResult,
            Principal principal,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (principal == null) {
            redirectAttributes.addFlashAttribute("info", "Please log in or register first to submit your organisation.");
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            return "org/register";
        }

        try {
            organisationService.registerOrganisation(request, principal.getName());
            redirectAttributes.addFlashAttribute("info",
                "Organisation submitted! Please log in again so your new role takes effect.");
            return "redirect:/relogin";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "org/register";
        }
    }

    @GetMapping("/org/dashboard")
    public String orgDashboard(Model model, Principal principal) {
        model.addAttribute("organisations",
                organisationService.findByOwner(principal.getName()));
        return "org/dashboard";
    }
}
