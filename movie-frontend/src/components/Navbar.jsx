import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Home, Search, Users, History, LogOut, Film, TrendingUp, UserPlus } from 'lucide-react';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">
          <Film size={32} />
          <span>MovieRec</span>
        </Link>

        <div className="navbar-links">
          <Link to="/" className="nav-link">
            <Home size={20} />
            <span>Accueil</span>
          </Link>
          <Link to="/search" className="nav-link">
            <Search size={20} />
            <span>Rechercher</span>
          </Link>
          <Link to="/friends" className="nav-link">
            <Users size={20} />
            <span>Amis</span>
          </Link>
          <Link to="/history" className="nav-link">
            <History size={20} />
            <span>Historique</span>
          </Link>
          <Link to="/influencers" className="nav-link">
            <TrendingUp size={20} />
            <span>Influenceurs</span>
          </Link>
          <Link to="/friend-suggestions" className="nav-link">
            <UserPlus size={20} />
            <span>Suggestions</span>
          </Link>
        </div>

        <div className="navbar-user">
          <span className="user-name">👤 {user?.username}</span>
          <button onClick={handleLogout} className="logout-btn">
            <LogOut size={20} />
          </button>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;