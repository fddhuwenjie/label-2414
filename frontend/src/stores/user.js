import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api'
import router from '../router'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const loading = ref(false)

  const isLoggedIn = computed(() => !!user.value)
  const userRole = computed(() => user.value?.role || null)
  const roleLabel = computed(() => {
    const labels = {
      RESIDENT: '居民',
      ADMIN: '物业管理员',
      PROVIDER: '服务商'
    }
    return labels[user.value?.role] || ''
  })

  async function login(credentials) {
    loading.value = true
    try {
      const response = await authApi.login(credentials)
      if (response.code === 200) {
        // 更新用户状态
        user.value = response.data
        // 持久化用户信息到 localStorage
        localStorage.setItem('user', JSON.stringify(response.data))
        router.push('/dashboard')
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error) {
      return { success: false, message: error.message || '登录失败' }
    } finally {
      loading.value = false
    }
  }

  async function register(userData) {
    loading.value = true
    try {
      const response = await authApi.register(userData)
      if (response.code === 200) {
        return { success: true, message: '注册成功' }
      }
      return { success: false, message: response.message }
    } catch (error) {
      return { success: false, message: error.message || '注册失败' }
    } finally {
      loading.value = false
    }
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      user.value = null
      // 清除持久化的用户信息
      localStorage.removeItem('user')
      router.push('/login')
    }
  }

  async function checkAuth() {
    try {
      const response = await authApi.check()
      if (response.code === 200) {
        user.value = response.data
        // 同步更新 localStorage
        localStorage.setItem('user', JSON.stringify(response.data))
      } else {
        user.value = null
        localStorage.removeItem('user')
      }
    } catch (error) {
      user.value = null
      localStorage.removeItem('user')
    }
  }

  // 初始化时从 localStorage 恢复用户状态
  function initFromStorage() {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      try {
        user.value = JSON.parse(storedUser)
      } catch (e) {
        localStorage.removeItem('user')
      }
    }
  }

  // 立即执行初始化
  initFromStorage()

  return {
    user,
    loading,
    isLoggedIn,
    userRole,
    roleLabel,
    login,
    register,
    logout,
    checkAuth
  }
})
