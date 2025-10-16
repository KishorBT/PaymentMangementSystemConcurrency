package com.fintech.paymentsystem.service;

import com.fintech.paymentsystem.model.User;
import com.fintech.paymentsystem.repository.UserRepository;

import java.util.Optional;

/**
 * Service class for handling user authentication and management.
 */
public class UserService {
    private final UserRepository userRepository = new UserRepository();

    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // In a real application, compare hashed passwords
            if (user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}

