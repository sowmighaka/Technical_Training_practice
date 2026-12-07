package com.example.queueless.enums;

public enum UserRole {

    CUSTOMER,       // Regular user who books queue tokens
    ORG_ADMIN,      // Organisation administrator who manages branches and queues
    STAFF,          // Counter operator who calls and serves tokens
    SUPER_ADMIN     // Platform-level administrator
}
