package com.cinebook.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cinebook.entity.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

	//By default JPA repo methods => save(object), findAll(), findById(id), deleteById(id),existsById(id)..
	
	//Custom methods
	List<Movie> findByTitleContainingIgnoreCase(String title);
	List<Movie> findByGenreIgnoreCase(String genre);
	List<Movie> findByLanguageIgnoreCase(String language);
}
