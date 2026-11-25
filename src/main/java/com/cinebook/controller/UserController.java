package com.cinebook.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.cinebook.entity.User;
import com.cinebook.repository.UserRepository;
import com.cinebook.service.AuthService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    private final UserRepository userRepository;
    private final AuthService authService;

    public UserController(
            UserRepository userRepository,
            AuthService authService) {

        this.userRepository = userRepository;
        this.authService = authService;
    }

    // GET ALL USERS
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // LOGIN
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestBody Map<String, String> loginData) {

        String email = loginData.get("email");
        String password = loginData.get("password");

        if (email == null || password == null ||
                email.isBlank() || password.isBlank()) {

            throw new RuntimeException(
                    "Email and password are required");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid email or password");
        }

        // Create session token
        String token = authService.createSession(user.getId());

        return Map.of(
                "message", "Login successful",
                "token", token,
                "userId", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        );
    }

    // LOGOUT
    @PostMapping("/logout")
    public Map<String, String> logout(
            @RequestHeader("Authorization") String token) {

        authService.logout(token);

        return Map.of(
                "message", "Logout successful"
        );
    }

    // CHECK SESSION
    @GetMapping("/session")
    public Map<String, Object> checkSession(
            @RequestHeader("Authorization") String token) {

        Long userId = authService.getUserIdFromSession(token);

        if (userId == null) {
            throw new RuntimeException("Invalid or expired session");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return Map.of(
                "authenticated", true,
                "userId", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        );
    }
}