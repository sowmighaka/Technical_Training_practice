package com.example.queueless.controller;

import com.example.queueless.entity.Branch;
import com.example.queueless.entity.Organisation;
import com.example.queueless.entity.Queue;
import com.example.queueless.repository.BranchRepository;
import com.example.queueless.repository.QueueRepository;
import com.example.queueless.service.OrganisationService;
import com.example.queueless.service.QueueService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/org/{slug}/queues")
public class QueueManagementController {

    private final OrganisationService organisationService;
    private final BranchRepository branchRepository;
    private final QueueRepository queueRepository;
    private final QueueService queueService;

    public QueueManagementController(OrganisationService organisationService,
                                     BranchRepository branchRepository,
                                     QueueRepository queueRepository,
                                     QueueService queueService) {
        this.organisationService = organisationService;
        this.branchRepository = branchRepository;
        this.queueRepository = queueRepository;
        this.queueService = queueService;
    }

    @GetMapping
    public String list(@PathVariable String slug, Model model, Principal principal) {
        Organisation org = organisationService.findBySlug(slug);
        verifyOwner(org, principal);

        List<Branch> branches = branchRepository.findByOrganisationAndActiveTrue(org);
        List<Queue> queues = queueRepository.findByBranchInAndQueueDate(
                branches, LocalDate.now());

        model.addAttribute("org", org);
        model.addAttribute("branches", branches);
        model.addAttribute("queues", queues);
        return "org/queues";
    }

    @PostMapping("/create")
    public String create(@PathVariable String slug,
                         @RequestParam Long branchId,
                         @RequestParam String queueName,
                         @RequestParam(defaultValue = "A") String prefix,
                         @RequestParam(required = false) String description,
                         @RequestParam(defaultValue = "100") int capacity,
                         @RequestParam(defaultValue = "5") int avgServiceMinutes,
                         Principal principal,
                         RedirectAttributes ra) {

        Organisation org = organisationService.findBySlug(slug);
        verifyOwner(org, principal);

        Branch branch = branchRepository.findByIdAndOrganisation(branchId, org)
                .orElseThrow(() -> new RuntimeException("Branch not found"));

        Queue queue = new Queue();
        queue.setBranch(branch);
        queue.setQueueName(queueName.trim());
        queue.setPrefix(prefix.trim().toUpperCase());
        queue.setDescription(description);
        queue.setCapacity(capacity);
        queue.setAvgServiceMinutes(avgServiceMinutes);
        queue.setStatus("OPEN");
        queue.setQueueDate(LocalDate.now());
        queueRepository.save(queue);

        ra.addFlashAttribute("success", "Queue \"" + queueName + "\" created.");
        return "redirect:/org/" + slug + "/queues";
    }

    @PostMapping("/{queueId}/open")
    public String openQueue(@PathVariable String slug,
                            @PathVariable Long queueId,
                            Principal principal,
                            RedirectAttributes ra) {
        Queue queue = getOwnedQueue(slug, queueId, principal);
        queue.setStatus("OPEN");
        queueRepository.save(queue);
        ra.addFlashAttribute("success", "Queue opened.");
        return "redirect:/org/" + slug + "/queues";
    }

    @PostMapping("/{queueId}/pause")
    public String pauseQueue(@PathVariable String slug,
                             @PathVariable Long queueId,
                             Principal principal,
                             RedirectAttributes ra) {
        getOwnedQueue(slug, queueId, principal); // ownership check
        try {
            queueService.pauseQueue(queueId);
            ra.addFlashAttribute("success", "Queue paused.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/org/" + slug + "/queues";
    }

    @PostMapping("/{queueId}/resume")
    public String resumeQueue(@PathVariable String slug,
                              @PathVariable Long queueId,
                              Principal principal,
                              RedirectAttributes ra) {
        getOwnedQueue(slug, queueId, principal);
        try {
            queueService.resumeQueue(queueId);
            ra.addFlashAttribute("success", "Queue resumed.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/org/" + slug + "/queues";
    }

    @PostMapping("/{queueId}/close")
    public String closeQueue(@PathVariable String slug,
                             @PathVariable Long queueId,
                             Principal principal,
                             RedirectAttributes ra) {
        getOwnedQueue(slug, queueId, principal);
        try {
            // Route through QueueService so SSE fires and waiting customers are notified
            queueService.closeQueue(queueId);
            ra.addFlashAttribute("success", "Queue closed.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/org/" + slug + "/queues";
    }

    private Queue getOwnedQueue(String slug, Long queueId, Principal principal) {
        Organisation org = organisationService.findBySlug(slug);
        verifyOwner(org, principal);
        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue not found"));
        if (!queue.getBranch().getOrganisation().getId().equals(org.getId())) {
            throw new RuntimeException("Access denied");
        }
        return queue;
    }

    private void verifyOwner(Organisation org, Principal principal) {
        if (!org.getOwner().getUsername().equals(principal.getName())) {
            throw new RuntimeException("Access denied");
        }
    }
}
