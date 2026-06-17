import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '',
  timeout: 10000
})

// 请求拦截器 - 添加 Token
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 - 统一错误处理
request.interceptors.response.use(
  response => {
    const data = response.data
    if (data.code !== 200) {
      ElMessage.error(data.message || '操作失败')
      return Promise.reject(new Error(data.message))
    }
    return data
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
      return Promise.reject(error)
    }
    ElMessage.error(error.response?.data?.message || '网络错误')
    return Promise.reject(error)
  }
)

// ==================== 认证 API ====================
export function login(data) {
  return request.post('/api/auth/login', data)
}

export function register(data) {
  return request.post('/api/auth/register', data)
}

// ==================== 报修单 API ====================
export function getMyOrders() {
  return request.get('/api/repair-orders/my')
}

export function getOrderDetail(id) {
  return request.get(`/api/repair-orders/${id}`)
}

export function createOrder(data) {
  return request.post('/api/repair-orders', data)
}

export function cancelOrder(id) {
  return request.put(`/api/repair-orders/${id}/cancel`)
}

export function rateOrder(id, data) {
  return request.post(`/api/repair-orders/${id}/rate`, data)
}

export function getTasks() {
  return request.get('/api/repair-orders/tasks')
}

export function acceptOrder(id) {
  return request.put(`/api/repair-orders/${id}/accept`)
}

export function completeOrder(id, data) {
  return request.put(`/api/repair-orders/${id}/complete`, data || {})
}

// ==================== 管理员 API ====================
export function getAllOrders() {
  return request.get('/api/admin/orders')
}

export function assignOrder(id, data) {
  return request.put(`/api/admin/orders/${id}/assign`, data)
}

export function getAllUsers() {
  return request.get('/api/admin/users')
}

export function updateUser(id, data) {
  return request.put(`/api/admin/users/${id}`, data)
}

export function getStats() {
  return request.get('/api/admin/stats')
}

export function getRepairers() {
  return request.get('/api/admin/repairers')
}

export default request
