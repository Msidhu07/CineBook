package com.cinebook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class MyBookingsPageController {

    @GetMapping("/my-bookings")
    public String myBookings(HttpSession session, Model model) {

        // Check whether the user is logged in
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        // Pass logged-in user's name to the page
        String userName = (String) session.getAttribute("userName");

        model.addAttribute("userName", userName);

        return "my-bookings";
    }
}