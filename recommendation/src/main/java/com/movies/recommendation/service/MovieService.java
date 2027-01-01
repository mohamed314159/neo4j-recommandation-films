package com.movies.recommendation.service;

import com.movies.recommendation.model.Movie;
import com.movies.recommendation.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {
    
    private final MovieRepository movieRepository;
    private final Neo4jClient neo4jClient;
    private final RecommendationCalculationService recommendationService;
    
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
    
    public Optional<Movie> getMovieById(String movieId) {
        return movieRepository.findByMovieId(movieId);
    }
    
    public List<Movie> searchMovies(String searchTerm) {
        return movieRepository.searchByTitle(searchTerm);
    }
    
    public List<Movie> searchByGenre(String genre) {
        return movieRepository.findByGenre(genre);
    }
    
    public List<Movie> searchByActor(String actor) {
        return movieRepository.findByActor(actor);
    }
    
    public List<Movie> searchByDirector(String director) {
        return movieRepository.findByDirector(director);
    }
    
    public List<Movie> getWatchedMovies(String userId) {
    String query = """
        MATCH (u:User {user_id: $userId})-[w:WATCHED]->(m:Movie)
        RETURN m.movie_id AS movieId,
               m.show_id AS showId,
               m.title AS title,
               m.type AS type,
               m.director AS director,
               m.cast AS cast,
               m.country AS country,
               m.date_added AS dateAdded,
               m.release_year AS releaseYear,
               m.rating AS rating,
               m.duration AS duration,
               m.listed_in AS listedIn,
               m.description AS description,
               m.duration_minutes AS durationMinutes
        ORDER BY m.title ASC
        """;
    
    return neo4jClient.query(query)
        .bind(userId).to("userId")
        .fetchAs(Movie.class)
        .mappedBy((typeSystem, record) -> {
            Movie movie = new Movie();
            movie.setMovieId(record.get("movieId").asString());
            movie.setShowId(record.get("showId").asString(null));
            movie.setTitle(record.get("title").asString());
            movie.setType(record.get("type").asString(null));
            movie.setDirector(record.get("director").asString(null));
            movie.setCast(record.get("cast").asString(null));
            movie.setCountry(record.get("country").asString(null));
            movie.setDateAdded(record.get("dateAdded").asString(null));
            movie.setReleaseYear(record.get("releaseYear").asString(null));
            movie.setRating(record.get("rating").asString(null));
            movie.setDuration(record.get("duration").asString(null));
            movie.setListedIn(record.get("listedIn").asString(null));
            movie.setDescription(record.get("description").asString(null));
            movie.setDurationMinutes(record.get("durationMinutes").asString(null));
            return movie;
        })
        .all()
        .stream()
        .collect(Collectors.toList());
}
    
    // Marquer un film comme regardé avec rating
    public void markAsWatched(String userId, String movieId, Double rating) {
        String query = """
            MATCH (u:User {user_id: $userId})
            MATCH (m:Movie {movie_id: $movieId})
            MERGE (u)-[w:WATCHED]->(m)
            SET w.rating = $rating
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(movieId).to("movieId")
            .bind(rating).to("rating")
            .run();
        
        // AJOUT : Recalculer les recommandations automatiquement
        recommendationService.recalculateRecommendationsForUser(userId);
    }
    
    // Liker un film
     public void likeMovie(String userId, String movieId) {
        String query = """
            MATCH (u:User {user_id: $userId})
            MATCH (m:Movie {movie_id: $movieId})
            MERGE (u)-[:LIKED]->(m)
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(movieId).to("movieId")
            .run();
        
        // AJOUT : Recalculer les recommandations automatiquement
        recommendationService.recalculateRecommendationsForUser(userId);
    }
    
    // Unliker un film
    public void unlikeMovie(String userId, String movieId) {
        String query = """
            MATCH (u:User {user_id: $userId})-[r:LIKED]->(m:Movie {movie_id: $movieId})
            DELETE r
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(movieId).to("movieId")
            .run();
    }
    
    // Disliker un film
    public void dislikeMovie(String userId, String movieId) {
        String query = """
            MATCH (u:User {user_id: $userId})
            MATCH (m:Movie {movie_id: $movieId})
            MERGE (u)-[:DISLIKED]->(m)
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(movieId).to("movieId")
            .run();
    }
    
    // Retirer le dislike
    public void removeDislike(String userId, String movieId) {
        String query = """
            MATCH (u:User {user_id: $userId})-[r:DISLIKED]->(m:Movie {movie_id: $movieId})
            DELETE r
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(movieId).to("movieId")
            .run();
    }
    
    public Boolean isWatched(String userId, String movieId) {
        return movieRepository.isWatchedByUser(userId, movieId);
    }
    
    public Boolean isLiked(String userId, String movieId) {
        return movieRepository.isLikedByUser(userId, movieId);
    }
    
    // Récupérer le rating d'un utilisateur pour un film
    public Double getUserRating(String userId, String movieId) {
        String query = """
            MATCH (u:User {user_id: $userId})-[w:WATCHED]->(m:Movie {movie_id: $movieId})
            RETURN w.rating AS rating
            """;
        
        return neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(movieId).to("movieId")
            .fetchAs(Double.class)
            .mappedBy((typeSystem, record) -> record.get("rating").asDouble(0.0))
            .one()
            .orElse(0.0);
    }
    
}
