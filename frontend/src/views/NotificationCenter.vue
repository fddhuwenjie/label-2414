<template>
  <div class="notification-center">
    <div class="notification-header">
      <div class="header-left">
        <h2 class="header-title">
          <span class="title-icon">🔔</span>
          通知中心
        </h2>
      </div>
      <div class="header-right">
        <div class="filter-tabs">
          <button 
            class="filter-tab" 
            :class="{ active: currentFilter === null }"
            @click="setFilter(null)"
          >
            全部
          </button>
          <button 
            class="filter-tab" 
            :class="{ active: currentFilter === false }"
            @click="setFilter(false)"
          >
            未读
          </button>
          <button 
            class="filter-tab" 
            :class="{ active: currentFilter === true }"
            @click="setFilter(true)"
          >
            已读
          </button>
        </div>
      </div>
    </div>

    <div class="notification-list">
      <div v-if="loading" class="loading-state">
        <span class="loading-icon">⏳</span>
        <span>加载中...</span>
      </div>
      
      <div v-else-if="notifications.length === 0" class="empty-state">
        <span class="empty-icon">📭</span>
        <span class="empty-text">暂无通知</span>
      </div>
      
      <TransitionGroup name="notification" tag="div" class="notification-items">
        <div 
          v-for="notification in notifications" 
          :key="notification.id"
          class="notification-item"
          :class="{ 
            unread: !notification.isRead,
            urgent: notification.announcementUrgency === 'URGENT' || notification.announcementUrgency === 'HIGH'
          }"
          @click="handleNotificationClick(notification)"
        >
          <div class="notification-left">
            <div class="urgency-badge" :class="getUrgencyClass(notification.announcementUrgency)">
              {{ getUrgencyLabel(notification.announcementUrgency) }}
            </div>
          </div>
          <div class="notification-content">
            <div class="notification-title-row">
              <h3 class="notification-title">{{ notification.announcementTitle }}</h3>
              <span v-if="!notification.isRead" class="unread-dot"></span>
            </div>
            <p class="notification-preview">{{ truncateContent(notification.announcementContent) }}</p>
            <span class="notification-time">{{ formatTime(notification.announcementCreatedAt) }}</span>
          </div>
        </div>
      </TransitionGroup>
    </div>

    <Transition name="modal">
      <div v-if="selectedNotification" class="notification-modal" @click.self="closeModal">
        <div class="modal-content">
          <div class="modal-header">
            <div class="modal-urgency" :class="getUrgencyClass(selectedNotification.announcementUrgency)">
              {{ getUrgencyLabel(selectedNotification.announcementUrgency) }}
            </div>
            <button class="modal-close" @click="closeModal">✕</button>
          </div>
          <h2 class="modal-title">{{ selectedNotification.announcementTitle }}</h2>
          <div class="modal-meta">
            <span>发布时间：{{ formatTime(selectedNotification.announcementCreatedAt) }}</span>
          </div>
          <div class="modal-body">
            <p>{{ selectedNotification.announcementContent }}</p>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useNotificationStore } from '../stores/notification'

const notificationStore = useNotificationStore()

const currentFilter = ref(null)
const selectedNotification = ref(null)

const notifications = ref([])
const loading = ref(false)

async function loadNotifications() {
  loading.value = true
  try {
    const data = await notificationStore.fetchNotifications({
      isRead: currentFilter.value === null ? undefined : currentFilter.value
    })
    notifications.value = data?.notifications || []
  } finally {
    loading.value = false
  }
}

function setFilter(filter) {
  currentFilter.value = filter
  loadNotifications()
}

async function handleNotificationClick(notification) {
  selectedNotification.value = notification
  if (!notification.isRead) {
    await notificationStore.markAsRead(notification.id)
  }
}

function closeModal() {
  selectedNotification.value = null
}

function truncateContent(content) {
  if (!content) return ''
  return content.length > 100 ? content.substring(0, 100) + '...' : content
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

function getUrgencyClass(urgency) {
  const classes = {
    'URGENT': 'urgency-urgent',
    'HIGH': 'urgency-high',
    'MEDIUM': 'urgency-medium',
    'LOW': 'urgency-low'
  }
  return classes[urgency] || 'urgency-medium'
}

function getUrgencyLabel(urgency) {
  const labels = {
    'URGENT': '紧急',
    'HIGH': '高',
    'MEDIUM': '中',
    'LOW': '低'
  }
  return labels[urgency] || '中'
}

onMounted(() => {
  loadNotifications()
  notificationStore.startPolling(30000)
})

onUnmounted(() => {
  notificationStore.stopPolling()
})
</script>

<style scoped>
.notification-center {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.notification-header {
  background: white;
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
  padding: 1.5rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0;
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
}

.title-icon {
  font-size: 1.75rem;
}

.filter-tabs {
  display: flex;
  gap: 0.5rem;
  background: var(--background-color);
  padding: 0.25rem;
  border-radius: var(--radius-lg);
}

.filter-tab {
  padding: 0.5rem 1rem;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  font-size: 0.875rem;
  font-weight: 500;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.filter-tab:hover {
  background: rgba(99, 102, 241, 0.1);
}

.filter-tab.active {
  background: var(--primary-color);
  color: white;
}

.notification-list {
  max-width: 800px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  color: var(--text-secondary);
  gap: 1rem;
}

.loading-icon,
.empty-icon {
  font-size: 3rem;
}

.empty-text {
  font-size: 1rem;
}

.notification-items {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.notification-item {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.25rem;
  display: flex;
  gap: 1rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 2px solid transparent;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.notification-item:hover {
  transform: translateX(4px);
  border-color: var(--primary-light);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.15);
}

.notification-item.unread {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-color: #bae6fd;
}

.notification-item.urgent.unread {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-color: #fca5a5;
}

.notification-left {
  flex-shrink: 0;
}

.urgency-badge {
  padding: 0.25rem 0.75rem;
  border-radius: var(--radius-full);
  font-size: 0.75rem;
  font-weight: 600;
}

.urgency-urgent {
  background: #fee2e2;
  color: #dc2626;
}

.urgency-high {
  background: #fed7aa;
  color: #ea580c;
}

.urgency-medium {
  background: #bfdbfe;
  color: #2563eb;
}

.urgency-low {
  background: #d1fae5;
  color: #059669;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.25rem;
}

.notification-title {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: #ef4444;
  border-radius: 50%;
  flex-shrink: 0;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.notification-preview {
  margin: 0 0 0.5rem 0;
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.notification-time {
  font-size: 0.75rem;
  color: var(--text-secondary);
  opacity: 0.7;
}

.notification-enter-active,
.notification-leave-active {
  transition: all 0.3s ease;
}

.notification-enter-from,
.notification-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.modal-enter-active,
.modal-leave-active {
  transition: all 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .modal-content,
.modal-leave-to .modal-content {
  transform: scale(0.9);
}

.notification-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.modal-content {
  background: white;
  border-radius: var(--radius-2xl);
  max-width: 600px;
  width: 100%;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
}

.modal-urgency {
  padding: 0.375rem 1rem;
  border-radius: var(--radius-full);
  font-size: 0.875rem;
  font-weight: 600;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 0.5rem;
  line-height: 1;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.modal-close:hover {
  background: var(--background-color);
  color: var(--text-primary);
}

.modal-title {
  margin: 0;
  padding: 1.5rem 1.5rem 0.5rem;
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
}

.modal-meta {
  padding: 0 1.5rem 1rem;
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.modal-body {
  padding: 0 1.5rem 2rem;
}

.modal-body p {
  margin: 0;
  font-size: 1rem;
  line-height: 1.8;
  color: var(--text-primary);
  white-space: pre-wrap;
}

@media (max-width: 768px) {
  .notification-header {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .notification-list {
    padding: 1rem;
    margin: 1rem auto;
  }
  
  .notification-item {
    padding: 1rem;
  }
}
</style>
