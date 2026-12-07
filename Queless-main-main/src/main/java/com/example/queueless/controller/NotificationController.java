package com.example.queueless.controller;

import com.example.queueless.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping(produces = "application/json")
    @ResponseBody
    public ResponseEntity<?> getUnread(Principal principal) {
        return ResponseEntity.ok(
            notificationService.getUnreadNotifications(principal.getName()));
    }

    @GetMapping(value = "/count", produces = "application/json")
    @ResponseBody
    public ResponseEntity<?> getCount(Principal principal) {
        long count = notificationService.getUnreadCount(principal.getName());
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping(value = "/mark-read", produces = "application/json")
    @ResponseBody
    public ResponseEntity<?> markAllRead(Principal principal) {
        notificationService.markAllRead(principal.getName());
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @GetMapping(value = "/history", produces = "application/json")
    @ResponseBody
    public ResponseEntity<?> getHistory(Principal principal) {
        return ResponseEntity.ok(
            notificationService.getAllNotifications(principal.getName()));
    }
}
