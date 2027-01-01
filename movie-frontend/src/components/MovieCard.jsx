import React from 'react';
import { TrendingUp, Eye, Star } from 'lucide-react';

const MovieCard = ({ movie, score, showScore = false, userRating, watched, onClick }) => {
  
  const getGenres = () => {
    if (!movie.listedIn) return '';
    return movie.listedIn.split(',').slice(0, 2).join(', ');
  };

  const getRatingColor = () => {
    if (!userRating) return '';
    if (userRating <= 5) return 'rating-disliked';
    return 'rating-liked';
  };

  return (
    <div className="movie-card" onClick={onClick}>
      {showScore && score && (
        <div className="recommendation-badge">
          <TrendingUp size={16} />
          <span>{score.toFixed(1)}</span>
        </div>
      )}

      {watched && userRating > 0 && (
        <div className={`user-rating-badge ${getRatingColor()}`}>
          <Star size={16} fill="currentColor" />
          <span>{userRating}/10</span>
        </div>
      )}

      {watched && !userRating && (
        <div className="watched-badge">
          <Eye size={16} />
          <span>Vu</span>
        </div>
      )}

      <div className="movie-card-header">
        <h3>{movie.title}</h3>
        <div className="movie-type">{movie.type}</div>
      </div>

      <div className="movie-info">
        <p className="movie-year">📅 {movie.releaseYear}</p>
        <p className="movie-genre"> {getGenres()}</p>
        {movie.director && (
          <p className="movie-director">🎬 {movie.director}</p>
        )}
        <p className="movie-duration">⏱️ {movie.duration}</p>
      </div>

      <p className="movie-description">
        {movie.description?.substring(0, 120)}...
      </p>

      <div className="click-to-view">
        Cliquer pour noter →
      </div>
    </div>
  );
};

export default MovieCard;