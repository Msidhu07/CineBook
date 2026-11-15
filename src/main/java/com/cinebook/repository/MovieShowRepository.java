package com.cinebook.repository;

import com.cinebook.entity.MovieShow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MovieShowRepository extends JpaRepository<MovieShow, Long> {

    List<MovieShow> findByMovieId(Long movieId);

    List<MovieShow> findByScreenId(Long screenId);

    List<MovieShow> findByStartTimeBetween(
            LocalDateTime start,
            LocalDateTime end
    );
}