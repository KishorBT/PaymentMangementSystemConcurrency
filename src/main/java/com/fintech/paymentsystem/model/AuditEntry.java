package com.fintech.paymentsystem.model;

import java.time.LocalDateTime;

/**
 * Represents a single entry in the audit trail log.
 */
public class AuditEntry {
    private final long id;
    private final String action;
    private final String details;
    private final LocalDateTime timestamp;
    private final long userId;

    public AuditEntry(long id, String action, String details, long userId) {
        this.id = id;
        this.action = action;
        this.details = details;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "AuditEntry{" +
                "id=" + id +
                ", action='" + action + '\'' +
                ", details='" + details + '\'' +
                ", timestamp=" + timestamp +
                ", userId=" + userId +
                '}';
    }
}

