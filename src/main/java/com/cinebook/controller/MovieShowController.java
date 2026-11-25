package com.cinebook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.cinebook.entity.MovieShow;
import com.cinebook.repository.MovieShowRepository;

@RestController
@RequestMapping("/api/movie-shows")
@CrossOrigin
public class MovieShowController {

    private final MovieShowRepository movieShowRepository;

    public MovieShowController(MovieShowRepository movieShowRepository) {
        this.movieShowRepository = movieShowRepository;
    }

    // GET all movie shows
    @GetMapping
    public List<MovieShow> getAllMovieShows() {
        return movieShowRepository.findAll();
    }

    // GET movie show by ID
    @GetMapping("/{id}")
    public MovieShow getMovieShowById(@PathVariable Long id) {
        return movieShowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie show not found"));
    }

    // GET shows by movie ID
    @GetMapping("/movie/{movieId}")
    public List<MovieShow> getShowsByMovie(@PathVariable Long movieId) {
        return movieShowRepository.findAll()
                .stream()
                .filter(show -> show.getMovie().getId().equals(movieId))
                .toList();
    }

    // GET shows by screen ID
    @GetMapping("/screen/{screenId}")
    public List<MovieShow> getShowsByScreen(@PathVariable Long screenId) {
        return movieShowRepository.findAll()
                .stream()
                .filter(show -> show.getScreen().getId().equals(screenId))
                .toList();
    }

    // POST - Add movie show
    @PostMapping
    public MovieShow addMovieShow(@RequestBody MovieShow movieShow) {
        movieShow.setId(null);
        return movieShowRepository.save(movieShow);
    }

    // PUT - Update movie show
    @PutMapping("/{id}")
    public MovieShow updateMovieShow(
            @PathVariable Long id,
            @RequestBody MovieShow updatedShow) {

        MovieShow existingShow = movieShowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie show not found"));

        existingShow.setMovie(updatedShow.getMovie());
        existingShow.setScreen(updatedShow.getScreen());
        existingShow.setStartTime(updatedShow.getStartTime());
        existingShow.setEndTime(updatedShow.getEndTime());
        existingShow.setTicketPrice(updatedShow.getTicketPrice());

        return movieShowRepository.save(existingShow);
    }

 // DELETE - Delete movie show
    @DeleteMapping("/{id}")
    public String deleteMovieShow(@PathVariable Long id) {

        MovieShow movieShow = movieShowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie show not found"));

        boolean hasBookings = movieShowRepository.existsById(id);

        if (hasBookings) {
            return "Cannot delete this movie show because bookings may be associated with it.";
        }

        movieShowRepository.delete(movieShow);

        return "Movie show deleted successfully";
    }
}