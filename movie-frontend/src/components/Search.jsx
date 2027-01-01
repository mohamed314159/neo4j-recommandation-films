import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { moviesAPI } from '../services/api';
import MovieCard from './MovieCard';
import MovieDetailModal from './MovieDetailModal';
import { Search as SearchIcon, Filter } from 'lucide-react';

const Search = () => {
  const { user } = useAuth();
  const [searchQuery, setSearchQuery] = useState('');
  const [searchType, setSearchType] = useState('title');
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);
  const [selectedMovie, setSelectedMovie] = useState(null);

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!searchQuery.trim()) return;

    setLoading(true);
    setHasSearched(true);

    try {
      let response;
      switch (searchType) {
        case 'title':
          response = await moviesAPI.searchMovies(searchQuery);
          break;
        case 'genre':
          response = await moviesAPI.getByGenre(searchQuery);
          break;
        case 'actor':
          response = await moviesAPI.getByActor(searchQuery);
          break;
        case 'director':
          response = await moviesAPI.getByDirector(searchQuery);
          break;
        default:
          response = await moviesAPI.searchMovies(searchQuery);
      }
      setResults(response.data);
    } catch (error) {
      console.error('Error searching:', error);
      setResults([]);
    } finally {
      setLoading(false);
    }
  };

  const handleMovieClick = (movie) => {
    setSelectedMovie(movie);
  };

  const handleCloseModal = () => {
    setSelectedMovie(null);
    // Optionnel: recharger les résultats si nécessaire
  };

  return (
    <div className="search-container">
      <div className="search-header">
        <h1>🔍 Rechercher des films</h1>
        <p>Trouvez vos films préférés par titre, genre, acteur ou réalisateur</p>
      </div>

      <form onSubmit={handleSearch} className="search-form">
        <div className="search-input-group">
          <SearchIcon size={20} className="search-icon" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder={`Rechercher par ${searchType === 'title' ? 'titre' : searchType}...`}
            className="search-input"
          />
          <button type="submit" className="search-btn" disabled={loading}>
            {loading ? 'Recherche...' : 'Rechercher'}
          </button>
        </div>

        <div className="search-filters">
          <Filter size={18} />
          <span>Rechercher par :</span>
          <div className="filter-buttons">
            <button
              type="button"
              className={`filter-btn ${searchType === 'title' ? 'active' : ''}`}
              onClick={() => setSearchType('title')}
            >
              Titre
            </button>
            <button
              type="button"
              className={`filter-btn ${searchType === 'genre' ? 'active' : ''}`}
              onClick={() => setSearchType('genre')}
            >
              Genre
            </button>
            <button
              type="button"
              className={`filter-btn ${searchType === 'actor' ? 'active' : ''}`}
              onClick={() => setSearchType('actor')}
            >
              Acteur
            </button>
            <button
              type="button"
              className={`filter-btn ${searchType === 'director' ? 'active' : ''}`}
              onClick={() => setSearchType('director')}
            >
              Réalisateur
            </button>
          </div>
        </div>
      </form>

      <div className="search-results">
        {loading && <div className="loading">Recherche en cours...</div>}

        {!loading && hasSearched && results.length === 0 && (
          <div className="empty-state">
            <p>Aucun résultat trouvé pour "{searchQuery}"</p>
            <p>Essayez avec d'autres mots-clés</p>
          </div>
        )}

        {!loading && results.length > 0 && (
          <>
            <h2 className="results-count">
              {results.length} résultat{results.length > 1 ? 's' : ''} trouvé{results.length > 1 ? 's' : ''}
            </h2>
            <div className="movies-grid">
              {results.map((movie) => (
                <MovieCard 
                  key={movie.movieId} 
                  movie={movie} 
                  onClick={() => handleMovieClick(movie)}
                />
              ))}
            </div>
          </>
        )}
      </div>

      {selectedMovie && (
        <MovieDetailModal
          movie={selectedMovie}
          onClose={handleCloseModal}
        />
      )}
    </div>
  );
};

export default Search;