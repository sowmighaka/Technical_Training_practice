package com.example.queueless.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
public class AppConfig {
    // Enables @Async on AuditService so audit logging never slows down requests
}
