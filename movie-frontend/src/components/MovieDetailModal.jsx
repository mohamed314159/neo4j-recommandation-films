import React, { useState, useEffect } from 'react';
import { X, Star, Eye, Calendar, Globe, Clock, Film as FilmIcon } from 'lucide-react';
import { moviesAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const MovieDetailModal = ({ movie, onClose, onUpdate }) => {
  const { user } = useAuth();
  const [selectedRating, setSelectedRating] = useState(0);
  const [currentRating, setCurrentRating] = useState(0);
  const [watched, setWatched] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadMovieStatus();
  }, [movie.movieId]);

  const loadMovieStatus = async () => {
    try {
      const response = await moviesAPI.getMovieStatus(movie.movieId, user.userId);
      setWatched(response.data.watched);
      setCurrentRating(response.data.rating || 0);
      setSelectedRating(response.data.rating || 0);
    } catch (error) {
      console.error('Error loading movie status:', error);
    }
  };

  const handleRatingSubmit = async () => {
    if (selectedRating === 0) {
      alert('Veuillez sélectionner une note');
      return;
    }

    setLoading(true);
    try {
      // Marquer comme vu avec le rating
      await moviesAPI.markAsWatched(movie.movieId, user.userId, selectedRating);

      // Si rating 1-5: ajouter DISLIKED, sinon si 6-10: ajouter LIKED
      if (selectedRating <= 5) {
        await moviesAPI.dislikeMovie(movie.movieId, user.userId);
        // Retirer LIKED si existe
        try {
          await moviesAPI.unlikeMovie(movie.movieId, user.userId);
        } catch (e) {
          // Pas grave si n'existe pas
        }
      } else {
        await moviesAPI.likeMovie(movie.movieId, user.userId);
        // Retirer DISLIKED si existe
        try {
          await moviesAPI.removeDislike(movie.movieId, user.userId);
        } catch (e) {
          // Pas grave si n'existe pas
        }
      }

      setCurrentRating(selectedRating);
      setWatched(true);
      
      if (onUpdate) onUpdate();
      
      alert('✅ Film noté avec succès !');
    } catch (error) {
      console.error('Error submitting rating:', error);
      alert(' Erreur lors de la notation');
    } finally {
      setLoading(false);
    }
  };

  const handleRemoveRating = async () => {
    if (!window.confirm('Voulez-vous retirer votre note ?')) return;

    setLoading(true);
    try {
      // Retirer les relations (on pourrait aussi juste supprimer WATCHED)
      await moviesAPI.unlikeMovie(movie.movieId, user.userId);
      await moviesAPI.removeDislike(movie.movieId, user.userId);
      
      setCurrentRating(0);
      setSelectedRating(0);
      setWatched(false);
      
      if (onUpdate) onUpdate();
      
      alert('Note retirée');
    } catch (error) {
      console.error('Error removing rating:', error);
    } finally {
      setLoading(false);
    }
  };

  const getRatingLabel = (rating) => {
    if (rating <= 5) return ' Pas aimé';
    return ' Aimé';
  };

  const getActors = () => {
    if (!movie.cast) return [];
    return movie.cast.split(',').slice(0, 5).map(a => a.trim());
  };

  const getGenres = () => {
    if (!movie.listedIn) return [];
    return movie.listedIn.split(',').map(g => g.trim());
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="movie-detail-modal" onClick={(e) => e.stopPropagation()}>
        <button className="modal-close" onClick={onClose}>
          <X size={24} />
        </button>

        <div className="modal-header">
          <h2>{movie.title}</h2>
          <div className="movie-badges">
            <span className="badge badge-type">{movie.type}</span>
            {currentRating > 0 && (
              <span className={`badge ${currentRating <= 5 ? 'badge-disliked' : 'badge-liked'}`}>
                {getRatingLabel(currentRating)} ({currentRating}/10)
              </span>
            )}
          </div>
        </div>

        <div className="modal-body">
          <div className="movie-meta">
            <div className="meta-item">
              <Calendar size={18} />
              <span>{movie.releaseYear}</span>
            </div>
            {movie.country && (
              <div className="meta-item">
                <Globe size={18} />
                <span>{movie.country}</span>
              </div>
            )}
            {movie.duration && (
              <div className="meta-item">
                <Clock size={18} />
                <span>{movie.duration}</span>
              </div>
            )}
            {movie.rating && (
              <div className="meta-item">
                <FilmIcon size={18} />
                <span>{movie.rating}</span>
              </div>
            )}
          </div>

          {movie.description && (
            <div className="movie-description">
              <h3>Synopsis</h3>
              <p>{movie.description}</p>
            </div>
          )}

          {movie.director && (
            <div className="movie-section">
              <h3>🎬 Réalisateur</h3>
              <p>{movie.director}</p>
            </div>
          )}

          {getActors().length > 0 && (
            <div className="movie-section">
              <h3>🎭 Acteurs principaux</h3>
              <div className="actors-list">
                {getActors().map((actor, index) => (
                  <span key={index} className="actor-tag">{actor}</span>
                ))}
              </div>
            </div>
          )}

          {getGenres().length > 0 && (
            <div className="movie-section">
              <h3>🏷️ Genres</h3>
              <div className="genres-list">
                {getGenres().map((genre, index) => (
                  <span key={index} className="genre-tag">{genre}</span>
                ))}
              </div>
            </div>
          )}

          <div className="rating-section">
            <h3>
              {watched ? ' Modifier votre note' : ' Noter ce film'}
            </h3>
            <p className="rating-info">
              1-5 = Pas aimé  | 6-10 = Aimé 
            </p>
            
            <div className="rating-stars">
              {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((rating) => (
                <button
                  key={rating}
                  className={`star-btn ${selectedRating >= rating ? 'active' : ''} ${rating <= 5 ? 'dislike-range' : 'like-range'}`}
                  onClick={() => setSelectedRating(rating)}
                  disabled={loading}
                >
                  <Star size={28} fill={selectedRating >= rating ? 'currentColor' : 'none'} />
                  <span className="star-number">{rating}</span>
                </button>
              ))}
            </div>

            {selectedRating > 0 && (
              <div className="selected-rating-info">
                <p>
                  Votre note : <strong>{selectedRating}/10</strong> - {getRatingLabel(selectedRating)}
                </p>
              </div>
            )}
          </div>
        </div>

        <div className="modal-footer">
          {watched && (
            <button 
              onClick={handleRemoveRating} 
              className="btn-remove"
              disabled={loading}
            >
              Retirer ma note
            </button>
          )}
          <button 
            onClick={handleRatingSubmit} 
            className="btn-submit"
            disabled={loading || selectedRating === 0}
          >
            {loading ? 'Enregistrement...' : watched ? 'Modifier la note' : 'Enregistrer'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default MovieDetailModal;