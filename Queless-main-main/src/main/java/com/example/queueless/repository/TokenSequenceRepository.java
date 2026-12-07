package com.example.queueless.repository;

import com.example.queueless.entity.Queue;
import com.example.queueless.entity.TokenSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface TokenSequenceRepository extends JpaRepository<TokenSequence, Long> {

    // Pessimistic write lock — only one transaction can increment at a time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TokenSequence t WHERE t.queue = :queue AND t.queueDate = :date")
    Optional<TokenSequence> findByQueueAndDateWithLock(
            @Param("queue") Queue queue,
            @Param("date") LocalDate date);
}
