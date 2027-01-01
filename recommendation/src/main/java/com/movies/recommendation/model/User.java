package com.movies.recommendation.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import lombok.Data;

@Node("User")
@Data
public class User {
    
    @Id
    @Property("user_id")
    private String userId;
    
    @Property("username")
    private String username;
    
    @Property("email")
    private String email;
    
    @Property("password")
    private String password;
    
    @Property("created_at")
    private String createdAt;
}