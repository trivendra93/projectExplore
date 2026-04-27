import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8081/api',
    headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token to every request
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

// On 401, clear auth and redirect to login
api.interceptors.response.use(
    (res) => res,
    (err) => {
        if (err.response?.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = '/login';
        }
        return Promise.reject(err);
    }
);

// ── Auth ─────────────────────────────────────────────────────
export const authAPI = {
    register: (data) => api.post('/auth/register', data),
    login: (data) => api.post('/auth/login', data),
};

// ── Destinations ─────────────────────────────────────────────
export const destinationAPI = {
    getAll: () => api.get('/destinations'),
    getById: (id) => api.get(`/destinations/${id}`),
    getTrending: () => api.get('/destinations/trending'),
    getTopRated: () => api.get('/destinations/top-rated'),
    search: (q) => api.get('/destinations/search', { params: { q } }),
    filter: (params) => api.get('/destinations/filter', { params }),
};

// ── Recommendations ───────────────────────────────────────────
export const recommendationAPI = {
    getPersonalised: () => api.get('/recommendations'),
    getTrending: () => api.get('/recommendations/trending'),
    getByBudget: (range) => api.get('/recommendations/budget', { params: { range } }),
};

// ── Bookings ─────────────────────────────────────────────────
export const bookingAPI = {
    create: (data) => api.post('/bookings', data),
    getMyTrips: () => api.get('/bookings/my'),
    getById: (id) => api.get(`/bookings/${id}`),
    cancel: (id) => api.put(`/bookings/${id}/cancel`),
};

// ── Itinerary ─────────────────────────────────────────────────
export const itineraryAPI = {
    get: (bookingId) => api.get(`/itinerary/${bookingId}`),
    generate: (bookingId) => api.post(`/itinerary/${bookingId}/generate`),
};

// ── Reviews ───────────────────────────────────────────────────
export const reviewAPI = {
    add: (data) => api.post('/reviews', data),
    getByDest: (id) => api.get(`/reviews/destination/${id}`),
    getMy: () => api.get('/reviews/my'),
    delete: (id) => api.delete(`/reviews/${id}`),
};

// ── Wishlist ──────────────────────────────────────────────────
export const wishlistAPI = {
    get: () => api.get('/wishlist'),
    add: (id) => api.post(`/wishlist/${id}`),
    remove: (id) => api.delete(`/wishlist/${id}`),
    check: (id) => api.get(`/wishlist/check/${id}`),
};

// ── Chat ──────────────────────────────────────────────────────
export const chatAPI = {
    sendMessage: (data) => api.post('/chat/message', data),
    getHistory: () => api.get('/chat/history'),
};

// ── User Profile ──────────────────────────────────────────────
export const userAPI = {
    getMe: () => api.get('/users/me'),
    updateMe: (data) => api.put('/users/me', data),
    changePassword: (data) => api.put('/users/me/password', data),
};

export default api;