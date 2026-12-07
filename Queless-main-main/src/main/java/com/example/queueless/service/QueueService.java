package com.example.queueless.service;

import com.example.queueless.entity.Booking;
import com.example.queueless.entity.Queue;
import com.example.queueless.event.QueueEventPublisher;
import com.example.queueless.repository.BookingRepository;
import com.example.queueless.repository.QueueRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QueueService {

    private final QueueRepository queueRepository;
    private final BookingRepository bookingRepository;
    private final QueueEventPublisher queueEventPublisher;
    private final NotificationService notificationService;

    public QueueService(QueueRepository queueRepository,
                        BookingRepository bookingRepository,
                        QueueEventPublisher queueEventPublisher,
                        @Lazy NotificationService notificationService) {
        this.queueRepository = queueRepository;
        this.bookingRepository = bookingRepository;
        this.queueEventPublisher = queueEventPublisher;
        this.notificationService = notificationService;
    }

    public List<Queue> getAllOpenQueuesForToday() {
        return queueRepository.findAllOpenQueuesForDate(LocalDate.now());
    }

    public Queue getQueueById(Long id) {
        return queueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Queue not found"));
    }

    @Transactional
    public Queue pauseQueue(Long id) {
        Queue queue = getQueueById(id);
        if (!queue.isOpen()) throw new RuntimeException("Queue is not open");
        queue.setStatus("PAUSED");
        Queue saved = queueRepository.save(queue);

        queueEventPublisher.publishUpdate(saved, "QUEUE_PAUSED", null);

        List<com.example.queueless.entity.User> waitingUsers = getWaitingUsers(saved);
        notificationService.notifyQueuePaused(saved.getId(), saved.getQueueName(), waitingUsers);

        return saved;
    }

    @Transactional
    public Queue resumeQueue(Long id) {
        Queue queue = getQueueById(id);
        if (!queue.isPaused()) throw new RuntimeException("Queue is not paused");
        queue.setStatus("OPEN");
        Queue saved = queueRepository.save(queue);

        queueEventPublisher.publishUpdate(saved, "QUEUE_RESUMED", null);

        List<com.example.queueless.entity.User> waitingUsers = getWaitingUsers(saved);
        notificationService.notifyQueueResumed(saved.getId(), saved.getQueueName(), waitingUsers);

        return saved;
    }

    @Transactional
    public Queue closeQueue(Long id) {
        Queue queue = getQueueById(id);
        queue.setStatus("CLOSED");
        Queue saved = queueRepository.save(queue);

        queueEventPublisher.publishUpdate(saved, "QUEUE_CLOSED", null);

        List<com.example.queueless.entity.User> waitingUsers = getWaitingUsers(saved);
        notificationService.notifyQueueClosed(saved.getId(), saved.getQueueName(), waitingUsers);

        return saved;
    }

    private List<com.example.queueless.entity.User> getWaitingUsers(Queue queue) {
        return bookingRepository
                .findByQueueAndStatusAndQueueDateOrderByTokenNumberAsc(
                        queue, "WAITING", LocalDate.now())
                .stream()
                .map(Booking::getUser)
                .collect(Collectors.toList());
    }
}
