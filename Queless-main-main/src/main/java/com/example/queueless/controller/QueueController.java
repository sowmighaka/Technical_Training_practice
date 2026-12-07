package com.example.queueless.controller;

import com.example.queueless.service.BookingService;
import com.example.queueless.service.QueueService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class QueueController {

    private final QueueService queueService;
    private final BookingService bookingService;

    public QueueController(QueueService queueService, BookingService bookingService) {
        this.queueService = queueService;
        this.bookingService = bookingService;
    }

    @GetMapping("/queue")
    public String viewQueues(Model model) {
        model.addAttribute("queues", queueService.getAllOpenQueuesForToday());
        return "queue";
    }

    @PostMapping("/queue/book/{id}")
    public String bookQueue(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            var booking = bookingService.bookToken(id, principal.getName());
            redirectAttributes.addFlashAttribute("success",
                    "Your token is " + booking.getTokenDisplay() +
                    ". You are number " + booking.getTokenNumber() + " in the queue.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/queue";
    }

    @PostMapping("/booking/cancel/{id}")
    public String cancelBooking(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }
}
