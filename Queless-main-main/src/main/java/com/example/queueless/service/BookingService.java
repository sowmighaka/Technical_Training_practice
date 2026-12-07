package com.example.queueless.service;

import com.example.queueless.entity.Booking;
import com.example.queueless.entity.Queue;
import com.example.queueless.entity.User;
import com.example.queueless.event.QueueEventPublisher;
import com.example.queueless.repository.BookingRepository;
import com.example.queueless.repository.QueueRepository;
import com.example.queueless.repository.UserRepository;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final QueueRepository queueRepository;
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final QueueEventPublisher queueEventPublisher;
    private final NotificationService notificationService;

    public BookingService(BookingRepository bookingRepository,
                          QueueRepository queueRepository,
                          UserRepository userRepository,
                          TokenService tokenService,
                          QueueEventPublisher queueEventPublisher,
                          @Lazy NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.queueEventPublisher = queueEventPublisher;
        this.notificationService = notificationService;
    }

    @Transactional
    public Booking bookToken(Long queueId, String username) {
        return tokenService.issueToken(queueId, username);
    }

    public List<Booking> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUserOrderByBookedAtDesc(user);
    }

    public List<Booking> getActiveBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUserAndStatusIn(
                user, List.of("WAITING", "CALLED", "SERVING"));
    }

    @Transactional
    public void cancelBooking(Long bookingId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Booking booking = bookingRepository.findByIdAndUser(bookingId, user)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.isWaiting()) {
            throw new RuntimeException("Only WAITING bookings can be cancelled.");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        // Notify customer and push SSE update to queue subscribers
        notificationService.notifyBookingCancelled(booking);
        queueEventPublisher.publishUpdate(booking.getQueue(), "TOKEN_CANCELLED", null);
    }

    public List<Booking> getWaitingBookings(Long queueId) {
        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue not found"));
        return bookingRepository.findByQueueAndStatusAndQueueDateOrderByTokenNumberAsc(
                queue, "WAITING", LocalDate.now());
    }
}
