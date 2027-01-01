package com.movies.recommendation.service;

import com.movies.recommendation.model.Movie;
import com.movies.recommendation.model.dto.MovieRecommendationDTO;
import com.movies.recommendation.model.dto.InfluencerDTO;
import com.movies.recommendation.model.dto.FriendSuggestionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    private final Neo4jClient neo4jClient;
    
    // Récupérer les recommandations pour un utilisateur (depuis les relations RECOMMENDS existantes)
    public List<MovieRecommendationDTO> getRecommendationsForUser(String userId, Integer limit) {
        String query = """
            MATCH (u:User {user_id: $userId})-[r:RECOMMENDS]->(m:Movie)
            OPTIONAL MATCH (u)-[:LIKED]->(m)
            WITH m, r, count(*) > 0 AS isLiked
            OPTIONAL MATCH (u:User {user_id: $userId})-[w:WATCHED]->(m)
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
                   r.score AS score,
                   r.type_affinity AS typeAffinity,
                   r.director_affinity AS directorAffinity,
                   r.cast_affinity AS castAffinity,
                   r.genre_affinity AS genreAffinity,
                   r.country_affinity AS countryAffinity,
                   r.year_affinity AS yearAffinity,
                   r.friends_influence AS friendsInfluence,
                   r.friends_avg_rating AS friendsAvgRating,
                   r.friends_watched_count AS friendsWatchedCount,
                   isLiked,
                   count(w) > 0 AS watched,
                   w.rating AS userRating
            ORDER BY r.score DESC
            LIMIT $limit
            """;
        
        return neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(limit != null ? limit : 20).to("limit")
            .fetchAs(MovieRecommendationDTO.class)
            .mappedBy((typeSystem, record) -> {
                MovieRecommendationDTO dto = new MovieRecommendationDTO();
                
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
                
                dto.setMovie(movie);
                dto.setScore(record.get("score").asDouble());
                dto.setTypeAffinity(record.get("typeAffinity").asDouble(0.0));
                dto.setDirectorAffinity(record.get("directorAffinity").asDouble(0.0));
                dto.setCastAffinity(record.get("castAffinity").asDouble(0.0));
                dto.setGenreAffinity(record.get("genreAffinity").asDouble(0.0));
                dto.setCountryAffinity(record.get("countryAffinity").asDouble(0.0));
                dto.setYearAffinity(record.get("yearAffinity").asDouble(0.0));
                dto.setFriendsInfluence(record.get("friendsInfluence").asDouble(0.0));
                dto.setFriendsAvgRating(record.get("friendsAvgRating").asDouble(0.0));
                dto.setFriendsWatchedCount(record.get("friendsWatchedCount").asInt(0));
                dto.setLiked(record.get("isLiked").asBoolean(false));
                dto.setWatched(record.get("watched").asBoolean(false));
                dto.setUserRating(record.get("userRating").asDouble(0.0));
                
                return dto;
            })
            .all()
            .stream()
            .collect(Collectors.toList());
    }
    
    // Obtenir des films populaires (basé sur le nombre de likes)
    public List<Movie> getPopularMovies(Integer limit) {
        String query = """
            MATCH (m:Movie)
            OPTIONAL MATCH (u:User)-[:LIKED]->(m)
            WITH m, count(u) AS likes
            ORDER BY likes DESC
            RETURN m
            LIMIT $limit
            """;
        
        return neo4jClient.query(query)
            .bind(limit != null ? limit : 20).to("limit")
            .fetchAs(Movie.class)
            .mappedBy((typeSystem, record) -> {
                var node = record.get("m").asNode();
                Movie movie = new Movie();
                movie.setMovieId(node.get("movie_id").asString());
                movie.setShowId(node.get("show_id").asString(null));
                movie.setTitle(node.get("title").asString());
                movie.setType(node.get("type").asString(null));
                movie.setDirector(node.get("director").asString(null));
                movie.setCast(node.get("cast").asString(null));
                movie.setCountry(node.get("country").asString(null));
                movie.setDateAdded(node.get("date_added").asString(null));
                movie.setReleaseYear(node.get("release_year").asString(null));
                movie.setRating(node.get("rating").asString(null));
                movie.setDuration(node.get("duration").asString(null));
                movie.setListedIn(node.get("listed_in").asString(null));
                movie.setDescription(node.get("description").asString(null));
                movie.setDurationMinutes(node.get("duration_minutes").asString(null));
                return movie;
            })
            .all()
            .stream()
            .collect(Collectors.toList());
    }
    
    // Films aimés par les amis (ceux avec rating 6-10)
    public List<Movie> getFriendsLikedMovies(String userId, Integer limit) {
        String query = """
            MATCH (u:User {user_id: $userId})-[:FRIEND_OF]->(friend:User)-[:LIKED]->(m:Movie)
            WHERE NOT (u)-[:WATCHED]->(m)
            WITH m, count(DISTINCT friend) AS friendLikes
            ORDER BY friendLikes DESC
            RETURN m
            LIMIT $limit
            """;
        
        return neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(limit != null ? limit : 20).to("limit")
            .fetchAs(Movie.class)
            .mappedBy((typeSystem, record) -> {
                var node = record.get("m").asNode();
                Movie movie = new Movie();
                movie.setMovieId(node.get("movie_id").asString());
                movie.setShowId(node.get("show_id").asString(null));
                movie.setTitle(node.get("title").asString());
                movie.setType(node.get("type").asString(null));
                movie.setDirector(node.get("director").asString(null));
                movie.setCast(node.get("cast").asString(null));
                movie.setCountry(node.get("country").asString(null));
                movie.setDateAdded(node.get("date_added").asString(null));
                movie.setReleaseYear(node.get("release_year").asString(null));
                movie.setRating(node.get("rating").asString(null));
                movie.setDuration(node.get("duration").asString(null));
                movie.setListedIn(node.get("listed_in").asString(null));
                movie.setDescription(node.get("description").asString(null));
                movie.setDurationMinutes(node.get("duration_minutes").asString(null));
                return movie;
            })
            .all()
            .stream()
            .collect(Collectors.toList());
    }
    
    // ==========================================
    // REQUÊTE D'AGRÉGATION : INFLUENCEURS
    // ==========================================
    public List<InfluencerDTO> getTopInfluencers(Integer limit) {
        String query = """
            MATCH (influencer:User)-[:FRIEND_OF]->(follower:User)
            OPTIONAL MATCH (influencer)-[like:LIKED]->(m:Movie)<-[watch:WATCHED]-(follower)
            WHERE watch.rating >= 6
            
            WITH influencer, 
                 COUNT(DISTINCT follower) AS total_friends,
                 COUNT(DISTINCT m) AS films_influences,
                 COLLECT(DISTINCT follower.username)[0..5] AS influenced_users
            
            WITH influencer, total_friends, films_influences, influenced_users,
                 CASE WHEN total_friends > 0 
                      THEN round((films_influences * 1.0 / total_friends) * 100) 
                      ELSE 0 END AS influence_rate
            
            OPTIONAL MATCH (influencer)-[:LIKED]->(liked_movie:Movie)
            WITH influencer, total_friends, films_influences, influenced_users, 
                 influence_rate,
                 SIZE(COLLECT(DISTINCT liked_movie.listed_in)) AS genre_diversity
            
            OPTIONAL MATCH (influencer)-[:LIKED]->(all_liked:Movie)
            WITH influencer, total_friends, films_influences, influenced_users, 
                 influence_rate, genre_diversity,
                 COUNT(all_liked) AS total_liked
            
            WHERE total_friends >= 5 AND total_liked >= 10
            
            WITH influencer, total_friends, films_influences, influenced_users,
                 influence_rate, genre_diversity, total_liked,
                 (films_influences * 2.0 + total_friends * 1.5 + genre_diversity * 0.5) AS influence_score
            
            RETURN influencer.user_id AS userId,
                   influencer.username AS username,
                   influencer.email AS email,
                   total_friends AS friendsCount,
                   total_liked AS likedMovies,
                   films_influences AS influencedMovies,
                   influence_rate AS influenceRate,
                   genre_diversity AS genreDiversity,
                   round(influence_score * 10) / 10 AS influenceScore,
                   influenced_users AS influencedUsers
            
            ORDER BY influence_score DESC
            LIMIT $limit
            """;
        
        return neo4jClient.query(query)
            .bind(limit != null ? limit : 20).to("limit")
            .fetchAs(InfluencerDTO.class)
            .mappedBy((typeSystem, record) -> {
                InfluencerDTO dto = new InfluencerDTO();
                dto.setUserId(record.get("userId").asString());
                dto.setUsername(record.get("username").asString());
                dto.setEmail(record.get("email").asString());
                dto.setFriendsCount(record.get("friendsCount").asInt());
                dto.setLikedMovies(record.get("likedMovies").asInt());
                dto.setInfluencedMovies(record.get("influencedMovies").asInt());
                dto.setInfluenceRate(record.get("influenceRate").asDouble());
                dto.setGenreDiversity(record.get("genreDiversity").asInt());
                dto.setInfluenceScore(record.get("influenceScore").asDouble());
                dto.setInfluencedUsers(record.get("influencedUsers").asList(obj -> obj.toString()));
                return dto;
            })
            .all()
            .stream()
            .collect(Collectors.toList());
    }
    
    // ==========================================
    // STATISTIQUES GLOBALES
    // ==========================================
    public Map<String, Object> getGlobalStats() {
        String query = """
            MATCH (u:User) 
            WITH COUNT(u) AS total_users
            
            MATCH (m:Movie)
            WITH total_users, COUNT(m) AS total_movies
            
            MATCH ()-[w:WATCHED]->()
            WITH total_users, total_movies, COUNT(w) AS total_ratings
            
            MATCH ()-[f:FRIEND_OF]->()
            WITH total_users, total_movies, total_ratings, 
                 COUNT(f) AS total_friendships
            
            MATCH ()-[l:LIKED]->()
            WITH total_users, total_movies, total_ratings, total_friendships,
                 COUNT(l) AS total_likes
            
            MATCH (u:User)-[w:WATCHED]->(m:Movie)
            WITH total_users, total_movies, total_ratings, total_friendships,
                 total_likes, AVG(w.rating) AS avg_rating_global
            
            MATCH (popular:Movie)<-[likes:LIKED]-()
            WITH total_users, total_movies, total_ratings, total_friendships,
                 total_likes, avg_rating_global,
                 popular, COUNT(likes) AS like_count
            ORDER BY like_count DESC
            LIMIT 1
            
            WITH total_users, total_movies, total_ratings, total_friendships,
                 total_likes, avg_rating_global,
                 popular.title AS most_popular_movie, like_count AS most_popular_likes
            
            MATCH (active:User)-[watched:WATCHED]->()
            WITH total_users, total_movies, total_ratings, total_friendships,
                 total_likes, avg_rating_global, most_popular_movie, most_popular_likes,
                 active, COUNT(watched) AS watch_count
            ORDER BY watch_count DESC
            LIMIT 1
            
            RETURN total_users AS users,
                   total_movies AS movies,
                   total_ratings AS ratings,
                   total_friendships / 2 AS friendships,
                   total_likes AS likes,
                   round(avg_rating_global * 10) / 10 AS avgRating,
                   most_popular_movie AS mostPopularMovie,
                   most_popular_likes AS mostPopularLikes,
                   active.username AS mostActiveUser,
                   watch_count AS mostActiveWatchCount,
                   round((total_ratings * 1.0 / total_users) * 10) / 10 AS avgMoviesPerUser
            """;
        
        return neo4jClient.query(query)
            .fetch()
            .one()
            .orElse(Map.of());
    }
    
    // ==========================================
    // SUGGESTIONS D'AMIS
    // ==========================================
    public List<FriendSuggestionDTO> getFriendSuggestions(String userId, Integer limit) {
        String query = """
            MATCH (me:User {user_id: $userId})
            MATCH path = (me)-[:FRIEND_OF*2]-(suggestion:User)
            WHERE NOT (me)-[:FRIEND_OF]-(suggestion)
              AND me <> suggestion
            
            WITH me, suggestion, COUNT(DISTINCT path) AS mutual_friends
            
            OPTIONAL MATCH (me)-[:LIKED]->(m1:Movie)<-[:LIKED]-(suggestion)
            WITH me, suggestion, mutual_friends, 
                 COLLECT(DISTINCT m1.title) AS common_liked_movies,
                 COUNT(DISTINCT m1) AS nb_common_movies
            
            OPTIONAL MATCH (me)-[:WATCHED]->(mw:Movie)<-[:WATCHED]-(suggestion)
            WITH me, suggestion, mutual_friends, common_liked_movies, 
                 nb_common_movies,
                 COUNT(DISTINCT mw) AS common_watched
            
            WITH me, suggestion, mutual_friends, common_liked_movies, 
                 nb_common_movies, common_watched,
                 (mutual_friends * 3.0 + nb_common_movies * 5.0 + common_watched * 2.0) AS compatibility_score
            
            WHERE mutual_friends >= 1 OR nb_common_movies >= 3
            
            MATCH shortestPath = shortestPath((me)-[:FRIEND_OF*]-(suggestion))
            
            RETURN suggestion.user_id AS userId,
                   suggestion.username AS username,
                   suggestion.email AS email,
                   mutual_friends AS mutualFriends,
                   nb_common_movies AS commonLikedMovies,
                   common_watched AS commonWatchedMovies,
                   common_liked_movies[0..3] AS exampleMovies,
                   round(compatibility_score * 10) / 10 AS compatibilityScore,
                   [node IN nodes(shortestPath) | node.username] AS connectionPath,
                   length(shortestPath) AS degreeOfSeparation
            
            ORDER BY compatibility_score DESC, mutual_friends DESC
            LIMIT $limit
            """;
        
        return neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(limit != null ? limit : 20).to("limit")
            .fetchAs(FriendSuggestionDTO.class)
            .mappedBy((typeSystem, record) -> {
                FriendSuggestionDTO dto = new FriendSuggestionDTO();
                dto.setUserId(record.get("userId").asString());
                dto.setUsername(record.get("username").asString());
                dto.setEmail(record.get("email").asString());
                dto.setMutualFriends(record.get("mutualFriends").asInt());
                dto.setCommonLikedMovies(record.get("commonLikedMovies").asInt());
                dto.setCommonWatchedMovies(record.get("commonWatchedMovies").asInt());
                dto.setExampleMovies(record.get("exampleMovies").asList(obj -> obj.toString()));
                dto.setCompatibilityScore(record.get("compatibilityScore").asDouble());
                dto.setConnectionPath(record.get("connectionPath").asList(obj -> obj.toString()));
                dto.setDegreeOfSeparation(record.get("degreeOfSeparation").asInt());
                return dto;
            })
            .all()
            .stream()
            .collect(Collectors.toList());
    }
}