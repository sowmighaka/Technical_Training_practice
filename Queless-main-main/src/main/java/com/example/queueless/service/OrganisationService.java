package com.example.queueless.service;

import com.example.queueless.dto.OrganisationRequest;
import com.example.queueless.entity.Organisation;
import com.example.queueless.entity.User;
import com.example.queueless.enums.OrganisationStatus;
import com.example.queueless.enums.UserRole;
import com.example.queueless.repository.OrganisationRepository;
import com.example.queueless.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganisationService {

    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public OrganisationService(OrganisationRepository organisationRepository,
                                UserRepository userRepository,
                                AuditService auditService) {
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional
    public Organisation registerOrganisation(OrganisationRequest request, String ownerUsername) {

        User owner = userRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String slug = generateUniqueSlug(request.getName());

        Organisation org = new Organisation();
        org.setName(request.getName());
        org.setSlug(slug);
        org.setCategory(request.getCategory());
        org.setDescription(request.getDescription());
        org.setWebsite(request.getWebsite());
        org.setPhone(request.getPhone());
        org.setEmail(request.getEmail());
        org.setOwner(owner);
        org.setStatus(OrganisationStatus.PENDING);

        Organisation saved = organisationRepository.save(org);

        // Promote the user to ORG_ADMIN role
        owner.setRole(UserRole.ORG_ADMIN);
        userRepository.save(owner);

        auditService.log(owner, "ORGANISATION_REGISTERED", "Organisation",
                saved.getId(), "Org: " + saved.getName(), null);

        return saved;
    }

    // Super admin approves an organisation
    @Transactional
    public Organisation approveOrganisation(Long orgId, User approver) {

        Organisation org = findById(orgId);
        org.setStatus(OrganisationStatus.ACTIVE);
        org.setApprovedAt(LocalDateTime.now());
        Organisation saved = organisationRepository.save(org);

        auditService.log(approver, "ORGANISATION_APPROVED", "Organisation",
                orgId, "Approved by: " + approver.getUsername(), null);

        return saved;
    }

    @Transactional
    public Organisation suspendOrganisation(Long orgId, User actor) {
        Organisation org = findById(orgId);
        org.setStatus(OrganisationStatus.SUSPENDED);
        Organisation saved = organisationRepository.save(org);
        auditService.log(actor, "ORGANISATION_SUSPENDED", "Organisation",
                orgId, "Suspended by: " + actor.getUsername(), null);
        return saved;
    }

    @Transactional
    public Organisation rejectOrganisation(Long orgId, User actor) {
        Organisation org = findById(orgId);
        if (org.getStatus() != OrganisationStatus.PENDING) {
            throw new RuntimeException("Only PENDING organisations can be rejected.");
        }
        org.setStatus(OrganisationStatus.REJECTED);
        Organisation saved = organisationRepository.save(org);
        auditService.log(actor, "ORGANISATION_REJECTED", "Organisation",
                orgId, "Rejected by: " + actor.getUsername(), null);
        return saved;
    }

    // Tenant-safe: only returns org if the requesting user is the owner
    public Organisation findByIdForOwner(Long orgId, String username) {

        Organisation org = findById(orgId);

        if (!org.getOwner().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }

        return org;
    }

    public Organisation findById(Long id) {
        return organisationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
    }

    public Organisation findBySlug(String slug) {
        return organisationRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
    }

    public List<Organisation> findByOwner(String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return organisationRepository.findByOwner(owner);
    }

    public List<Organisation> findAllActive() {
        return organisationRepository.findByStatus(OrganisationStatus.ACTIVE);
    }

    public List<Organisation> findPending() {
        return organisationRepository.findByStatusOrderByCreatedAtDesc(OrganisationStatus.PENDING);
    }

    // Converts "City Hospital" → "city-hospital", handles duplicates with suffix
    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-");

        String slug = base;
        int counter = 1;

        while (organisationRepository.existsBySlug(slug)) {
            slug = base + "-" + counter;
            counter++;
        }

        return slug;
    }
}
