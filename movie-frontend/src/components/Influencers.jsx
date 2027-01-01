import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { moviesAPI, usersAPI } from '../services/api';
import { TrendingUp, Users, Film, UserPlus } from 'lucide-react';

const Influencers = () => {
  const { user } = useAuth();
  const [influencers, setInfluencers] = useState([]);
const [loading, setLoading] = useState(true);
useEffect(() => {
loadInfluencers();
}, []);
const loadInfluencers = async () => {
setLoading(true);
try {
const response = await moviesAPI.getInfluencers(20);
setInfluencers(response.data);
} catch (error) {
console.error('Error loading influencers:', error);
} finally {
setLoading(false);
}
};
const handleAddFriend = async (influencerId) => {
try {
await usersAPI.addFriend(user.userId, influencerId);
alert('Ami ajouté !');
loadInfluencers();
} catch (error) {
console.error('Error adding friend:', error);
}
};
if (loading) {
return <div className="loading">Chargement des influenceurs...</div>;
}
return (
<div className="influencers-container">
<div className="influencers-header">
<h1>🌟 Influenceurs du Réseau</h1>
<p>Découvrez les utilisateurs les plus influents de la communauté</p>
</div>
  <div className="influencers-grid">
    {influencers.map((influencer, index) => (
      <div key={influencer.userId} className="influencer-card">
        <div className="influencer-rank">#{index + 1}</div>
        
        <div className="influencer-header">
          <div className="influencer-avatar">
            {influencer.username.charAt(0).toUpperCase()}
          </div>
          <div className="influencer-info">
            <h3>{influencer.username}</h3>
            <p>{influencer.email}</p>
          </div>
        </div>

        <div className="influencer-stats">
          <div className="stat-item">
            <Users size={20} />
            <span>{influencer.friendsCount} amis</span>
          </div>
          <div className="stat-item">
            <Film size={20} />
            <span>{influencer.likedMovies} films aimés</span>
          </div>
          <div className="stat-item">
            <TrendingUp size={20} />
            <span>{influencer.influencedMovies} recommandations suivies</span>
          </div>
        </div>

        <div className="influence-metrics">
          <div className="metric">
            <span className="metric-label">Taux d'influence</span>
            <div className="progress-bar">
              <div 
                className="progress-fill"
                style={{ width: `${Math.min(influencer.influenceRate, 100)}%` }}
              />
            </div>
            <span className="metric-value">{influencer.influenceRate}%</span>
          </div>

          <div className="metric">
            <span className="metric-label">Score d'influence</span>
            <span className="metric-value score">{influencer.influenceScore}</span>
          </div>

          <div className="metric">
            <span className="metric-label">Diversité des genres</span>
            <span className="metric-value">{influencer.genreDiversity} genres</span>
          </div>
        </div>

        {influencer.influencedUsers && influencer.influencedUsers.length > 0 && (
          <div className="influenced-users">
            <small>A influencé : {influencer.influencedUsers.join(', ')}</small>
          </div>
        )}

        <button 
          onClick={() => handleAddFriend(influencer.userId)}
          className="btn-add-influencer"
        >
          <UserPlus size={18} />
          <span>Suivre</span>
        </button>
      </div>
    ))}
  </div>
</div>
);
};
export default Influencers;