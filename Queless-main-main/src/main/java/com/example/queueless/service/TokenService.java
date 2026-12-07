package com.example.queueless.service;

import com.example.queueless.entity.*;
import com.example.queueless.event.QueueEventPublisher;
import com.example.queueless.repository.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TokenService {

    private final TokenSequenceRepository tokenSequenceRepository;
    private final BookingRepository bookingRepository;
    private final QueueRepository queueRepository;
    private final UserRepository userRepository;
    private final QueueEventRepository queueEventRepository;
    private final QueueEventPublisher queueEventPublisher;
    private final NotificationService notificationService;

    public TokenService(TokenSequenceRepository tokenSequenceRepository,
                        BookingRepository bookingRepository,
                        QueueRepository queueRepository,
                        UserRepository userRepository,
                        QueueEventRepository queueEventRepository,
                        QueueEventPublisher queueEventPublisher,
                        @Lazy NotificationService notificationService) {
        this.tokenSequenceRepository = tokenSequenceRepository;
        this.bookingRepository = bookingRepository;
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
        this.queueEventRepository = queueEventRepository;
        this.queueEventPublisher = queueEventPublisher;
        this.notificationService = notificationService;
    }

    @Transactional
    public Booking issueToken(Long queueId, String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue not found"));

        LocalDate today = LocalDate.now();

        if (!queue.isOpen()) {
            throw new RuntimeException("This queue is not accepting bookings right now.");
        }

        if (queue.getLastToken() >= queue.getCapacity()) {
            throw new RuntimeException("Queue is full for today. No more tokens available.");
        }

        // Block if customer already has WAITING, CALLED, or SERVING booking in this queue today
        if (bookingRepository.existsByUserAndQueueAndStatusInAndQueueDate(
                user, queue, List.of("WAITING", "CALLED", "SERVING"), today)) {
            throw new RuntimeException("You already have an active token in this queue.");
        }

        // Pessimistic lock prevents duplicate token numbers under concurrent requests
        TokenSequence seq = tokenSequenceRepository
                .findByQueueAndDateWithLock(queue, today)
                .orElseGet(() -> {
                    TokenSequence newSeq = new TokenSequence();
                    newSeq.setQueue(queue);
                    newSeq.setQueueDate(today);
                    newSeq.setLastIssued(0);
                    return tokenSequenceRepository.save(newSeq);
                });

        int tokenNumber = seq.getLastIssued() + 1;
        seq.setLastIssued(tokenNumber);
        tokenSequenceRepository.save(seq);

        queue.setLastToken(tokenNumber);
        queueRepository.save(queue);

        String tokenDisplay = queue.getPrefix() + String.format("%03d", tokenNumber);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setQueue(queue);
        booking.setTokenNumber(tokenNumber);
        booking.setTokenDisplay(tokenDisplay);
        booking.setStatus("WAITING");
        booking.setQueueDate(today);
        Booking saved = bookingRepository.save(booking);

        QueueEvent event = new QueueEvent();
        event.setQueue(queue);
        event.setBooking(saved);
        event.setEventType("BOOKED");
        event.setActor(user);
        queueEventRepository.save(event);

        queueEventPublisher.publishUpdate(queue, "TOKEN_BOOKED", tokenDisplay);
        notificationService.notifyTokenIssued(saved);

        return saved;
    }
}
