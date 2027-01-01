package com.movies.recommendation.model.dto;

import com.movies.recommendation.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String message;
    private User user;
}