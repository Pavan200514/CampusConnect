
import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Attach JWT automatically to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('campusconnect_token');

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

// Handle expired or invalid authentication
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('campusconnect_token');
      localStorage.removeItem('campusconnect_user');

      window.location.href = '/login';
    }

    return Promise.reject(error);
  }
);

export default api;
