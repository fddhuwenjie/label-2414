import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { notificationApi } from '../api'
import { useUserStore } from './user'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)
  const pollingInterval = ref(null)
  const isPolling = ref(false)

  const hasUnread = computed(() => unreadCount.value > 0)
  const displayCount = computed(() => unreadCount.value > 99 ? '99+' : unreadCount.value)

  async function fetchUnreadCount() {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) {
      unreadCount.value = 0
      return
    }

    try {
      const response = await notificationApi.getUnreadCount()
      if (response.code === 200) {
        unreadCount.value = response.data.unreadCount || 0
      }
    } catch (error) {
      console.error('Failed to fetch unread count:', error)
    }
  }

  function startPolling(interval = 30000) {
    if (isPolling.value) {
      return
    }

    fetchUnreadCount()
    isPolling.value = true
    pollingInterval.value = setInterval(() => {
      fetchUnreadCount()
    }, interval)
  }

  function stopPolling() {
    if (pollingInterval.value) {
      clearInterval(pollingInterval.value)
      pollingInterval.value = null
    }
    isPolling.value = false
  }

  function decrementCount(count = 1) {
    unreadCount.value = Math.max(0, unreadCount.value - count)
  }

  function resetCount() {
    unreadCount.value = 0
  }

  return {
    unreadCount,
    hasUnread,
    displayCount,
    isPolling,
    fetchUnreadCount,
    startPolling,
    stopPolling,
    decrementCount,
    resetCount
  }
})
