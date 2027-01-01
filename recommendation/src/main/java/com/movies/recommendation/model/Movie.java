package com.movies.recommendation.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import lombok.Data;

@Node("Movie")
@Data
public class Movie {
    
    @Id
    @Property("movie_id")
    private String movieId;
    
    @Property("show_id")
    private String showId;
    
    @Property("title")
    private String title;
    
    @Property("type")
    private String type;
    
    @Property("director")
    private String director;
    
    @Property("cast")
    private String cast;
    
    @Property("country")
    private String country;
    
    @Property("date_added")
    private String dateAdded;
    
    @Property("release_year")
    private String releaseYear;
    
    @Property("rating")
    private String rating;
    
    @Property("duration")
    private String duration;
    
    @Property("listed_in")
    private String listedIn;
    
    @Property("description")
    private String description;
    
    @Property("duration_minutes")
    private String durationMinutes;
}