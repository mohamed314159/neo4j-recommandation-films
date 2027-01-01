package com.movies.recommendation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationCalculationService {
    
    private final Neo4jClient neo4jClient;
    
    public void recalculateRecommendationsForUser(String userId) {
        log.info("Recalculating recommendations for user: {}", userId);
        
        String query = """
            // Supprimer les anciennes recommandations de cet utilisateur
            MATCH (u:User {user_id: $userId})-[r:RECOMMENDS]->()
            DELETE r
            
            WITH u
            
            // Collecter les films vus
            OPTIONAL MATCH (u)-[w:WATCHED]->(watched:Movie)
            WITH u, 
                 COLLECT({
                     movie: watched, 
                     rating: w.rating,
                     type: watched.type,
                     director: watched.director,
                     cast: watched.cast,
                     country: watched.country,
                     listed_in: watched.listed_in,
                     release_year: watched.release_year
                 }) AS watched_data,
                 AVG(w.rating) AS user_avg_rating
            
            // Candidats non vus
            MATCH (m:Movie)
            WHERE NOT (u)-[:WATCHED]->(m)
            
            // Calculer les scores
            WITH u, m, watched_data, user_avg_rating,
              SIZE([w IN watched_data WHERE w.type = m.type]) AS type_score,
              SIZE([w IN watched_data WHERE w.director = m.director 
                   AND m.director IS NOT NULL AND m.director <> '']) AS director_score,
              REDUCE(s = 0, w IN watched_data | 
                CASE WHEN w.cast IS NOT NULL AND m.cast IS NOT NULL
                THEN s + SIZE([actor IN split(m.cast, ',') 
                               WHERE trim(actor) IN [a IN split(w.cast, ',') | trim(a)]])
                ELSE s END
              ) AS cast_score,
              SIZE([w IN watched_data WHERE w.country = m.country 
                   AND m.country IS NOT NULL AND m.country <> '']) AS country_score,
              REDUCE(s = 0, w IN watched_data | 
                CASE WHEN w.listed_in IS NOT NULL AND m.listed_in IS NOT NULL
                THEN s + SIZE([genre IN split(m.listed_in, ',') 
                               WHERE trim(genre) IN [g IN split(w.listed_in, ',') | trim(g)]])
                ELSE s END
              ) AS genre_score,
              SIZE([w IN watched_data WHERE w.release_year = m.release_year 
                   AND m.release_year IS NOT NULL]) AS year_score
            
            // Avis des amis
            OPTIONAL MATCH (u)-[:FRIEND_OF]->(friend:User)-[friend_rating:WATCHED]->(m)
            WITH u, m, type_score, director_score, cast_score, country_score, genre_score, year_score,
                 user_avg_rating, AVG(friend_rating.rating) AS friends_avg_rating, 
                 COUNT(friend_rating) AS friends_count
            
            // Pondération
            WITH u, m,
                 type_score * 2.0 AS weighted_type,
                 director_score * 3.0 AS weighted_director,
                 cast_score * 1.5 AS weighted_cast,
                 country_score * 1.0 AS weighted_country,
                 genre_score * 2.5 AS weighted_genre,
                 year_score * 0.5 AS weighted_year,
                 CASE WHEN friends_count > 0 THEN friends_avg_rating * 4.0 ELSE 0 END AS weighted_friends,
                 user_avg_rating,
                 friends_avg_rating,
                 friends_count
            
            WHERE (weighted_type + weighted_director + weighted_cast + weighted_country + 
                   weighted_genre + weighted_year + weighted_friends) > 0.5
            
            CREATE (u)-[:RECOMMENDS {
                score: weighted_type + weighted_director + weighted_cast + weighted_country + 
                       weighted_genre + weighted_year + weighted_friends,
                type_affinity: weighted_type,
                director_affinity: weighted_director,
                cast_affinity: weighted_cast,
                country_affinity: weighted_country,
                genre_affinity: weighted_genre,
                year_affinity: weighted_year,
                friends_influence: weighted_friends,
                user_avg_rating: user_avg_rating,
                friends_avg_rating: friends_avg_rating,
                friends_watched_count: friends_count
            }]->(m)
            """;
        
        try {
            neo4jClient.query(query)
                .bind(userId).to("userId")
                .run();
            log.info("Recommendations recalculated successfully for user: {}", userId);
        } catch (Exception e) {
            log.error("Error recalculating recommendations for user: {}", userId, e);
        }
    }
    
    // Recalculer pour tous les utilisateurs (pour tâche planifiée)
    public void recalculateAllRecommendations() {
        log.info("Recalculating recommendations for all users");
        
        String query = """
            // Supprimer toutes les recommandations
            MATCH ()-[r:RECOMMENDS]->() DELETE r
            
            WITH 1 AS dummy
            
            MATCH (u:User)
            WITH COLLECT(u) AS all_users
            UNWIND range(0, size(all_users)-1, 20) AS batch_start
            WITH all_users[batch_start..batch_start+20] AS user_batch
            
            UNWIND user_batch AS u
            
            OPTIONAL MATCH (u)-[r:WATCHED]->(watched:Movie)
            WITH u, 
                 COLLECT({
                     movie: watched, 
                     rating: r.rating,
                     type: watched.type,
                     director: watched.director,
                     cast: watched.cast,
                     country: watched.country,
                     listed_in: watched.listed_in,
                     release_year: watched.release_year
                 }) AS watched_data,
                 AVG(r.rating) AS user_avg_rating
            
            MATCH (m:Movie)
            WHERE NOT (u)-[:WATCHED]->(m)
            
            WITH u, m, watched_data, user_avg_rating,
              SIZE([w IN watched_data WHERE w.type = m.type]) AS type_score,
              SIZE([w IN watched_data WHERE w.director = m.director 
                   AND m.director IS NOT NULL AND m.director <> '']) AS director_score,
              REDUCE(s = 0, w IN watched_data | 
                CASE WHEN w.cast IS NOT NULL AND m.cast IS NOT NULL
                THEN s + SIZE([actor IN split(m.cast, ',') 
                               WHERE trim(actor) IN [a IN split(w.cast, ',') | trim(a)]])
                ELSE s END
              ) AS cast_score,
              SIZE([w IN watched_data WHERE w.country = m.country 
                   AND m.country IS NOT NULL AND m.country <> '']) AS country_score,
              REDUCE(s = 0, w IN watched_data | 
                CASE WHEN w.listed_in IS NOT NULL AND m.listed_in IS NOT NULL
                THEN s + SIZE([genre IN split(m.listed_in, ',') 
                               WHERE trim(genre) IN [g IN split(w.listed_in, ',') | trim(g)]])
                ELSE s END
              ) AS genre_score,
              SIZE([w IN watched_data WHERE w.release_year = m.release_year 
                   AND m.release_year IS NOT NULL]) AS year_score
            
            OPTIONAL MATCH (u)-[:FRIEND_OF]->(friend:User)-[friend_rating:WATCHED]->(m)
            WITH u, m, type_score, director_score, cast_score, country_score, genre_score, year_score,
                 user_avg_rating, AVG(friend_rating.rating) AS friends_avg_rating, 
                 COUNT(friend_rating) AS friends_count
            
            WITH u, m,
                 type_score * 2.0 AS weighted_type,
                 director_score * 3.0 AS weighted_director,
                 cast_score * 1.5 AS weighted_cast,
                 country_score * 1.0 AS weighted_country,
                 genre_score * 2.5 AS weighted_genre,
                 year_score * 0.5 AS weighted_year,
                 CASE WHEN friends_count > 0 THEN friends_avg_rating * 4.0 ELSE 0 END AS weighted_friends,
                 user_avg_rating,
                 friends_avg_rating,
                 friends_count
            
            WHERE (weighted_type + weighted_director + weighted_cast + weighted_country + 
                   weighted_genre + weighted_year + weighted_friends) > 0.5
            
            CREATE (u)-[:RECOMMENDS {
                score: weighted_type + weighted_director + weighted_cast + weighted_country + 
                       weighted_genre + weighted_year + weighted_friends,
                type_affinity: weighted_type,
                director_affinity: weighted_director,
                cast_affinity: weighted_cast,
                country_affinity: weighted_country,
                genre_affinity: weighted_genre,
                year_affinity: weighted_year,
                friends_influence: weighted_friends,
                user_avg_rating: user_avg_rating,
                friends_avg_rating: friends_avg_rating,
                friends_watched_count: friends_count
            }]->(m)
            """;
        
        try {
            neo4jClient.query(query).run();
            log.info("All recommendations recalculated successfully");
        } catch (Exception e) {
            log.error("Error recalculating all recommendations", e);
        }
    }
}