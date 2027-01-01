package com.movies.recommendation.controller;

import com.movies.recommendation.model.User;
import com.movies.recommendation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUser(@PathVariable String userId) {
        return userService.getUserById(userId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{userId}/friends")
    public ResponseEntity<List<User>> getFriends(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getFriends(userId));
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<User>> searchUsers(
            @RequestParam String q,
            @RequestParam String currentUserId) {
        return ResponseEntity.ok(userService.searchUsers(q, currentUserId));
    }
    
    @PostMapping("/{userId}/friends/{friendId}")
    public ResponseEntity<Map<String, String>> addFriend(
            @PathVariable String userId,
            @PathVariable String friendId) {
        try {
            userService.addFriend(userId, friendId);
            return ResponseEntity.ok(Map.of("message", "Ami ajouté avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{userId}/friends/{friendId}")
    public ResponseEntity<Map<String, String>> removeFriend(
            @PathVariable String userId,
            @PathVariable String friendId) {
        try {
            userService.removeFriend(userId, friendId);
            return ResponseEntity.ok(Map.of("message", "Ami retiré avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{userId}/friends/{friendId}/status")
    public ResponseEntity<Map<String, Boolean>> checkFriendship(
            @PathVariable String userId,
            @PathVariable String friendId) {
        Boolean areFriends = userService.areFriends(userId, friendId);
        return ResponseEntity.ok(Map.of("areFriends", areFriends));
    }
}