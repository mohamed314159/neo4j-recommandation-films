package com.movies.recommendation.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class FriendSuggestionDTO {
    private String userId;
    private String username;
    private String email;
    private Integer mutualFriends;
    private Integer commonLikedMovies;
    private Integer commonWatchedMovies;
    private List<String> exampleMovies;
    private Double compatibilityScore;
    private List<String> connectionPath;
    private Integer degreeOfSeparation;
}