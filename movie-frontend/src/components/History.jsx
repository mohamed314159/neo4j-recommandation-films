import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { moviesAPI } from '../services/api';
import MovieCard from './MovieCard';
import { History as HistoryIcon, Star } from 'lucide-react';
import MovieDetailModal from './MovieDetailModal';

const History = () => {
  const { user } = useAuth();
  const [watchedMovies, setWatchedMovies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    total: 0,
    avgRating: 0,
    genres: {},
  });
const [selectedMovie, setSelectedMovie] = useState(null);

  useEffect(() => {
    loadHistory();
  }, [user]);

  const loadHistory = async () => {
    setLoading(true);
    try {
      const response = await moviesAPI.getWatchedMovies(user.userId);
      setWatchedMovies(response.data);
      calculateStats(response.data);
    } catch (error) {
      console.error('Error loading history:', error);
    } finally {
      setLoading(false);
    }
  };

  const calculateStats = (movies) => {
    const total = movies.length;
    
    // Calculer la note moyenne (si disponible)
    // Note: vous devrez peut-être ajuster selon votre structure de données
    
    // Compter les genres
    const genreCount = {};
    movies.forEach(movie => {
      if (movie.listedIn) {
        movie.listedIn.split(',').forEach(genre => {
          const g = genre.trim();
          genreCount[g] = (genreCount[g] || 0) + 1;
        });
      }
    });

    setStats({
      total,
      avgRating: 0, // À implémenter si vous avez les ratings
      genres: genreCount,
    });
  };

  const getTopGenres = () => {
    return Object.entries(stats.genres)
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5);
  };

  return (
    <div className="history-container">
      <div className="history-header">
        <h1>📚 Mon Historique</h1>
        <p>Films et séries que vous avez regardés</p>
      </div>

      {loading ? (
        <div className="loading">Chargement de votre historique...</div>
      ) : (
        <>
          <div className="stats-grid">
            <div className="stat-card">
              <HistoryIcon size={32} />
              <h3>{stats.total}</h3>
              <p>Films regardés</p>
            </div>

            <div className="stat-card">
              <Star size={32} />
              <h3>{getTopGenres().length}</h3>
              <p>Genres différents</p>
            </div>
          </div>

          {getTopGenres().length > 0 && (
            <div className="top-genres">
              <h3>Vos genres préférés</h3>
              <div className="genre-bars">
                {getTopGenres().map(([genre, count]) => (
                  <div key={genre} className="genre-bar-item">
                    <span className="genre-name">{genre}</span>
                    <div className="genre-bar">
                      <div
                        className="genre-bar-fill"
                        style={{ width: `${(count / stats.total) * 100}%` }}
                      />
                    </div>
                    <span className="genre-count">{count}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {watchedMovies.length === 0 ? (
            <div className="empty-state">
              <HistoryIcon size={64} />
              <p>Vous n'avez pas encore regardé de films</p>
              <p>Commencez à explorer et marquez les films que vous regardez !</p>
            </div>
          ) : (
            <div className="movies-section">
              <h2>Tous vos films ({watchedMovies.length})</h2>
              <div className="movies-grid">
                {watchedMovies.map((movie) => (
                  <MovieCard
                    onClick={() => setSelectedMovie(movie)}
                    key={movie.movieId}
                    movie={movie}
                    onMovieUpdate={loadHistory}
                  />
                ))}
              </div>
            </div>
          )}
        </>
      )}
      {selectedMovie && (
        <MovieDetailModal
            movie={selectedMovie}
            onClose={() => {
            setSelectedMovie(null);
            loadHistory();
            }}
            onUpdate={loadHistory}
        />
        )}
    </div>
  );
};

export default History;
