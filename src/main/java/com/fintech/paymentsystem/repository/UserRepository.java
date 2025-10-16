package com.fintech.paymentsystem.repository;

import com.fintech.paymentsystem.model.User;
import com.fintech.paymentsystem.model.enums.UserRole;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory repository for User entities.
 */
public class UserRepository {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    public UserRepository() {
        // Pre-populate with some users
        users.put("admin", new User(1, "admin", "admin123", UserRole.ADMIN));
        users.put("finance", new User(2, "finance", "finance123", UserRole.FINANCE_MANAGER));
        users.put("viewer", new User(3, "viewer", "viewer123", UserRole.VIEWER));
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }
}

