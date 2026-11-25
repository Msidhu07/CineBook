package com.cinebook.service;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cinebook.entity.Booking;
import com.cinebook.entity.BookingSeat;
import com.cinebook.entity.MovieShow;
import com.cinebook.entity.ShowSeat;
import com.cinebook.entity.User;
import com.cinebook.repository.BookingRepository;
import com.cinebook.repository.BookingSeatRepository;
import com.cinebook.repository.ShowSeatRepository;
import com.cinebook.repository.MovieShowRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final MovieShowRepository movieShowRepository;

    public BookingService(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            ShowSeatRepository showSeatRepository,
            MovieShowRepository movieShowRepository) {

        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.showSeatRepository = showSeatRepository;
        this.movieShowRepository = movieShowRepository;
    }

    // ================= CREATE BOOKING =================

    @Transactional
    public Booking createBooking(
            User user,
            Long showId,
            List<Long> showSeatIds) {

        // Validate user
        if (user == null) {
            throw new RuntimeException("User must be logged in");
        }

        // Validate show ID
        if (showId == null) {
            throw new RuntimeException("Show ID is required");
        }

        // Validate seat selection
        if (showSeatIds == null || showSeatIds.isEmpty()) {
            throw new RuntimeException("Please select at least one seat");
        }

        // Remove duplicate IDs automatically while preserving order
        Set<Long> uniqueSeatIds = new LinkedHashSet<>(showSeatIds);
        showSeatIds = List.copyOf(uniqueSeatIds);

        // Find movie show
        MovieShow show = movieShowRepository.findById(showId)
                .orElseThrow(() ->
                        new RuntimeException("Movie show not found: " + showId));

        // Validate ticket price
        BigDecimal ticketPrice = show.getTicketPrice();

        if (ticketPrice == null || ticketPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid ticket price");
        }

        // ================= VALIDATE ALL SEATS =================

        for (Long showSeatId : showSeatIds) {

            ShowSeat showSeat = showSeatRepository.findById(showSeatId)
                    .orElseThrow(() ->
                            new RuntimeException("Show seat not found: " + showSeatId));

            // Check seat belongs to selected show
            if (showSeat.getShow() == null ||
                    !showSeat.getShow().getId().equals(showId)) {

                throw new RuntimeException(
                        "Seat " + showSeatId + " does not belong to the selected show");
            }

            // Check seat availability
            if (showSeat.getStatus() != ShowSeat.SeatStatus.AVAILABLE) {
                throw new RuntimeException(
                        "Seat is not available: " + showSeatId);
            }
        }

        // ================= CREATE BOOKING =================

        Booking booking = new Booking();

        booking.setUser(user);
        booking.setShow(show);

        booking.setBookingReference(
                "CB-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());

        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setTotalAmount(BigDecimal.ZERO);

        booking = bookingRepository.save(booking);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // ================= PROCESS SEATS =================

        for (Long showSeatId : showSeatIds) {

            ShowSeat showSeat = showSeatRepository.findById(showSeatId)
                    .orElseThrow(() ->
                            new RuntimeException("Show seat not found: " + showSeatId));

            // Create booking-seat relationship
            BookingSeat bookingSeat = new BookingSeat();

            bookingSeat.setBooking(booking);
            bookingSeat.setShowSeat(showSeat);

            bookingSeatRepository.save(bookingSeat);

            // Mark seat as booked
            showSeat.setStatus(ShowSeat.SeatStatus.BOOKED);
            showSeat.setLockedUntil(null);

            showSeatRepository.save(showSeat);

            // Calculate total price
            totalAmount = totalAmount.add(ticketPrice);
        }

        // Update booking total
        booking.setTotalAmount(totalAmount);

        return bookingRepository.save(booking);
    }

    // ================= GET ALL BOOKINGS =================

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // ================= GET BOOKING BY ID =================

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found: " + id));
    }

    // ================= GET BOOKINGS BY USER =================

    public List<Booking> getBookingsByUser(Long userId) {

        if (userId == null) {
            throw new RuntimeException("User ID is required");
        }

        return bookingRepository.findByUserId(userId);
    }

    // ================= CANCEL BOOKING =================

    @Transactional
    public Booking cancelBooking(Long id) {

        Booking booking = getBookingById(id);

        // Check if already cancelled
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }

        // Get booking seats
        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBookingId(id);

        // Release seats
        for (BookingSeat bookingSeat : bookingSeats) {

            ShowSeat showSeat = bookingSeat.getShowSeat();

            showSeat.setStatus(ShowSeat.SeatStatus.AVAILABLE);
            showSeat.setLockedUntil(null);

            showSeatRepository.save(showSeat);
        }

        // Update booking status
        booking.setStatus(Booking.BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }
}