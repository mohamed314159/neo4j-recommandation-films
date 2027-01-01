package com.movies.recommendation.controller;

import com.movies.recommendation.model.Movie;
import com.movies.recommendation.model.dto.FriendSuggestionDTO;
import com.movies.recommendation.model.dto.InfluencerDTO;
import com.movies.recommendation.model.dto.MovieRecommendationDTO;
import com.movies.recommendation.service.MovieService;
import com.movies.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class MovieController {
    
    private final MovieService movieService;
    private final RecommendationService recommendationService;
    
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }
    
    @GetMapping("/{movieId}")
    public ResponseEntity<Movie> getMovie(@PathVariable String movieId) {
        return movieService.getMovieById(movieId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Movie>> searchMovies(@RequestParam String q) {
        return ResponseEntity.ok(movieService.searchMovies(q));
    }
    
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> getByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(movieService.searchByGenre(genre));
    }
    
    @GetMapping("/actor/{actor}")
    public ResponseEntity<List<Movie>> getByActor(@PathVariable String actor) {
        return ResponseEntity.ok(movieService.searchByActor(actor));
    }
    
    @GetMapping("/director/{director}")
    public ResponseEntity<List<Movie>> getByDirector(@PathVariable String director) {
        return ResponseEntity.ok(movieService.searchByDirector(director));
    }
    
    @GetMapping("/user/{userId}/watched")
    public ResponseEntity<List<Movie>> getWatchedMovies(@PathVariable String userId) {
        return ResponseEntity.ok(movieService.getWatchedMovies(userId));
    }
    
    @GetMapping("/user/{userId}/recommendations")
    public ResponseEntity<List<MovieRecommendationDTO>> getRecommendations(
            @PathVariable String userId,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(
            recommendationService.getRecommendationsForUser(userId, limit)
        );
    }
    
    @GetMapping("/popular")
    public ResponseEntity<List<Movie>> getPopularMovies(
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(recommendationService.getPopularMovies(limit));
    }
    
    @GetMapping("/user/{userId}/friends-liked")
    public ResponseEntity<List<Movie>> getFriendsLikedMovies(
            @PathVariable String userId,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(
            recommendationService.getFriendsLikedMovies(userId, limit)
        );
    }
    
    @PostMapping("/{movieId}/watch")
    public ResponseEntity<Map<String, String>> markAsWatched(
            @PathVariable String movieId,
            @RequestParam String userId,
            @RequestParam Double rating) {
        try {
            movieService.markAsWatched(userId, movieId, rating);
            return ResponseEntity.ok(Map.of("message", "Film marqué comme vu"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{movieId}/like")
    public ResponseEntity<Map<String, String>> likeMovie(
            @PathVariable String movieId,
            @RequestParam String userId) {
        try {
            movieService.likeMovie(userId, movieId);
            return ResponseEntity.ok(Map.of("message", "Film liké"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{movieId}/like")
    public ResponseEntity<Map<String, String>> unlikeMovie(
            @PathVariable String movieId,
            @RequestParam String userId) {
        try {
            movieService.unlikeMovie(userId, movieId);
            return ResponseEntity.ok(Map.of("message", "Like retiré"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{movieId}/dislike")
    public ResponseEntity<Map<String, String>> dislikeMovie(
            @PathVariable String movieId,
            @RequestParam String userId) {
        try {
            movieService.dislikeMovie(userId, movieId);
            return ResponseEntity.ok(Map.of("message", "Film disliké"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{movieId}/dislike")
    public ResponseEntity<Map<String, String>> removeDislike(
            @PathVariable String movieId,
            @RequestParam String userId) {
        try {
            movieService.removeDislike(userId, movieId);
            return ResponseEntity.ok(Map.of("message", "Dislike retiré"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{movieId}/status")
    public ResponseEntity<Map<String, Object>> getMovieStatus(
            @PathVariable String movieId,
            @RequestParam String userId) {
        Boolean watched = movieService.isWatched(userId, movieId);
        Boolean liked = movieService.isLiked(userId, movieId);
        Double rating = movieService.getUserRating(userId, movieId);
        
        return ResponseEntity.ok(Map.of(
            "watched", watched,
            "liked", liked,
            "rating", rating
        ));
    }
    // ==========================================
// ENDPOINTS D'AGRÉGATION
// ==========================================

    @GetMapping("/influencers")
    public ResponseEntity<List<InfluencerDTO>> getInfluencers(
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(recommendationService.getTopInfluencers(limit));
    }

    @GetMapping("/stats/global")
    public ResponseEntity<Map<String, Object>> getGlobalStats() {
        return ResponseEntity.ok(recommendationService.getGlobalStats());
    }

    // ==========================================
    // ENDPOINTS DE CHEMIN
    // ==========================================

    @GetMapping("/user/{userId}/friend-suggestions")
    public ResponseEntity<List<FriendSuggestionDTO>> getFriendSuggestions(
            @PathVariable String userId,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(
            recommendationService.getFriendSuggestions(userId, limit)
        );
    }
}
