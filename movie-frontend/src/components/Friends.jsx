import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { usersAPI } from '../services/api';
import { UserPlus, UserMinus, Search as SearchIcon, Users as UsersIcon } from 'lucide-react';

const Friends = () => {
  const { user } = useAuth();
  const [friends, setFriends] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('friends');

  useEffect(() => {
    loadFriends();
  }, [user]);

  const loadFriends = async () => {
    try {
      const response = await usersAPI.getFriends(user.userId);
      setFriends(response.data);
    } catch (error) {
      console.error('Error loading friends:', error);
    }
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!searchQuery.trim()) return;

    setLoading(true);
    try {
      const response = await usersAPI.searchUsers(searchQuery, user.userId);
      setSearchResults(response.data);
    } catch (error) {
      console.error('Error searching users:', error);
      setSearchResults([]);
    } finally {
      setLoading(false);
    }
  };

  const handleAddFriend = async (friendId) => {
    try {
      await usersAPI.addFriend(user.userId, friendId);
      loadFriends();
      // Retirer de la recherche
      setSearchResults(searchResults.filter(u => u.userId !== friendId));
    } catch (error) {
      console.error('Error adding friend:', error);
      alert('Erreur lors de l\'ajout de l\'ami');
    }
  };

  const handleRemoveFriend = async (friendId) => {
    if (!window.confirm('Êtes-vous sûr de vouloir retirer cet ami ?')) return;

    try {
      await usersAPI.removeFriend(user.userId, friendId);
      loadFriends();
    } catch (error) {
      console.error('Error removing friend:', error);
      alert('Erreur lors de la suppression de l\'ami');
    }
  };

  return (
    <div className="friends-container">
      <div className="friends-header">
        <h1>👥 Mes Amis</h1>
        <p>Gérez votre réseau d'amis et découvrez de nouveaux utilisateurs</p>
      </div>

      <div className="tabs">
        <button
          className={`tab-btn ${activeTab === 'friends' ? 'active' : ''}`}
          onClick={() => setActiveTab('friends')}
        >
          <UsersIcon size={20} />
          <span>Mes amis ({friends.length})</span>
        </button>
        <button
          className={`tab-btn ${activeTab === 'search' ? 'active' : ''}`}
          onClick={() => setActiveTab('search')}
        >
          <SearchIcon size={20} />
          <span>Rechercher</span>
        </button>
      </div>

      {activeTab === 'search' && (
        <div className="search-section">
          <form onSubmit={handleSearch} className="search-form">
            <div className="search-input-group">
              <SearchIcon size={20} className="search-icon" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Rechercher un utilisateur..."
                className="search-input"
              />
              <button type="submit" className="search-btn" disabled={loading}>
                {loading ? 'Recherche...' : 'Rechercher'}
              </button>
            </div>
          </form>

          {searchResults.length > 0 && (
            <div className="users-list">
              <h3>Résultats de recherche</h3>
              {searchResults.map((searchUser) => (
                <div key={searchUser.userId} className="user-card">
                  <div className="user-info">
                    <div className="user-avatar">
                      {searchUser.username.charAt(0).toUpperCase()}
                    </div>
                    <div>
                      <h4>{searchUser.username}</h4>
                      <p>{searchUser.email}</p>
                    </div>
                  </div>
                  <button
                    onClick={() => handleAddFriend(searchUser.userId)}
                    className="btn-add-friend"
                  >
                    <UserPlus size={20} />
                    <span>Ajouter</span>
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === 'friends' && (
        <div className="friends-list">
          {friends.length === 0 ? (
            <div className="empty-state">
              <UsersIcon size={64} />
              <p>Vous n'avez pas encore d'amis</p>
              <p>Utilisez la recherche pour en ajouter !</p>
            </div>
          ) : (
            <div className="users-list">
              {friends.map((friend) => (
                <div key={friend.userId} className="user-card">
                  <div className="user-info">
                    <div className="user-avatar">
                      {friend.username.charAt(0).toUpperCase()}
                    </div>
                    <div>
                      <h4>{friend.username}</h4>
                      <p>{friend.email}</p>
                      <small>Membre depuis {new Date(friend.createdAt).toLocaleDateString()}</small>
                    </div>
                  </div>
                  <button
                    onClick={() => handleRemoveFriend(friend.userId)}
                    className="btn-remove-friend"
                  >
                    <UserMinus size={20} />
                    <span>Retirer</span>
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default Friends;