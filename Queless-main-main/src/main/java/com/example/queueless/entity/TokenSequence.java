package com.example.queueless.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "token_sequences",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_token_seq",
        columnNames = {"queue_id", "queue_date"}
    )
)
public class TokenSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_id", nullable = false)
    private Queue queue;

    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @Column(name = "last_issued", nullable = false)
    private int lastIssued = 0;

    public TokenSequence() {}

    public Long getId() { return id; }

    public Queue getQueue() { return queue; }
    public void setQueue(Queue queue) { this.queue = queue; }

    public LocalDate getQueueDate() { return queueDate; }
    public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }

    public int getLastIssued() { return lastIssued; }
    public void setLastIssued(int lastIssued) { this.lastIssued = lastIssued; }
}
