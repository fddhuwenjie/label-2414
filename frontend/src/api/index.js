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

export default api
