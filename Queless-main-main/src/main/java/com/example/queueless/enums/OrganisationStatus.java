package com.example.queueless.enums;

public enum OrganisationStatus {

    PENDING,    // Registered but not yet approved by super admin
    ACTIVE,     // Approved and operational
    SUSPENDED,  // Temporarily disabled by super admin
    REJECTED,   // Rejected by super admin
    CLOSED      // Permanently closed
}
