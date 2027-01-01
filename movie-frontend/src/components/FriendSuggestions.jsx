import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { moviesAPI, usersAPI } from '../services/api';
import { UserPlus, Users, Film, GitBranch } from 'lucide-react';

const FriendSuggestions = () => {
  const { user } = useAuth();
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadSuggestions();
  }, [user]);

  const loadSuggestions = async () => {
    setLoading(true);
    try {
      const response = await moviesAPI.getFriendSuggestions(user.userId, 15);
      setSuggestions(response.data);
    } catch (error) {
      console.error('Error loading suggestions:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAddFriend = async (friendId) => {
    try {
      await usersAPI.addFriend(user.userId, friendId);
      alert('Demande d\'ami envoyée !');
      loadSuggestions();
    } catch (error) {
      console.error('Error adding friend:', error);
    }
  };

  if (loading) {
    return <div className="loading">Recherche de suggestions...</div>;
  }

  return (
    <div className="suggestions-container">
      <div className="suggestions-header">
        <h1>💡 Suggestions d'Amis</h1>
        <p>Personnes que vous pourriez connaître basé sur votre réseau et vos goûts</p>
      </div>

      {suggestions.length === 0 ? (
        <div className="empty-state">
          <p>Aucune suggestion pour le moment</p>
          <p>Ajoutez plus d'amis et notez plus de films !</p>
        </div>
      ) : (
        <div className="suggestions-grid">
          {suggestions.map((suggestion) => (
            <div key={suggestion.userId} className="suggestion-card">
              <div className="suggestion-avatar">
                {suggestion.username.charAt(0).toUpperCase()}
              </div>

              <h3>{suggestion.username}</h3>
              <p className="suggestion-email">{suggestion.email}</p>

              <div className="compatibility-score">
                <span>Score de compatibilité</span>
                <div className="score-badge">{suggestion.compatibilityScore}</div>
              </div>

              <div className="suggestion-details">
                <div className="detail-item">
                  <Users size={16} />
                  <span>{suggestion.mutualFriends} ami(s) en commun</span>
                </div>

                <div className="detail-item">
                  <Film size={16} />
                  <span>{suggestion.commonLikedMovies} films aimés en commun</span>
                </div>

                <div className="detail-item">
                  <GitBranch size={16} />
                  <span>{suggestion.degreeOfSeparation}° degré de séparation</span>
                </div>
              </div>

              {suggestion.connectionPath && suggestion.connectionPath.length > 0 && (
                <div className="connection-path">
                  <small>Connecté via :</small>
                  <div className="path-chain">
                    {suggestion.connectionPath.map((node, index) => (
                      <React.Fragment key={index}>
                        <span className={node === user.username ? 'you' : ''}>
                          {node}
                        </span>
                        {index < suggestion.connectionPath.length - 1 && (
                          <span className="arrow">→</span>
                        )}
                      </React.Fragment>
                    ))}
                  </div>
                </div>
              )}

              {suggestion.exampleMovies && suggestion.exampleMovies.length > 0 && (
                <div className="common-movies">
                  <small>Films en commun :</small>
                  <div className="movies-tags">
                    {suggestion.exampleMovies.slice(0, 3).map((movie, idx) => (
                      <span key={idx} className="movie-tag">{movie}</span>
                    ))}
                  </div>
                </div>
              )}

              <button 
                onClick={() => handleAddFriend(suggestion.userId)}
                className="btn-add-friend-suggestion"
              >
                <UserPlus size={18} />
                <span>Ajouter en ami</span>
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default FriendSuggestions;