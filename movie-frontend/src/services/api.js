import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Auth API
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData),
};

// Users API
export const usersAPI = {
  getUser: (userId) => api.get(`/users/${userId}`),
  getFriends: (userId) => api.get(`/users/${userId}/friends`),
  searchUsers: (query, currentUserId) => 
    api.get(`/users/search?q=${query}&currentUserId=${currentUserId}`),
  addFriend: (userId, friendId) => 
    api.post(`/users/${userId}/friends/${friendId}`),
  removeFriend: (userId, friendId) => 
    api.delete(`/users/${userId}/friends/${friendId}`),
  checkFriendship: (userId, friendId) => 
    api.get(`/users/${userId}/friends/${friendId}/status`),
};

// Movies API
export const moviesAPI = {
  getAllMovies: () => api.get('/movies'),
  getMovie: (movieId) => api.get(`/movies/${movieId}`),
  searchMovies: (query) => api.get(`/movies/search?q=${query}`),
  getByGenre: (genre) => api.get(`/movies/genre/${genre}`),
  getByActor: (actor) => api.get(`/movies/actor/${actor}`),
  getByDirector: (director) => api.get(`/movies/director/${director}`),
  getWatchedMovies: (userId) => api.get(`/movies/user/${userId}/watched`),
  getRecommendations: (userId, limit = 20) => 
    api.get(`/movies/user/${userId}/recommendations?limit=${limit}`),
  getPopularMovies: (limit = 20) => 
    api.get(`/movies/popular?limit=${limit}`),
  getFriendsLiked: (userId, limit = 20) => 
    api.get(`/movies/user/${userId}/friends-liked?limit=${limit}`),
  markAsWatched: (movieId, userId, rating) => 
    api.post(`/movies/${movieId}/watch?userId=${userId}&rating=${rating}`),
  likeMovie: (movieId, userId) => 
    api.post(`/movies/${movieId}/like?userId=${userId}`),
  unlikeMovie: (movieId, userId) => 
    api.delete(`/movies/${movieId}/like?userId=${userId}`),
  dislikeMovie: (movieId, userId) => 
    api.post(`/movies/${movieId}/dislike?userId=${userId}`),
  removeDislike: (movieId, userId) => 
    api.delete(`/movies/${movieId}/dislike?userId=${userId}`),
  getMovieStatus: (movieId, userId) => 
    api.get(`/movies/${movieId}/status?userId=${userId}`),
  // ✅ CORRECTION : Influenceurs depuis /recommendations
  getInfluencers: (limit = 20) => 
    api.get(`/recommendations/influencers?limit=${limit}`),
  
  getFriendSuggestions: (userId, limit = 15) => 
    api.get(`/movies/user/${userId}/friend-suggestions?limit=${limit}`),
  
  getGlobalStats: () => 
    api.get('/movies/stats/global'),
};

export default api;