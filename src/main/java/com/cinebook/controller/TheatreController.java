package com.cinebook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.cinebook.entity.Theatre;
import com.cinebook.repository.TheatreRepository;

@RestController
@RequestMapping("/api/theatres")
@CrossOrigin
public class TheatreController {

    private final TheatreRepository theatreRepository;

    public TheatreController(TheatreRepository theatreRepository) {
        this.theatreRepository = theatreRepository;
    }

    // Get all theatres
    @GetMapping
    public List<Theatre> getAllTheatres() {
        return theatreRepository.findAll();
    }

    // Get theatre by ID
    @GetMapping("/{id}")
    public Theatre getTheatreById(@PathVariable Long id) {
        return theatreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Theatre not found"));
    }

    // Search theatres by city
    @GetMapping("/city/{city}")
    public List<Theatre> getTheatresByCity(@PathVariable String city) {
        return theatreRepository.findAll()
                .stream()
                .filter(theatre -> theatre.getCity() != null
                        && theatre.getCity().equalsIgnoreCase(city))
                .toList();
    }
}