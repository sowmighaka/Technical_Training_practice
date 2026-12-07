package com.example.queueless.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "queues", indexes = {
    @Index(name = "idx_queue_branch", columnList = "branch_id"),
    @Index(name = "idx_queue_date",   columnList = "queue_date"),
    @Index(name = "idx_queue_status", columnList = "status")
})
public class Queue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(name = "queue_name", nullable = false, length = 150)
    private String queueName;

    // Token prefix e.g. "A" → tokens A001, A002...
    @Column(nullable = false, length = 5)
    private String prefix = "A";

    @Column(length = 500)
    private String description;

    // OPEN, PAUSED, CLOSED
    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(nullable = false)
    private int capacity = 100;

    @Column(name = "current_token", nullable = false)
    private int currentToken = 0;

    @Column(name = "last_token", nullable = false)
    private int lastToken = 0;

    @Column(name = "avg_service_minutes", nullable = false)
    private int avgServiceMinutes = 5;

    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (queueDate == null) queueDate = LocalDate.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Queue() {}

    public Long getId() { return id; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

    public String getQueueName() { return queueName; }
    public void setQueueName(String queueName) { this.queueName = queueName; }

    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getCurrentToken() { return currentToken; }
    public void setCurrentToken(int currentToken) { this.currentToken = currentToken; }

    public int getLastToken() { return lastToken; }
    public void setLastToken(int lastToken) { this.lastToken = lastToken; }

    public int getAvgServiceMinutes() { return avgServiceMinutes; }
    public void setAvgServiceMinutes(int avgServiceMinutes) { this.avgServiceMinutes = avgServiceMinutes; }

    public LocalDate getQueueDate() { return queueDate; }
    public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public boolean isOpen()   { return "OPEN".equals(status); }
    public boolean isPaused() { return "PAUSED".equals(status); }
    public boolean isClosed() { return "CLOSED".equals(status); }

    // How many people are currently waiting
    public int getWaitingCount() {
        return Math.max(0, lastToken - currentToken);
    }

    // Estimated minutes until a new customer is served
    public int getEstimatedWaitMinutes(int position) {
        return position * avgServiceMinutes;
    }
}
