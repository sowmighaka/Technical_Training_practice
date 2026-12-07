package com.example.queueless.repository;

import com.example.queueless.entity.Queue;
import com.example.queueless.entity.QueueCounter;
import com.example.queueless.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QueueCounterRepository extends JpaRepository<QueueCounter, Long> {

    List<QueueCounter> findByQueue(Queue queue);

    List<QueueCounter> findByQueueAndStatus(Queue queue, String status);

    Optional<QueueCounter> findByStaff(User staff);
}
