package com.example.queueless.repository;

import com.example.queueless.entity.Branch;
import com.example.queueless.entity.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface QueueRepository extends JpaRepository<Queue, Long> {

    List<Queue> findByBranch(Branch branch);

    List<Queue> findByBranchAndStatus(Branch branch, String status);

    List<Queue> findByBranchAndQueueDate(Branch branch, LocalDate queueDate);

    // Tenant-safe: only returns queue if it belongs to the given branch
    Optional<Queue> findByIdAndBranch(Long id, Branch branch);

    // All open queues across all branches of an organisation (for customer search)
    @Query("""
        SELECT q FROM Queue q
        JOIN q.branch b
        WHERE b.organisation.id = :orgId
          AND q.status = 'OPEN'
          AND q.queueDate = :date
    """)
    List<Queue> findOpenQueuesByOrganisation(
            @Param("orgId") Long orgId,
            @Param("date") LocalDate date);

    // All open queues across all active organisations (for customer browse)
    @Query("""
        SELECT q FROM Queue q
        JOIN q.branch b
        JOIN b.organisation o
        WHERE q.status = 'OPEN'
          AND q.queueDate = :date
          AND o.status = 'ACTIVE'
          AND b.active = true
    """)
    List<Queue> findAllOpenQueuesForDate(@Param("date") LocalDate date);

    // All queues from previous days (for daily reset scheduler)
    List<Queue> findAllByQueueDateBefore(LocalDate date);

    // All queues for a set of branches on a specific date (owner queue management page)
    List<Queue> findByBranchInAndQueueDate(List<Branch> branches, LocalDate queueDate);
}
