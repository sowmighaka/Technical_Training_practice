package com.example.queueless.controller;

import com.example.queueless.service.BookingService;
import com.example.queueless.service.NotificationService;
import com.example.queueless.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class DashboardController {

    private final BookingService bookingService;
    private final UserService userService;
    private final NotificationService notificationService;

    public DashboardController(BookingService bookingService,
                               UserService userService,
                               NotificationService notificationService) {
        this.bookingService = bookingService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal, Authentication auth) {
        // Redirect non-customers to their correct dashboard
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        boolean isOrgAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ORG_ADMIN"));
        boolean isStaff = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"));

        if (isSuperAdmin) return "redirect:/super-admin/dashboard";
        if (isOrgAdmin)   return "redirect:/org/dashboard";
        if (isStaff)      return "redirect:/staff/counter";

        String username = principal.getName();
        model.addAttribute("user", userService.findByUsername(username));
        model.addAttribute("activeBookings", bookingService.getActiveBookings(username));
        model.addAttribute("bookingHistory", bookingService.getUserBookings(username));
        model.addAttribute("notifications", notificationService.getUnreadNotifications(username));
        model.addAttribute("unreadCount", notificationService.getUnreadCount(username));

        return "dashboard";
    }
}
