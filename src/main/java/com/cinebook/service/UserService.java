package com.cinebook.service;

import org.springframework.stereotype.Service;

import com.cinebook.entity.User;
import com.cinebook.entity.Role;
import com.cinebook.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // REGISTER USER
    public String registerUser(User user) {

        if (user == null) {
            return "User information is required";
        }

        // Validate full name
        if (user.getFullName() == null
                || user.getFullName().isBlank()) {

            return "Full name is required";
        }

        // Validate email
        if (user.getEmail() == null
                || user.getEmail().isBlank()) {

            return "Email is required";
        }

        // Validate password
        if (user.getPassword() == null
                || user.getPassword().isBlank()) {

            return "Password is required";
        }

        // Normalize email
        String email = user.getEmail()
                .trim()
                .toLowerCase();

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            return "Email already registered";
        }

        // Set normalized email
        user.setEmail(email);

        // Set default role
        user.setRole(Role.CUSTOMER);

        // Save user
        userRepository.save(user);

        return "Registration successful";
    }

    // LOGIN USER
    public String loginUser(String email, String password) {

        // Validate input
        if (email == null || password == null
                || email.isBlank() || password.isBlank()) {

            return "Email and password are required";
        }

        // Normalize email
        email = email.trim().toLowerCase();

        // Find user
        User user = userRepository.findByEmail(email);

        // Check whether user exists
        if (user == null) {
            return "Invalid email or password";
        }

        // Validate password
        if (user.getPassword() != null
                && user.getPassword().equals(password)) {

            return "Login successful";
        }

        return "Invalid email or password";
    }

    // GET USER BY EMAIL
    public User getUserByEmail(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        email = email.trim().toLowerCase();

        return userRepository.findByEmail(email);
    }

    // GET USER BY ID
    public User getUserById(Long id) {

        if (id == null) {
            return null;
        }

        return userRepository.findById(id).orElse(null);
    }
}