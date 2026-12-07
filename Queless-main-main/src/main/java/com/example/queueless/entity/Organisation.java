package com.example.queueless.entity;

import com.example.queueless.enums.OrganisationStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "organisations", indexes = {
    @Index(name = "idx_org_slug",     columnList = "slug"),
    @Index(name = "idx_org_owner",    columnList = "owner_id"),
    @Index(name = "idx_org_status",   columnList = "status")
})
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    // URL-friendly unique identifier e.g. "city-hospital", "abc-bank"
    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(length = 80)
    private String category; // Hospital, Bank, Salon, etc.

    @Column(length = 500)
    private String description;

    @Column(length = 200)
    private String website;

    @Column(length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    // The user who registered this organisation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrganisationStatus status = OrganisationStatus.PENDING;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Organisation() {}

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public OrganisationStatus getStatus() { return status; }
    public void setStatus(OrganisationStatus status) { this.status = status; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
