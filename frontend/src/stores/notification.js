import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { notificationApi } from '../api'
import { useUserStore } from './user'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)
  const notifications = ref([])
  const loading = ref(false)
  let pollTimer = null

  const hasUnread = computed(() => unreadCount.value > 0)

  async function fetchUnreadCount() {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) return
    try {
      const response = await notificationApi.unreadCount()
      if (response.code === 200) {
        unreadCount.value = response.data.unreadCount
      }
    } catch (error) {
      console.error('Failed to fetch unread count:', error)
    }
  }

  async function fetchNotifications(isRead = null) {
    loading.value = true
    try {
      const params = {}
      if (isRead !== null) {
        params.isRead = isRead
      }
      const response = await notificationApi.list(params)
      if (response.code === 200) {
        notifications.value = response.data
      }
      return response
    } catch (error) {
      console.error('Failed to fetch notifications:', error)
      return { code: 500, message: '获取通知列表失败' }
    } finally {
      loading.value = false
    }
  }

  async function markAsRead(notificationId) {
    try {
      const response = await notificationApi.markAsRead(notificationId)
      if (response.code === 200) {
        const notification = notifications.value.find(n => n.id === notificationId)
        if (notification) {
          notification.isRead = true
        }
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
      return response
    } catch (error) {
      console.error('Failed to mark as read:', error)
      return { code: 500, message: '标记已读失败' }
    }
  }

  async function markAllAsRead() {
    try {
      const response = await notificationApi.markAllAsRead()
      if (response.code === 200) {
        notifications.value.forEach(n => { n.isRead = true })
        unreadCount.value = 0
      }
      return response
    } catch (error) {
      console.error('Failed to mark all as read:', error)
      return { code: 500, message: '全部标记已读失败' }
    }
  }

  function startPolling() {
    stopPolling()
    fetchUnreadCount()
    pollTimer = setInterval(fetchUnreadCount, 30000)
  }

  function stopPolling() {
    if (pollTimer) {
      clearInterval(pollTimer)
      pollTimer = null
    }
  }

  return {
    unreadCount,
    notifications,
    loading,
    hasUnread,
    fetchUnreadCount,
    fetchNotifications,
    markAsRead,
    markAllAsRead,
    startPolling,
    stopPolling
  }
})
