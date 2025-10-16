package com.fintech.paymentsystem.service;

import com.fintech.paymentsystem.model.AuditEntry;
import com.fintech.paymentsystem.model.User;
import com.fintech.paymentsystem.repository.AuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for creating audit trail entries.
 */
public class AuditService {
    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);
    private final AuditRepository auditRepository = new AuditRepository();

    public void log(String action, String details, User user) {
        AuditEntry entry = new AuditEntry(0, action, details, user.getId());
        auditRepository.save(entry);
        logger.debug("Audit Entry Created: User ID {}, Action '{}', Details: '{}'", user.getId(), action, details);
    }
}

