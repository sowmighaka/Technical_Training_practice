package com.example.queueless.controller;

import com.example.queueless.entity.Booking;
import com.example.queueless.entity.Queue;
import com.example.queueless.repository.BookingRepository;
import com.example.queueless.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;
import java.time.LocalDate;

@Controller
public class TrackingController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public TrackingController(BookingRepository bookingRepository,
                              UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/track/{bookingId}")
    public String trackToken(@PathVariable Long bookingId, Model model, Principal principal) {
        var user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Booking booking = bookingRepository.findByIdAndUser(bookingId, user)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Queue queue = booking.getQueue();

        // People ahead = tokens between currentToken+1 and this token's number, that are still WAITING
        long peopleAhead = bookingRepository.countByQueueAndStatusAndQueueDate(
                queue, "WAITING", LocalDate.now());
        // Subtract 1 if this booking itself is WAITING (it's counted in the above)
        if (booking.isWaiting()) peopleAhead = Math.max(0, peopleAhead - 1);

        int estWait = (int) (peopleAhead * queue.getAvgServiceMinutes());

        model.addAttribute("booking", booking);
        model.addAttribute("queue", queue);
        model.addAttribute("peopleAhead", peopleAhead);
        model.addAttribute("estWait", estWait);

        return "track";
    }
}
