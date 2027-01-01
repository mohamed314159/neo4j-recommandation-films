package com.movies.recommendation.service;

import com.movies.recommendation.model.User;
import com.movies.recommendation.model.dto.AuthResponse;
import com.movies.recommendation.model.dto.LoginRequest;
import com.movies.recommendation.model.dto.RegisterRequest;
import com.movies.recommendation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email ou username existe déjà
        Optional<User> existing = userRepository.findByEmailOrUsername(request.getEmail(), request.getUsername());
        if (existing.isPresent()) {
            throw new RuntimeException("Email ou username déjà utilisé");
        }
        
        // Créer le nouvel utilisateur avec mot de passe hashé
        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now().toString());
        
        User savedUser = userRepository.save(user);
        
        // Ne pas renvoyer le mot de passe
        savedUser.setPassword(null);
        
        return new AuthResponse("Inscription réussie", savedUser);
    }
    
    public AuthResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
        
        User user = userOpt.get();
        
        // CORRECTION : Vérifier le format AVANT d'utiliser BCrypt
        boolean passwordMatch = false;
        
        try {
            String storedPassword = user.getPassword();
            
            if (storedPassword == null || storedPassword.isEmpty()) {
                throw new RuntimeException("Email ou mot de passe incorrect");
            }
            
            // Vérifier si le mot de passe est hashé (commence par $2a$ ou $2b$)
            if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) {
                // Mot de passe hashé - utiliser BCrypt
                passwordMatch = passwordEncoder.matches(request.getPassword(), storedPassword);
                System.out.println(" Vérification avec BCrypt pour : " + user.getEmail());
            } else {
                // Mot de passe en clair - comparaison directe
                passwordMatch = request.getPassword().equals(storedPassword);
                System.out.println(" Vérification en CLAIR pour : " + user.getEmail());
            }
        } catch (Exception e) {
            System.err.println(" Erreur lors de la vérification du mot de passe : " + e.getMessage());
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
        
        if (!passwordMatch) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
        
        // Ne pas renvoyer le mot de passe
        user.setPassword(null);
        
        return new AuthResponse("Connexion réussie", user);
    }
}