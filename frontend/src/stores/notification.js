import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { notificationApi } from '../api'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)
  const notifications = ref([])
  const loading = ref(false)
  const pollInterval = ref(null)

  async function fetchUnreadCount() {
    try {
      const response = await notificationApi.unreadCount()
      if (response.code === 200) {
        unreadCount.value = response.data
      }
    } catch (error) {
      console.error('Failed to fetch unread count:', error)
    }
  }

  async function fetchNotifications(params = {}) {
    loading.value = true
    try {
      const response = await notificationApi.list(params)
      if (response.code === 200) {
        notifications.value = response.data?.notifications || []
      }
      return response.data
    } catch (error) {
      console.error('Failed to fetch notifications:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  async function markAsRead(id) {
    try {
      const response = await notificationApi.markRead(id)
      if (response.code === 200) {
        if (unreadCount.value > 0) {
          unreadCount.value--
        }
        const notification = notifications.value.find(n => n.id === id)
        if (notification) {
          notification.isRead = true
        }
      }
      return response
    } catch (error) {
      console.error('Failed to mark as read:', error)
      throw error
    }
  }

  function startPolling(interval = 30000) {
    if (pollInterval.value) {
      stopPolling()
    }
    fetchUnreadCount()
    pollInterval.value = setInterval(() => {
      fetchUnreadCount()
    }, interval)
  }

  function stopPolling() {
    if (pollInterval.value) {
      clearInterval(pollInterval.value)
      pollInterval.value = null
    }
  }

  return {
    unreadCount,
    notifications,
    loading,
    fetchUnreadCount,
    fetchNotifications,
    markAsRead,
    startPolling,
    stopPolling
  }
})
