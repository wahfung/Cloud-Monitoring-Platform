import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
        ElMessage.error('登录已过期，请重新登录')
      } else if (status === 403) {
        ElMessage.error('没有访问权限')
      } else {
        ElMessage.error(data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (data) => api.post('/auth/login', data),
  getCurrentUser: () => api.get('/auth/me')
}

export const dashboardApi = {
  getStats: () => api.get('/dashboard/stats'),
  getRecentAlerts: () => api.get('/dashboard/alerts/recent')
}

export const hostApi = {
  getAll: () => api.get('/hosts'),
  getById: (id) => api.get(`/hosts/${id}`),
  getByInstanceId: (instanceId) => api.get(`/hosts/instance/${instanceId}`),
  getByStatus: (status) => api.get(`/hosts/status/${status}`),
  getMetrics: (instanceId, hours = 24) => api.get(`/hosts/${instanceId}/metrics`, { params: { hours } }),
  create: (data) => api.post('/hosts', data),
  update: (id, data) => api.put(`/hosts/${id}`, data),
  delete: (id) => api.delete(`/hosts/${id}`)
}

export const databaseApi = {
  getAll: () => api.get('/databases'),
  getById: (id) => api.get(`/databases/${id}`),
  getByInstanceId: (instanceId) => api.get(`/databases/instance/${instanceId}`),
  getByStatus: (status) => api.get(`/databases/status/${status}`),
  getMetrics: (instanceId, hours = 24) => api.get(`/databases/${instanceId}/metrics`, { params: { hours } }),
  create: (data) => api.post('/databases', data),
  update: (id, data) => api.put(`/databases/${id}`, data),
  delete: (id) => api.delete(`/databases/${id}`)
}

export const alertApi = {
  getAll: () => api.get('/alerts'),
  getActive: (page = 0, size = 20) => api.get('/alerts/active', { params: { page, size } }),
  getById: (id) => api.get(`/alerts/${id}`),
  resolve: (id) => api.post(`/alerts/${id}/resolve`)
}

export default api
