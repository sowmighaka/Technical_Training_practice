package com.example.queueless.controller;

import com.example.queueless.repository.BookingRepository;
import com.example.queueless.service.CounterService;
import com.example.queueless.service.QueueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final CounterService counterService;
    private final QueueService queueService;
    private final BookingRepository bookingRepository;

    public StaffController(CounterService counterService,
                           QueueService queueService,
                           BookingRepository bookingRepository) {
        this.counterService = counterService;
        this.queueService = queueService;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/counter")
    public String counterDashboard(Model model,
                                   @RequestParam(required = false) Long queueId) {
        model.addAttribute("queues", queueService.getAllOpenQueuesForToday());
        if (queueId != null) {
            var selectedQueue = queueService.getQueueById(queueId);
            long servedToday = bookingRepository.countByQueueAndStatusAndQueueDate(
                    selectedQueue, "COMPLETED", LocalDate.now());
            model.addAttribute("waitingList", counterService.getWaitingList(queueId));
            model.addAttribute("selectedQueue", selectedQueue);
            model.addAttribute("servedToday", servedToday);
        }
        return "staff/counter";
    }

    @PostMapping("/call-next")
    public String callNext(@RequestParam Long queueId,
                           @RequestParam Long counterId,
                           Principal principal,
                           RedirectAttributes ra) {
        try {
            var booking = counterService.callNext(queueId, counterId, principal.getName());
            ra.addFlashAttribute("success", "Called token " + booking.getTokenDisplay());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + queueId;
    }

    @PostMapping("/serving/{bookingId}")
    public String markServing(@PathVariable Long bookingId,
                              @RequestParam Long queueId,
                              Principal principal,
                              RedirectAttributes ra) {
        try {
            counterService.markServing(bookingId, principal.getName());
            ra.addFlashAttribute("success", "Token marked as serving.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + queueId;
    }

    @PostMapping("/complete/{bookingId}")
    public String complete(@PathVariable Long bookingId,
                           @RequestParam Long queueId,
                           Principal principal, RedirectAttributes ra) {
        try {
            counterService.markCompleted(bookingId, principal.getName());
            ra.addFlashAttribute("success", "Token marked as completed.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + queueId;
    }

    @PostMapping("/no-show/{bookingId}")
    public String noShow(@PathVariable Long bookingId,
                         @RequestParam Long queueId,
                         Principal principal, RedirectAttributes ra) {
        try {
            counterService.markNoShow(bookingId, principal.getName());
            ra.addFlashAttribute("success", "Token marked as no-show.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + queueId;
    }

    @PostMapping("/recall/{bookingId}")
    public String recall(@PathVariable Long bookingId,
                         @RequestParam Long queueId,
                         Principal principal, RedirectAttributes ra) {
        try {
            counterService.recallToken(bookingId, principal.getName());
            ra.addFlashAttribute("success", "Token recalled.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + queueId;
    }

    @PostMapping("/queue/pause/{id}")
    public String pauseQueue(@PathVariable Long id, RedirectAttributes ra) {
        try {
            queueService.pauseQueue(id);
            ra.addFlashAttribute("success", "Queue paused.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + id;
    }

    @PostMapping("/queue/resume/{id}")
    public String resumeQueue(@PathVariable Long id, RedirectAttributes ra) {
        try {
            queueService.resumeQueue(id);
            ra.addFlashAttribute("success", "Queue resumed.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter?queueId=" + id;
    }

    @PostMapping("/queue/close/{id}")
    public String closeQueue(@PathVariable Long id, RedirectAttributes ra) {
        try {
            queueService.closeQueue(id);
            ra.addFlashAttribute("success", "Queue closed.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/counter";
    }
}
