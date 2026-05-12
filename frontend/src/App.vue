<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted, watch, onUnmounted } from 'vue'
import { useUserStore } from './stores/user'
import { useNotificationStore } from './stores/notification'

const userStore = useUserStore()
const notificationStore = useNotificationStore()

onMounted(() => {
  userStore.checkAuth()
})

watch(() => userStore.isLoggedIn, (isLoggedIn) => {
  if (isLoggedIn) {
    notificationStore.startPolling(30000)
  } else {
    notificationStore.stopPolling()
  }
}, { immediate: true })

onUnmounted(() => {
  notificationStore.stopPolling()
})
</script>
