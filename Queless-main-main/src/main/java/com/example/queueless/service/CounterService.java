package com.example.queueless.service;

import com.example.queueless.entity.*;
import com.example.queueless.event.QueueEventPublisher;
import com.example.queueless.repository.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CounterService {

    private final BookingRepository bookingRepository;
    private final QueueRepository queueRepository;
    private final QueueCounterRepository counterRepository;
    private final QueueEventRepository queueEventRepository;
    private final UserRepository userRepository;
    private final QueueEventPublisher queueEventPublisher;
    private final NotificationService notificationService;

    public CounterService(BookingRepository bookingRepository,
                          QueueRepository queueRepository,
                          QueueCounterRepository counterRepository,
                          QueueEventRepository queueEventRepository,
                          UserRepository userRepository,
                          QueueEventPublisher queueEventPublisher,
                          @Lazy NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.queueRepository = queueRepository;
        this.counterRepository = counterRepository;
        this.queueEventRepository = queueEventRepository;
        this.userRepository = userRepository;
        this.queueEventPublisher = queueEventPublisher;
        this.notificationService = notificationService;
    }

    // Call the next WAITING token in the queue
    @Transactional
    public Booking callNext(Long queueId, Long counterId, String staffUsername) {

        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue not found"));

        User staff = userRepository.findByUsername(staffUsername)
                .orElseThrow(() -> new RuntimeException("Staff not found"));

        List<Booking> waiting = bookingRepository
                .findByQueueAndStatusAndQueueDateOrderByTokenNumberAsc(
                        queue, "WAITING", LocalDate.now());

        if (waiting.isEmpty()) {
            throw new RuntimeException("No customers waiting in this queue.");
        }

        Booking next = waiting.get(0);
        next.setStatus("CALLED");
        next.setCalledAt(LocalDateTime.now());
        next.setCounterId(counterId);
        bookingRepository.save(next);

        queue.setCurrentToken(next.getTokenNumber());
        queueRepository.save(queue);

        logEvent(queue, next, "CALLED", staff, "Counter " + counterId);

        // Fire SSE — all subscribers see the new serving token instantly
        queueEventPublisher.publishUpdate(queue, "TOKEN_CALLED", next.getTokenDisplay());

        // Notify the customer whose token was called
        notificationService.notifyTokenCalled(next);

        return next;
    }

    // Mark currently called token as SERVING
    @Transactional
    public Booking markServing(Long bookingId, String staffUsername) {
        Booking booking = getBooking(bookingId);
        if (!booking.isCalled()) throw new RuntimeException("Token must be in CALLED state.");
        booking.setStatus("SERVING");
        booking.setServedAt(LocalDateTime.now());
        bookingRepository.save(booking);
        logEvent(booking.getQueue(), booking, "SERVING",
                userRepository.findByUsername(staffUsername).orElse(null), null);
        return booking;
    }

    // Mark as COMPLETED
    @Transactional
    public Booking markCompleted(Long bookingId, String staffUsername) {
        Booking booking = getBooking(bookingId);
        if (!booking.isServing() && !booking.isCalled())
            throw new RuntimeException("Token must be CALLED or SERVING.");
        booking.setStatus("COMPLETED");
        booking.setCompletedAt(LocalDateTime.now());
        bookingRepository.save(booking);
        logEvent(booking.getQueue(), booking, "COMPLETED",
                userRepository.findByUsername(staffUsername).orElse(null), null);
        return booking;
    }

    // Mark as NO_SHOW
    @Transactional
    public Booking markNoShow(Long bookingId, String staffUsername) {
        Booking booking = getBooking(bookingId);
        if (!booking.isCalled()) throw new RuntimeException("Token must be in CALLED state.");
        booking.setStatus("NO_SHOW");
        bookingRepository.save(booking);
        logEvent(booking.getQueue(), booking, "NO_SHOW",
                userRepository.findByUsername(staffUsername).orElse(null), null);
        return booking;
    }

    // Skip a token with a reason
    @Transactional
    public Booking skipToken(Long bookingId, String reason, String staffUsername) {
        Booking booking = getBooking(bookingId);
        booking.setStatus("SKIPPED");
        bookingRepository.save(booking);
        logEvent(booking.getQueue(), booking, "SKIPPED",
                userRepository.findByUsername(staffUsername).orElse(null), reason);
        return booking;
    }

    // Recall — re-call a NO_SHOW token back to CALLED
    @Transactional
    public Booking recallToken(Long bookingId, String staffUsername) {
        Booking booking = getBooking(bookingId);
        if (!"NO_SHOW".equals(booking.getStatus()) && !"SKIPPED".equals(booking.getStatus()))
            throw new RuntimeException("Only NO_SHOW or SKIPPED tokens can be recalled.");
        booking.setStatus("CALLED");
        booking.setCalledAt(LocalDateTime.now());
        bookingRepository.save(booking);
        logEvent(booking.getQueue(), booking, "CALLED",
                userRepository.findByUsername(staffUsername).orElse(null), "Recalled");
        return booking;
    }

    public List<Booking> getWaitingList(Long queueId) {
        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue not found"));
        return bookingRepository.findByQueueAndStatusAndQueueDateOrderByTokenNumberAsc(
                queue, "WAITING", LocalDate.now());
    }

    private Booking getBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    private void logEvent(Queue queue, Booking booking, String type, User actor, String notes) {
        QueueEvent event = new QueueEvent();
        event.setQueue(queue);
        event.setBooking(booking);
        event.setEventType(type);
        event.setActor(actor);
        event.setNotes(notes);
        queueEventRepository.save(event);
    }
}
