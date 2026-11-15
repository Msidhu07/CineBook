package com.cinebook.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.cinebook.entity.Movie;
import com.cinebook.service.MovieService;

@Controller
public class HomeController {

    private final MovieService movieService;

    public HomeController(MovieService movieService) {
        this.movieService = movieService;
    }

    // Home Page
    @GetMapping("/")
    public String home(Model model) {

        // Fetch all movies from database
        List<Movie> movies = movieService.getAllMovies();

        // Trending movies (maximum 8)
        List<Movie> trendingMovies = movies.stream()
                .limit(8)
                .toList();

        // Send data to HTML
        model.addAttribute("trendingMovies", trendingMovies);

        model.addAttribute("totalMovies", movies.size());

        model.addAttribute("pageTitle", "Home | CineBook");

        return "home";
    }
}
