import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { moviesAPI } from '../services/api';
import MovieCard from './MovieCard';
import MovieDetailModal from './MovieDetailModal';
import { TrendingUp, Users, Star } from 'lucide-react';

const Home = () => {
  const { user } = useAuth();
  const [recommendations, setRecommendations] = useState([]);
  const [friendsLiked, setFriendsLiked] = useState([]);
  const [popular, setPopular] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('recommendations');
  const [selectedMovie, setSelectedMovie] = useState(null);

  useEffect(() => {
    loadData();
  }, [user]);

  const loadData = async () => {
    setLoading(true);
    try {
      const [recsRes, friendsRes, popularRes] = await Promise.all([
        moviesAPI.getRecommendations(user.userId, 20),
        moviesAPI.getPopularMovies(20),
      ]);

      setRecommendations(recsRes.data);
      setPopular(popularRes.data);
    } catch (error) {
      console.error('Error loading data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleMovieClick = (movie, rec = null) => {
    setSelectedMovie({ ...movie, recommendation: rec });
  };

  const handleCloseModal = () => {
    setSelectedMovie(null);
    loadData(); // Recharger les données après fermeture
  };

  const renderContent = () => {
    if (loading) {
      return <div className="loading">Chargement...</div>;
    }

    switch (activeTab) {
      case 'recommendations':
        return (
          <div className="movies-grid">
            {recommendations.length > 0 ? (
              recommendations.map((rec, index) => (
                <div key={rec.movie.movieId} className="recommendation-item">
                  <div className="rank-badge">#{index + 1}</div>
                  <MovieCard
                    movie={rec.movie}
                    score={rec.score}
                    showScore={true}
                    userRating={rec.userRating}
                    watched={rec.watched}
                    onClick={() => handleMovieClick(rec.movie, rec)}
                  />
                  {rec.friendsWatchedCount > 0 && (
                    <div className="recommendation-details">
                      <small>
                        👥 {rec.friendsWatchedCount} ami(s) - Note moy: {rec.friendsAvgRating?.toFixed(1)}
                      </small>
                    </div>
                  )}
                </div>
              ))
            ) : (
              <div className="empty-state">
                <p>Aucune recommandation disponible.</p>
                <p>Commencez par noter quelques films !</p>
              </div>
            )}
          </div>
        );

      
      case 'popular':
        return (
          <div className="movies-grid">
            {popular.map((movie) => (
              <MovieCard
                key={movie.movieId}
                movie={movie}
                onClick={() => handleMovieClick(movie)}
              />
            ))}
          </div>
        );

      default:
        return null;
    }
  };

  return (
    <div className="home-container">
      <div className="home-header">
        <h1>Bonjour, {user.username} ! </h1>
        <p>Découvrez vos recommandations personnalisées</p>
      </div>

      <div className="tabs">
        <button
          className={`tab-btn ${activeTab === 'recommendations' ? 'active' : ''}`}
          onClick={() => setActiveTab('recommendations')}
        >
          <TrendingUp size={20} />
          <span>Pour vous</span>
        </button>
        <button
          className={`tab-btn ${activeTab === 'popular' ? 'active' : ''}`}
          onClick={() => setActiveTab('popular')}
        >
          <Star size={20} />
          <span>Populaires</span>
        </button>
      </div>

      <div className="content-section">
        {renderContent()}
      </div>

      {selectedMovie && (
        <MovieDetailModal
          movie={selectedMovie}
          onClose={handleCloseModal}
          onUpdate={loadData}
        />
      )}
    </div>
  );
};

export default Home;