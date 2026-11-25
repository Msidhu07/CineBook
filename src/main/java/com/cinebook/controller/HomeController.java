package com.cinebook.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.cinebook.entity.Movie;
import com.cinebook.repository.MovieRepository;

@Controller
public class HomeController {

    private final MovieRepository movieRepository;

    public HomeController(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // HOME PAGE
    @GetMapping("/")
    public String home(Model model) {

        List<Movie> movies = movieRepository.findAll();

        model.addAttribute("pageTitle", "CineBook | Home");
        model.addAttribute("trendingMovies", movies);
        model.addAttribute("totalMovies", movies.size());

        return "home";
    }

    // THEATRES PAGE
    @GetMapping("/theatres")
    public String theatres() {
        return "theatres";
    }
}