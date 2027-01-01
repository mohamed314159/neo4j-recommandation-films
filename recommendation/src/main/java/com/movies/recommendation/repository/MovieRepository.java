package com.movies.recommendation.repository;

import com.movies.recommendation.model.Movie;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface MovieRepository extends Neo4jRepository<Movie, String> {
    
    Optional<Movie> findByMovieId(String movieId);
    
    // Recherche de films par titre
    @Query("MATCH (m:Movie) WHERE toLower(m.title) CONTAINS toLower($searchTerm) RETURN m LIMIT 50")
    List<Movie> searchByTitle(@Param("searchTerm") String searchTerm);
    
    // Recherche par genre
    @Query("MATCH (m:Movie) WHERE m.listed_in CONTAINS $genre RETURN m LIMIT 50")
    List<Movie> findByGenre(@Param("genre") String genre);
    
    // Recherche par acteur
    @Query("MATCH (m:Movie) WHERE m.cast CONTAINS $actor RETURN m LIMIT 50")
    List<Movie> findByActor(@Param("actor") String actor);
    
    // Recherche par réalisateur
    @Query("MATCH (m:Movie) WHERE m.director CONTAINS $director RETURN m LIMIT 50")
    List<Movie> findByDirector(@Param("director") String director);
    
    // Films regardés par un utilisateur
    @Query("""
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
           m.duration_minutes AS durationMinutes,
           w.rating AS userRating
    ORDER BY w.rating DESC
    """)
    List<Movie> findWatchedByUser(@Param("userId") String userId);
    
    // Vérifier si un film a été regardé
    @Query("MATCH (u:User {user_id: $userId})-[:WATCHED]->(m:Movie {movie_id: $movieId}) RETURN count(m) > 0")
    Boolean isWatchedByUser(@Param("userId") String userId, @Param("movieId") String movieId);
    
    // Vérifier si un film est liké
    @Query("MATCH (u:User {user_id: $userId})-[:LIKED]->(m:Movie {movie_id: $movieId}) RETURN count(m) > 0")
    Boolean isLikedByUser(@Param("userId") String userId, @Param("movieId") String movieId);
    
    @Query("MATCH (m:Movie) RETURN count(m)")
    Long countAllMovies();

    // Remplacez l'ancienne méthode par celle-ci
    @Query("""
    MATCH (u:User {user_id: $userId})-[w:WATCHED]->(m:Movie)
    RETURN m, w.rating AS rating
    ORDER BY w.rating DESC
    """)
    List<Map<String, Object>> findWatchedByUserWithRating(@Param("userId") String userId);
}