
import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api'
})

export const FILE_BASE_URL = 'http://localhost:8080'

export const getItems = () => api.get('/items')
export const createItem = (data) => api.post('/items', data)
export const getCategories = () => api.get('/categories')
export const loginUser = (data) => api.post('/auth/login', data)
export const registerUser = (data) => api.post('/auth/register', data)
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return api.post('/files/upload', formData)
}
export const placeOrder = (data) => api.post('/orders', data)
export const getBuyerOrders = (buyerId) => api.get(`/orders/buyer/${buyerId}`)
export const getSellerOrders = (sellerId) => api.get(`/orders/seller/${sellerId}`)
export const updateOrderStatus = (orderId, data) => api.patch(`/orders/${orderId}/status`, data)
export const getPendingItems = (adminId) => api.get(`/admin/items/pending?adminId=${adminId}`)
export const reviewItem = (itemId, data) => api.patch(`/admin/items/${itemId}/review`, data)

export default api