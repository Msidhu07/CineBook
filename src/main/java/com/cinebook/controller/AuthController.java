
package com.cinebook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cinebook.entity.User;
import com.cinebook.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ================= DISPLAY LOGIN PAGE =================
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ================= DISPLAY REGISTER PAGE =================
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    // ================= REGISTER USER =================
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        // Check password confirmation
        if (!password.equals(confirmPassword)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Passwords do not match!");

            return "redirect:/register";
        }

        // Create User object
        User user = new User();

        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(password);

        // Register user
        String result = userService.registerUser(user);

        if ("Registration successful".equals(result)) {

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful! Please login.");

            return "redirect:/login";
        }

        // Registration failed
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                result);

        return "redirect:/register";
    }

    // ================= LOGIN USER =================
    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // Validate credentials
        String result = userService.loginUser(email, password);

        if ("Login successful".equals(result)) {

            // Fetch user from database
            User user = userService.getUserByEmail(email);

            if (user != null) {

                // Store logged-in user details in session
                session.setAttribute("userId", user.getId());
                session.setAttribute("userName", user.getFullName());
                session.setAttribute("userEmail", user.getEmail());

                // Login success popup message
                redirectAttributes.addFlashAttribute(
                        "loginSuccessMessage",
                        "Login successful! Welcome to CineBook.");

                // Redirect to homepage
                return "redirect:/";
            }
        }

        // Login failed
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Invalid email or password");

        return "redirect:/login";
    }

    // ================= LOGOUT USER =================
    @GetMapping("/logout")
    public String logoutUser(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // Clear session
        session.invalidate();

        // Logout success popup message
        redirectAttributes.addFlashAttribute(
                "logoutSuccessMessage",
                "You have logged out successfully.");

        // Redirect to homepage
        return "redirect:/";
    }
}
