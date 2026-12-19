import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api'
})

export const FILE_BASE_URL = 'http://localhost:8080'

// Items
export const getItems = () => api.get('/items')
export const createItem = (data) => api.post('/items', data)
export const getSellerItems = (sellerId) => api.get(`/items/seller/${sellerId}`)
export const unpublishItem = (itemId, userId) => api.patch(`/items/${itemId}/unpublish?userId=${userId}`)

// Categories & Auth
export const getCategories = () => api.get('/categories')
export const loginUser = (data) => api.post('/auth/login', data)
export const registerUser = (data) => api.post('/auth/register', data)

// Files
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return api.post('/files/upload', formData)
}

// Orders
export const placeOrder = (data) => api.post('/orders', data)
export const getBuyerOrders = (buyerId) => api.get(`/orders/buyer/${buyerId}`)
export const getSellerOrders = (sellerId) => api.get(`/orders/seller/${sellerId}`)
export const updateOrderStatus = (orderId, data) => api.patch(`/orders/${orderId}/status`, data)

// Admin
export const getPendingItems = (adminId) => api.get(`/admin/items/pending?adminId=${adminId}`)
export const reviewItem = (itemId, data) => api.patch(`/admin/items/${itemId}/review`, data)

// Favorites
export const getFavoriteIds = (userId) => api.get(`/favorites/user/${userId}/ids`)
export const getUserFavorites = (userId) => api.get(`/favorites/user/${userId}`)
export const toggleFavorite = (data) => api.post('/favorites/toggle', data)

// Comments
export const getComments = (itemId) => api.get(`/comments/item/${itemId}`)
export const addComment = (data) => api.post('/comments', data)

export default api