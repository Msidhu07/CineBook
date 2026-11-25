package com.cinebook.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.cinebook.entity.Movie;
import com.cinebook.repository.MovieRepository;

@Controller
public class MovieController {

    private final MovieRepository movieRepository;

    public MovieController(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // DISPLAY ALL MOVIES
    @GetMapping("/movies")
    public String getAllMovies(Model model) {

        List<Movie> movies = movieRepository.findAll();

        model.addAttribute("movies", movies);
        model.addAttribute("pageTitle", "CineBook | Movies");

        return "movies";
    }

    // DISPLAY MOVIE DETAILS
    @GetMapping("/movies/{id}")
    public String getMovieDetails(
            @PathVariable Long id,
            Model model) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        model.addAttribute("movie", movie);
        model.addAttribute("pageTitle", "CineBook | " + movie.getTitle());

        return "movie-details";
    }
}