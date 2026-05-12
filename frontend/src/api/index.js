import axios from 'axios'

// 创建 axios 实例
const api = axios.create({
  baseURL: import.meta.env.PROD ? '/api' : '/api',
  timeout: 10000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        // 未授权，跳转登录
        window.location.href = '/login'
      }
      return Promise.reject(data || { message: '请求失败' })
    }
    return Promise.reject({ message: '网络错误，请稍后重试' })
  }
)

// Auth API
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  logout: () => api.post('/auth/logout'),
  check: () => api.get('/auth/check')
}

// User API
export const userApi = {
  getProfile: () => api.get('/user/profile'),
  updateProfile: (data) => api.put('/user/profile', data)
}

// Announcement API
export const announcementApi = {
  publish: (data) => api.post('/announcement/publish', data),
  getList: (params) => api.get('/announcement/list', { params }),
  getMyList: (params) => api.get('/announcement/my', { params }),
  getDetail: (id) => api.get(`/announcement/detail/${id}`),
  getStats: (id) => api.get(`/announcement/stats/${id}`),
  revoke: (id) => api.put(`/announcement/revoke/${id}`),
  delete: (id) => api.delete(`/announcement/delete/${id}`)
}

// Notification API
export const notificationApi = {
  getList: (params) => api.get('/notification/list', { params }),
  getUnreadCount: () => api.get('/notification/unread-count'),
  getDetail: (id) => api.get(`/notification/detail/${id}`),
  markAsRead: (id) => api.put(`/notification/read/${id}`),
  markAllAsRead: () => api.put('/notification/read-all')
}

export default api
