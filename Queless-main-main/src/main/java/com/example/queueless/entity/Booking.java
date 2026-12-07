package com.example.queueless.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings",
    indexes = {
        @Index(name = "idx_booking_user",   columnList = "user_id"),
        @Index(name = "idx_booking_queue",  columnList = "queue_id"),
        @Index(name = "idx_booking_status", columnList = "status"),
        @Index(name = "idx_booking_date",   columnList = "queue_date")
    },
    uniqueConstraints = @UniqueConstraint(
        name = "uq_booking_token",
        columnNames = {"queue_id", "token_number", "queue_date"}
    )
)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "queue_id", nullable = false)
    private Queue queue;

    @Column(name = "token_number", nullable = false)
    private int tokenNumber;

    // Human-readable token e.g. "A007"
    @Column(name = "token_display", nullable = false, length = 10)
    private String tokenDisplay;

    // WAITING → CALLED → SERVING → COMPLETED
    // Also: CANCELLED, NO_SHOW, SKIPPED, EXPIRED
    @Column(nullable = false, length = 20)
    private String status = "WAITING";

    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @Column(name = "booked_at", nullable = false, updatable = false)
    private LocalDateTime bookedAt;

    @Column(name = "called_at")
    private LocalDateTime calledAt;

    @Column(name = "served_at")
    private LocalDateTime servedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Which counter served this customer (set when CALLED)
    @Column(name = "counter_id")
    private Long counterId;

    @PrePersist
    public void onCreate() {
        bookedAt = LocalDateTime.now();
        if (queueDate == null) queueDate = LocalDate.now();
    }

    public Booking() {}

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Queue getQueue() { return queue; }
    public void setQueue(Queue queue) { this.queue = queue; }

    public int getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(int tokenNumber) { this.tokenNumber = tokenNumber; }

    public String getTokenDisplay() { return tokenDisplay; }
    public void setTokenDisplay(String tokenDisplay) { this.tokenDisplay = tokenDisplay; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getQueueDate() { return queueDate; }
    public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }

    public LocalDateTime getBookedAt() { return bookedAt; }

    public LocalDateTime getCalledAt() { return calledAt; }
    public void setCalledAt(LocalDateTime calledAt) { this.calledAt = calledAt; }

    public LocalDateTime getServedAt() { return servedAt; }
    public void setServedAt(LocalDateTime servedAt) { this.servedAt = servedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public Long getCounterId() { return counterId; }
    public void setCounterId(Long counterId) { this.counterId = counterId; }

    public boolean isWaiting()   { return "WAITING".equals(status); }
    public boolean isCalled()    { return "CALLED".equals(status); }
    public boolean isServing()   { return "SERVING".equals(status); }
    public boolean isCompleted() { return "COMPLETED".equals(status); }
    public boolean isCancelled() { return "CANCELLED".equals(status); }
}
