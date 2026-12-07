package com.example.queueless.service;

import com.example.queueless.entity.Booking;
import com.example.queueless.entity.Notification;
import com.example.queueless.entity.User;
import com.example.queueless.repository.NotificationRepository;
import com.example.queueless.repository.UserRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository,
                                UserRepository userRepository,
                                EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Async
    @Transactional
    public void notifyTokenIssued(Booking booking) {
        String msg = "Your token " + booking.getTokenDisplay() +
                     " has been issued for " + booking.getQueue().getQueueName() +
                     ". You are number " + booking.getTokenNumber() + " in the queue.";
        save(booking.getUser(), booking, "TOKEN_ISSUED", msg);
        emailService.send(booking.getUser().getEmail(),
                "Your QueueLess Token: " + booking.getTokenDisplay(), msg);
    }

    @Async
    @Transactional
    public void notifyTokenCalled(Booking booking) {
        String msg = "Token " + booking.getTokenDisplay() + " — it's your turn! " +
                     "Please proceed to the counter now.";
        save(booking.getUser(), booking, "TOKEN_CALLED", msg);
        emailService.send(booking.getUser().getEmail(),
                "Your Turn! Token " + booking.getTokenDisplay(), msg);
    }

    @Async
    @Transactional
    public void notifyQueuePaused(Long queueId, String queueName, List<User> waitingUsers) {
        String msg = "The queue \"" + queueName + "\" has been temporarily paused. " +
                     "Please wait for it to resume.";
        for (User user : waitingUsers) {
            save(user, null, "QUEUE_PAUSED", msg);
        }
    }

    @Async
    @Transactional
    public void notifyQueueResumed(Long queueId, String queueName, List<User> waitingUsers) {
        String msg = "Good news! The queue \"" + queueName + "\" has resumed. " +
                     "Your position is still held.";
        for (User user : waitingUsers) {
            save(user, null, "QUEUE_RESUMED", msg);
        }
    }

    @Async
    @Transactional
    public void notifyQueueClosed(Long queueId, String queueName, List<User> waitingUsers) {
        String msg = "The queue \"" + queueName + "\" has been closed for today.";
        for (User user : waitingUsers) {
            save(user, null, "QUEUE_CLOSED", msg);
            emailService.send(user.getEmail(), "Queue Closed: " + queueName, msg);
        }
    }

    @Async
    @Transactional
    public void notifyBookingCancelled(Booking booking) {
        String msg = "Your booking (token " + booking.getTokenDisplay() +
                     ") for " + booking.getQueue().getQueueName() + " has been cancelled.";
        save(booking.getUser(), booking, "BOOKING_CANCELLED", msg);
    }

    public List<Notification> getUnreadNotifications(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
    }

    public List<Notification> getAllNotifications(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public long getUnreadCount(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.countByUserAndReadFalse(user);
    }

    @Transactional
    public void markAllRead(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        notificationRepository.markAllReadForUser(user);
    }

    private void save(User user, Booking booking, String type, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setBooking(booking);
        n.setType(type);
        n.setChannel("IN_APP");
        n.setMessage(message);
        notificationRepository.save(n);
    }
}
