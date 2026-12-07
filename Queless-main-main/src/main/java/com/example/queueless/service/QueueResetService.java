package com.example.queueless.service;

import com.example.queueless.entity.Queue;
import com.example.queueless.repository.QueueRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class QueueResetService {

    private final QueueRepository queueRepository;

    public QueueResetService(QueueRepository queueRepository) {
        this.queueRepository = queueRepository;
    }

    /**
     * Every day at midnight: for every queue whose queueDate is before today,
     * create a fresh queue row for today (reset counters, status back to OPEN).
     * This ensures daily token numbering restarts from 1.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void resetQueuesForNewDay() {
        LocalDate today = LocalDate.now();
        List<Queue> staleQueues = queueRepository.findAllByQueueDateBefore(today);

        for (Queue old : staleQueues) {
            // Only reset queues that were OPEN or PAUSED (not permanently CLOSED)
            if ("CLOSED".equals(old.getStatus())) continue;

            Queue fresh = new Queue();
            fresh.setBranch(old.getBranch());
            fresh.setQueueName(old.getQueueName());
            fresh.setPrefix(old.getPrefix());
            fresh.setDescription(old.getDescription());
            fresh.setCapacity(old.getCapacity());
            fresh.setAvgServiceMinutes(old.getAvgServiceMinutes());
            fresh.setStatus("OPEN");
            fresh.setCurrentToken(0);
            fresh.setLastToken(0);
            fresh.setQueueDate(today);
            queueRepository.save(fresh);

            // Close the old queue so it no longer appears in active listings
            old.setStatus("CLOSED");
            queueRepository.save(old);
        }
    }
}
