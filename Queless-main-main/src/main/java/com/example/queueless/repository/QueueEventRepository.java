package com.example.queueless.repository;

import com.example.queueless.entity.Queue;
import com.example.queueless.entity.QueueEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QueueEventRepository extends JpaRepository<QueueEvent, Long> {

    List<QueueEvent> findByQueueOrderByCreatedAtDesc(Queue queue);
}
