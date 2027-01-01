package com.movies.recommendation.service;

import com.movies.recommendation.model.User;
import com.movies.recommendation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final Neo4jClient neo4jClient;
    
    public Optional<User> getUserById(String userId) {
        return userRepository.findById(userId);
    }
    
    public List<User> getFriends(String userId) {
        return userRepository.findFriendsByUserId(userId);
    }
    
    public List<User> searchUsers(String searchTerm, String currentUserId) {
        return userRepository.searchUsersByUsername(searchTerm, currentUserId);
    }
    
    public void addFriend(String userId, String friendId) {
        String query = """
            MATCH (u:User {user_id: $userId})
            MATCH (f:User {user_id: $friendId})
            MERGE (u)-[:FRIEND_OF]->(f)
            MERGE (f)-[:FRIEND_OF]->(u)
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(friendId).to("friendId")
            .run();
    }
    
    public void removeFriend(String userId, String friendId) {
        String query = """
            MATCH (u:User {user_id: $userId})-[r1:FRIEND_OF]->(f:User {user_id: $friendId})
            MATCH (f)-[r2:FRIEND_OF]->(u)
            DELETE r1, r2
            """;
        
        neo4jClient.query(query)
            .bind(userId).to("userId")
            .bind(friendId).to("friendId")
            .run();
    }
    
    public Boolean areFriends(String userId, String friendId) {
        return userRepository.areFriends(userId, friendId);
    }
}