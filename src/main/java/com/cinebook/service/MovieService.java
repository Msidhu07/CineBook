package com.cinebook.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cinebook.entity.Movie;
import com.cinebook.repository.MovieRepository;

@Service
public class MovieService {
	
	private final MovieRepository repository;
	public MovieService(MovieRepository repository) {
		this.repository = repository;
	}
	
//	@Autowired
//	private MovieRepository repository;
	
	// Get All Movies
	public List<Movie> getAllMovies(){
		return repository.findAll();
	}
	// Get Movie based on id
	public Movie getMovieById(Long id) {
		return repository.findById(id).orElseThrow( ()-> new RuntimeException("Movie not found"));
	}
	
	//Save the movie
	public Movie addMovie(Movie movie) {
		movie.setId(null);
		return repository.save(movie);
	}
	//Update
	public Movie updateMovie(Long id,Movie updatedMovie) {
		Movie existingMovie = getMovieById(id);
		existingMovie.setTitle(updatedMovie.getTitle());
		existingMovie.setGenre(updatedMovie.getGenre());
		existingMovie.setLanguage(updatedMovie.getLanguage());
		existingMovie.setDurationMinutes(updatedMovie.getDurationMinutes());
		existingMovie.setDescription(updatedMovie.getDescription());
		existingMovie.setPosterUrl(updatedMovie.getPosterUrl());
		
		return repository.save(existingMovie);
	}
	
	//Delete the Movie by id
	public void deleteMovie(Long id) {
		if(!repository.existsById(id)) { throw new RuntimeException("Movie Not Found");
		}
		repository.deleteById(id);
	}
	
	//Custom Method Find by id title
	public List<Movie> searchMovie(String title){
		return repository.findByTitleContainingIgnoreCase(title);
	}

}
