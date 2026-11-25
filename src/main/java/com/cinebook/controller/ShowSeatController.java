package com.cinebook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.cinebook.entity.ShowSeat;
import com.cinebook.repository.ShowSeatRepository;

@RestController
@RequestMapping("/api/show-seats")
@CrossOrigin
public class ShowSeatController {

    private final ShowSeatRepository showSeatRepository;

    public ShowSeatController(ShowSeatRepository showSeatRepository) {
        this.showSeatRepository = showSeatRepository;
    }

    // Get all show seats
    @GetMapping
    public List<ShowSeat> getAllShowSeats() {
        return showSeatRepository.findAll();
    }

    // Get seat by ID
    @GetMapping("/{id}")
    public ShowSeat getShowSeatById(@PathVariable Long id) {
        return showSeatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show seat not found"));
    }

    // Get seats for a particular show
    @GetMapping("/show/{showId}")
    public List<ShowSeat> getSeatsByShow(@PathVariable Long showId) {
        return showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getShow().getId().equals(showId))
                .toList();
    }

    // Get available seats for a particular show
    @GetMapping("/show/{showId}/available")
    public List<ShowSeat> getAvailableSeats(@PathVariable Long showId) {
        return showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getShow().getId().equals(showId))
                .filter(seat -> seat.getStatus() == ShowSeat.SeatStatus.AVAILABLE)
                .toList();
    }
}