package com.fintech.paymentsystem.model;

import com.fintech.paymentsystem.model.enums.UserRole;

/**
 * Represents a user of the system.
 */
public class User {
    private final long id;
    private final String username;
    private final String password; // In a real app, this should be a hash
    private final UserRole role;

    public User(long id, String username, String password, UserRole role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters
    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }
}

