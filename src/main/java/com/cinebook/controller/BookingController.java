package com.cinebook.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import com.cinebook.entity.Booking;
import com.cinebook.entity.User;
import com.cinebook.repository.UserRepository;
import com.cinebook.service.BookingService;
import com.cinebook.service.AuthService;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin
public class BookingController {

    private final BookingService bookingService;
    private final AuthService authService;
    private final UserRepository userRepository;

    public BookingController(
            BookingService bookingService,
            AuthService authService,
            UserRepository userRepository) {

        this.bookingService = bookingService;
        this.authService = authService;
        this.userRepository = userRepository;
    }

    // CHECK AUTHENTICATION
    private Long getAuthenticatedUser(String token) {

        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required. Please login.");
        }

        Long userId = authService.getUserIdFromSession(token);

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired session. Please login again.");
        }

        return userId;
    }

    // CHECK BOOKING OWNERSHIP
    private void verifyBookingOwner(Booking booking, Long userId) {

        if (booking == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Booking not found.");
        }

        if (!booking.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this booking.");
        }
    }

    // CREATE BOOKING
    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam Long showId,
            @RequestParam List<Long> showSeatIds) {

        Long userId = getAuthenticatedUser(token);

        Booking booking = bookingService.createBooking(
                userId, showId, showSeatIds);

        return ResponseEntity.ok(booking);
    }

    // GET ALL BOOKINGS - ADMIN ONLY
    @GetMapping
    public ResponseEntity<?> getAllBookings(
            @RequestHeader(value = "Authorization", required = false) String token) {

        Long userId = getAuthenticatedUser(token);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found."));

        if (user.getRole() != User.Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admins can access all bookings.");
        }

        return ResponseEntity.ok(
                bookingService.getAllBookings());
    }

    // GET BOOKING BY ID - OWNER ONLY
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id) {

        Long userId = getAuthenticatedUser(token);

        Booking booking = bookingService.getBookingById(id);

        verifyBookingOwner(booking, userId);

        return ResponseEntity.ok(booking);
    }

    // GET BOOKINGS BY USER - OWNER ONLY
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsByUser(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long userId) {

        Long authenticatedUserId = getAuthenticatedUser(token);

        if (!authenticatedUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only access your own bookings.");
        }

        return ResponseEntity.ok(
                bookingService.getBookingsByUser(userId));
    }

    // CANCEL BOOKING - OWNER ONLY
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id) {

        Long userId = getAuthenticatedUser(token);

        Booking booking = bookingService.getBookingById(id);

        verifyBookingOwner(booking, userId);

        return ResponseEntity.ok(
                bookingService.cancelBooking(id));
    }
}