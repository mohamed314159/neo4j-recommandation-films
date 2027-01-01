package com.movies.recommendation.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class InfluencerDTO {
    private String userId;
    private String username;
    private String email;
    private Integer friendsCount;
    private Integer likedMovies;
    private Integer influencedMovies;
    private Double influenceRate;
    private Integer genreDiversity;
    private Double influenceScore;
    private List<String> influencedUsers;
}