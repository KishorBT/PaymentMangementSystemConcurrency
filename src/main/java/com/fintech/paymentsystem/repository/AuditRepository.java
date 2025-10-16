package com.fintech.paymentsystem.repository;

import com.fintech.paymentsystem.model.AuditEntry;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for AuditEntry entities.
 * Uses CopyOnWriteArrayList for thread-safe read-heavy operations.
 */
public class AuditRepository {
    private final List<AuditEntry> auditLog = new CopyOnWriteArrayList<>();
    private final AtomicLong idCounter = new AtomicLong();

    public void save(AuditEntry entry) {
        long newId = idCounter.incrementAndGet();
        AuditEntry newEntry = new AuditEntry(newId, entry.toString(), entry.toString(), 0L); // Simplified
        auditLog.add(newEntry);
    }
}

