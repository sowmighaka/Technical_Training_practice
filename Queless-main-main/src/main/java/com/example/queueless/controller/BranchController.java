package com.example.queueless.controller;

import com.example.queueless.entity.Branch;
import com.example.queueless.entity.Organisation;
import com.example.queueless.repository.BranchRepository;
import com.example.queueless.service.OrganisationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/org/{slug}/branches")
public class BranchController {

    private final OrganisationService organisationService;
    private final BranchRepository branchRepository;

    public BranchController(OrganisationService organisationService,
                            BranchRepository branchRepository) {
        this.organisationService = organisationService;
        this.branchRepository = branchRepository;
    }

    @GetMapping
    public String list(@PathVariable String slug, Model model, Principal principal) {
        Organisation org = organisationService.findBySlug(slug);
        verifyOwner(org, principal);
        model.addAttribute("org", org);
        model.addAttribute("branches", branchRepository.findByOrganisation(org));
        model.addAttribute("newBranch", new Branch());
        return "org/branches";
    }

    @PostMapping("/create")
    public String create(@PathVariable String slug,
                         @RequestParam String name,
                         @RequestParam(required = false) String address,
                         @RequestParam(required = false) String city,
                         @RequestParam(required = false) String state,
                         @RequestParam(required = false) String phone,
                         @RequestParam(defaultValue = "Asia/Kolkata") String timezone,
                         Principal principal,
                         RedirectAttributes ra) {
        Organisation org = organisationService.findBySlug(slug);
        verifyOwner(org, principal);

        Branch branch = new Branch();
        branch.setOrganisation(org);
        branch.setName(name.trim());
        branch.setAddress(address);
        branch.setCity(city);
        branch.setState(state);
        branch.setPhone(phone);
        branch.setTimezone(timezone);
        branchRepository.save(branch);

        ra.addFlashAttribute("success", "Branch \"" + name + "\" created successfully.");
        return "redirect:/org/" + slug + "/branches";
    }

    @PostMapping("/{branchId}/delete")
    public String delete(@PathVariable String slug,
                         @PathVariable Long branchId,
                         Principal principal,
                         RedirectAttributes ra) {
        Organisation org = organisationService.findBySlug(slug);
        verifyOwner(org, principal);

        branchRepository.findByIdAndOrganisation(branchId, org).ifPresent(b -> {
            b.setActive(false);
            branchRepository.save(b);
        });

        ra.addFlashAttribute("success", "Branch deactivated.");
        return "redirect:/org/" + slug + "/branches";
    }

    private void verifyOwner(Organisation org, Principal principal) {
        if (!org.getOwner().getUsername().equals(principal.getName())) {
            throw new RuntimeException("Access denied");
        }
    }
}
