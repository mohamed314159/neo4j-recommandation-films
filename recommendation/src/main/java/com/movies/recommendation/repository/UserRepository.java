package com.movies.recommendation.repository;

import com.movies.recommendation.model.User;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends Neo4jRepository<User, String> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsername(String username);
    
    @Query("MATCH (u:User) WHERE u.email = $email OR u.username = $username RETURN u")
    Optional<User> findByEmailOrUsername(@Param("email") String email, @Param("username") String username);
    
    // Récupérer les amis d'un utilisateur
    @Query("MATCH (u:User {user_id: $userId})-[:FRIEND_OF]->(friend:User) RETURN friend")
    List<User> findFriendsByUserId(@Param("userId") String userId);
    
    // Chercher des utilisateurs par username (pour recherche d'amis)
    @Query("MATCH (u:User) WHERE u.username CONTAINS $searchTerm AND u.user_id <> $currentUserId RETURN u LIMIT 20")
    List<User> searchUsersByUsername(@Param("searchTerm") String searchTerm, @Param("currentUserId") String currentUserId);
    
    // Vérifier si deux users sont amis
    @Query("MATCH (u1:User {user_id: $userId1})-[:FRIEND_OF]->(u2:User {user_id: $userId2}) RETURN count(u2) > 0")
    Boolean areFriends(@Param("userId1") String userId1, @Param("userId2") String userId2);
    
    @Query("MATCH (u:User) RETURN count(u)")
    Long countAllUsers();
}