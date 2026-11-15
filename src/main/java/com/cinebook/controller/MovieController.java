package com.cinebook.controller;

import com.cinebook.service.MovieService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;

@Controller
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {

        this.movieService = movieService;

    }

    @GetMapping("/movies")
    public String getMovies(Model model) {

        model.addAttribute(
            "movies",
            movieService.getAllMovies()
        );

        return "movies";

    }

    @GetMapping("/movies/{id}")
    public String movieDetails(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
            "movie",
            movieService.getMovieById(id)
        );

        return "movie-details";

    }

}
