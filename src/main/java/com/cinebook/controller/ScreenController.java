package com.cinebook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.cinebook.entity.Screen;
import com.cinebook.repository.ScreenRepository;

@RestController
@RequestMapping("/api/screens")
@CrossOrigin
public class ScreenController {

    private final ScreenRepository screenRepository;

    public ScreenController(ScreenRepository screenRepository) {
        this.screenRepository = screenRepository;
    }

    // Get all screens
    @GetMapping
    public List<Screen> getAllScreens() {
        return screenRepository.findAll();
    }

    // Get screen by ID
    @GetMapping("/{id}")
    public Screen getScreenById(@PathVariable Long id) {
        return screenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Screen not found"));
    }

    // Get screens by theatre ID
    @GetMapping("/theatre/{theatreId}")
    public List<Screen> getScreensByTheatre(@PathVariable Long theatreId) {
        return screenRepository.findAll()
                .stream()
                .filter(screen -> screen.getTheatre().getId().equals(theatreId))
                .toList();
    }
}