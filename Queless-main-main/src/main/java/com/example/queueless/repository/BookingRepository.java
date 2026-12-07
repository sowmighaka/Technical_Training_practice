package com.example.queueless.repository;

import com.example.queueless.entity.Booking;
import com.example.queueless.entity.Queue;
import com.example.queueless.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByUserAndQueueAndStatusAndQueueDate(
            User user, Queue queue, String status, LocalDate queueDate);

    boolean existsByUserAndQueueAndStatusInAndQueueDate(
            User user, Queue queue, List<String> statuses, LocalDate queueDate);

    List<Booking> findByUserOrderByBookedAtDesc(User user);

    List<Booking> findByUserAndStatusIn(User user, List<String> statuses);

    List<Booking> findByQueueAndStatusAndQueueDateOrderByTokenNumberAsc(
            Queue queue, String status, LocalDate queueDate);

    Optional<Booking> findByIdAndUser(Long id, User user);

    long countByQueueAndStatusAndQueueDate(Queue queue, String status, LocalDate queueDate);

    // ── Analytics queries ─────────────────────────────────────────────────────

    // Count bookings by status for an org on a date
    @Query("""
        SELECT b.status, COUNT(b)
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate = :date
        GROUP BY b.status
    """)
    List<Object[]> countByStatusForOrgAndDate(
            @Param("orgId") Long orgId,
            @Param("date") LocalDate date);

    // Count bookings by status for an org over a date range
    @Query("""
        SELECT b.status, COUNT(b)
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate BETWEEN :from AND :to
        GROUP BY b.status
    """)
    List<Object[]> countByStatusForOrgAndRange(
            @Param("orgId") Long orgId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Daily booking counts for last N days (for trend chart)
    @Query("""
        SELECT b.queueDate, COUNT(b)
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate BETWEEN :from AND :to
        GROUP BY b.queueDate
        ORDER BY b.queueDate ASC
    """)
    List<Object[]> dailyCountsForOrg(
            @Param("orgId") Long orgId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Hourly booking distribution for a date (peak hour analysis)
    @Query("""
        SELECT FUNCTION('HOUR', b.bookedAt), COUNT(b)
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate = :date
        GROUP BY FUNCTION('HOUR', b.bookedAt)
        ORDER BY FUNCTION('HOUR', b.bookedAt) ASC
    """)
    List<Object[]> hourlyCountsForOrgAndDate(
            @Param("orgId") Long orgId,
            @Param("date") LocalDate date);

    // Average wait time in minutes (booked_at → called_at) for completed bookings
    @Query("""
        SELECT AVG(CAST(FUNCTION('TIMESTAMPDIFF', MINUTE, b.bookedAt, b.calledAt) AS INTEGER))
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate BETWEEN :from AND :to
          AND b.calledAt IS NOT NULL
    """)
    Double avgWaitMinutesForOrg(
            @Param("orgId") Long orgId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Average service time in minutes (called_at → completed_at)
    @Query("""
        SELECT AVG(CAST(FUNCTION('TIMESTAMPDIFF', MINUTE, b.calledAt, b.completedAt) AS INTEGER))
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate BETWEEN :from AND :to
          AND b.calledAt IS NOT NULL
          AND b.completedAt IS NOT NULL
    """)
    Double avgServiceMinutesForOrg(
            @Param("orgId") Long orgId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Per-queue stats for an org over a date range
    @Query("""
        SELECT q.id, q.queueName, br.name,
               COUNT(b),
               SUM(CASE WHEN b.status = 'COMPLETED' THEN 1 ELSE 0 END),
               SUM(CASE WHEN b.status = 'CANCELLED' THEN 1 ELSE 0 END),
               SUM(CASE WHEN b.status = 'NO_SHOW'   THEN 1 ELSE 0 END)
        FROM Booking b
        JOIN b.queue q
        JOIN q.branch br
        WHERE br.organisation.id = :orgId
          AND b.queueDate BETWEEN :from AND :to
        GROUP BY q.id, q.queueName, br.name
        ORDER BY COUNT(b) DESC
    """)
    List<Object[]> perQueueStatsForOrg(
            @Param("orgId") Long orgId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}
