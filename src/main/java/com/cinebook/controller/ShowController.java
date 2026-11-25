package com.cinebook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import com.cinebook.entity.MovieShow;
import com.cinebook.repository.MovieShowRepository;

@RestController
@RequestMapping("/api/shows")
@CrossOrigin
public class ShowController {

    @Autowired
    private MovieShowRepository movieShowRepository;

    // Get all shows
    @GetMapping
    public List<MovieShow> getAllShows() {
        return movieShowRepository.findAll();
    }

    // Get show by ID
    @GetMapping("/{id}")
    public MovieShow getShowById(@PathVariable Long id) {
        return movieShowRepository.findById(id).orElse(null);
    }
}