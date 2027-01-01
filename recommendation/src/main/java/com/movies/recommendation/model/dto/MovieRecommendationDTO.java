package com.movies.recommendation.model.dto;

import com.movies.recommendation.model.Movie;
import lombok.Data;

@Data
public class MovieRecommendationDTO {
    private Movie movie;
    private Double score;
    private Double typeAffinity;
    private Double directorAffinity;
    private Double castAffinity;
    private Double genreAffinity;
    private Double countryAffinity;
    private Double yearAffinity;
    private Double friendsInfluence;
    private Double friendsAvgRating;
    private Integer friendsWatchedCount;
    private Boolean liked;
    private Boolean watched;
    private Double userRating;
}