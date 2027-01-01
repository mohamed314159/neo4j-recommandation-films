package com.movies.recommendation.model.dto;

import com.movies.recommendation.model.Movie;
import lombok.Data;

@Data
public class WatchedMovieDTO {
    private Movie movie;
    private Double userRating;
}