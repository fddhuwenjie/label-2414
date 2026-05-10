<template>
  <div class="page-layout">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <button @click="$router.push('/dashboard')" class="btn btn-ghost btn-back">
            ← 返回
          </button>
          <span class="logo-icon">🏘️</span>
          <h1 class="logo">智能社区服务平台</h1>
        </div>
        <div class="user-info">
          <button class="btn btn-ghost notification-btn" @click="$router.push('/notifications')">
            🔔
            <span v-if="notificationStore.unreadCount > 0" class="notification-badge">
              {{ notificationStore.unreadCount > 99 ? '99+' : notificationStore.unreadCount }}
            </span>
          </button>
          <div class="user-avatar">
            {{ (userStore.user?.realName || userStore.user?.username || '用户').charAt(0) }}
          </div>
          <div class="user-details">
            <span class="user-name">{{ userStore.user?.realName || userStore.user?.username }}</span>
            <span class="user-role">{{ userStore.roleLabel }}</span>
          </div>
          <button @click="userStore.logout()" class="btn btn-outline btn-sm">🚪 退出</button>
        </div>
      </div>
    </header>

    <main class="page-main">
      <div class="page-title-section animate-fade-in-up">
        <h2 class="page-title">🔔 通知中心</h2>
        <p class="page-subtitle">查看您收到的社区公告通知</p>
      </div>

      <div class="filter-bar animate-fade-in-up" style="animation-delay: 0.05s">
        <div class="filter-tabs">
          <button
            :class="['filter-tab', { active: currentFilter === null }]"
            @click="setFilter(null)"
          >全部</button>
          <button
            :class="['filter-tab', { active: currentFilter === false }]"
            @click="setFilter(false)"
          >
            未读
            <span v-if="notificationStore.unreadCount > 0" class="filter-badge">{{ notificationStore.unreadCount }}</span>
          </button>
          <button
            :class="['filter-tab', { active: currentFilter === true }]"
            @click="setFilter(true)"
          >已读</button>
        </div>
        <button
          v-if="notificationStore.unreadCount > 0"
          @click="handleMarkAllAsRead"
          class="btn btn-outline btn-sm"
        >
          ✓ 全部标记已读
        </button>
      </div>

      <div class="notification-list animate-fade-in-up" style="animation-delay: 0.1s">
        <div v-if="notificationStore.loading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="notifications.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p class="empty-text">
            {{ currentFilter === false ? '没有未读通知' : currentFilter === true ? '没有已读通知' : '暂无通知' }}
          </p>
        </div>

        <template v-else>
          <div
            v-for="notification in notifications"
            :key="notification.id"
            :class="['notification-card', { unread: !notification.isRead }]"
            @click="handleNotificationClick(notification)"
          >
            <div class="notification-indicator">
              <span :class="['urgency-dot', `urgency-${(notification.announcementUrgency || 'normal').toLowerCase()}`]"></span>
              <span v-if="!notification.isRead" class="unread-dot"></span>
            </div>
            <div class="notification-content">
              <div class="notification-header">
                <span class="notification-title">{{ notification.announcementTitle }}</span>
                <span :class="['urgency-badge', `badge-${(notification.announcementUrgency || 'normal').toLowerCase()}`]">
                  {{ getUrgencyLabel(notification.announcementUrgency) }}
                </span>
              </div>
              <p class="notification-text">{{ getPreviewText(notification.announcementContent) }}</p>
              <span class="notification-time">{{ formatDate(notification.createdAt) }}</span>
            </div>
            <div class="notification-action">
              <span v-if="!notification.isRead" class="read-hint">点击查看</span>
              <span v-else class="read-status">✓ 已读</span>
            </div>
          </div>
        </template>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../stores/user'
import { useNotificationStore } from '../stores/notification'

const userStore = useUserStore()
const notificationStore = useNotificationStore()

const currentFilter = ref(null)
const notifications = ref([])

async function setFilter(filter) {
  currentFilter.value = filter
  await loadNotifications()
}

async function loadNotifications() {
  const response = await notificationStore.fetchNotifications(currentFilter.value)
  if (response && response.code === 200) {
    notifications.value = response.data
  }
}

async function handleNotificationClick(notification) {
  if (!notification.isRead) {
    await notificationStore.markAsRead(notification.id)
    notification.isRead = true
  }
}

async function handleMarkAllAsRead() {
  await notificationStore.markAllAsRead()
  await loadNotifications()
}

function getUrgencyLabel(urgency) {
  const labels = { NORMAL: '普通', IMPORTANT: '重要', URGENT: '紧急' }
  return labels[urgency] || '普通'
}

function getPreviewText(content) {
  if (!content) return ''
  return content.length > 100 ? content.substring(0, 100) + '...' : content
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadNotifications()
  notificationStore.startPolling()
})

onUnmounted(() => {
  notificationStore.stopPolling()
})
</script>

<style scoped>
.page-layout {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-header {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
}

.header-content {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0.875rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.btn-back {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.btn-back:hover {
  color: var(--primary-color);
}

.logo-icon { font-size: 1.75rem; }

.logo {
  font-size: 1.25rem;
  font-weight: 800;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.notification-btn {
  position: relative;
  font-size: 1.25rem;
  padding: 0.5rem;
}

.notification-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: var(--danger-color);
  color: white;
  font-size: 0.625rem;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 1rem;
}

.user-details { display: flex; flex-direction: column; }
.user-name { font-weight: 600; font-size: 0.9375rem; color: var(--text-primary); }
.user-role { font-size: 0.75rem; color: var(--text-secondary); }
.btn-sm { padding: 0.5rem 1rem; font-size: 0.8125rem; }

.page-main {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.page-title-section { margin-bottom: 1.5rem; }
.page-title { font-size: 1.5rem; font-weight: 800; color: var(--text-primary); margin-bottom: 0.5rem; }
.page-subtitle { color: var(--text-secondary); font-size: 0.9375rem; }

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  gap: 1rem;
}

.filter-tabs {
  display: flex;
  gap: 0.5rem;
}

.filter-tab {
  padding: 0.5rem 1rem;
  border: 2px solid var(--border-color);
  border-radius: var(--radius-lg);
  background: white;
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  gap: 0.375rem;
}

.filter-tab:hover { border-color: var(--primary-light); color: var(--primary-color); }

.filter-tab.active {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: var(--primary-light);
}

.filter-badge {
  background: var(--danger-color);
  color: white;
  font-size: 0.625rem;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
}

.notification-list { display: flex; flex-direction: column; gap: 0.75rem; }

.notification-card {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.25rem;
  background: white;
  border-radius: var(--radius-xl);
  border: 1px solid rgba(226, 232, 240, 0.8);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.notification-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateX(4px);
}

.notification-card.unread {
  background: linear-gradient(135deg, #eff6ff 0%, #f0f9ff 100%);
  border-color: #bfdbfe;
}

.notification-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding-top: 0.25rem;
  flex-shrink: 0;
}

.urgency-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.urgency-normal { background: #22c55e; }
.urgency-important { background: #f59e0b; }
.urgency-urgent { background: #ef4444; }

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--primary-color);
  animation: pulse 2s ease-in-out infinite;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.375rem;
}

.notification-title {
  font-weight: 700;
  font-size: 0.9375rem;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.urgency-badge {
  font-size: 0.6875rem;
  font-weight: 600;
  padding: 0.125rem 0.5rem;
  border-radius: 9999px;
  flex-shrink: 0;
}

.badge-normal { background: #dcfce7; color: #15803d; }
.badge-important { background: #fef3c7; color: #b45309; }
.badge-urgent { background: #fee2e2; color: #b91c1c; }

.notification-text {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 0.375rem;
}

.notification-time {
  font-size: 0.75rem;
  color: #94a3b8;
}

.notification-action {
  flex-shrink: 0;
  padding-top: 0.25rem;
}

.read-hint {
  font-size: 0.75rem;
  color: var(--primary-color);
  font-weight: 600;
}

.read-status {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.loading-state, .empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: var(--text-secondary);
}

.empty-icon { font-size: 3rem; display: block; margin-bottom: 1rem; }
.empty-text { font-size: 0.9375rem; }

.loading-spinner {
  width: 2rem;
  height: 2rem;
  border: 3px solid var(--border-color);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin { to { transform: rotate(360deg); } }
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }

@media (max-width: 768px) {
  .header-content { padding: 0.75rem 1rem; }
  .header-left .logo { display: none; }
  .user-details { display: none; }
  .page-main { padding: 1rem; }
  .filter-bar { flex-direction: column; align-items: stretch; }
  .notification-card { flex-direction: column; gap: 0.75rem; }
  .notification-action { align-self: flex-end; }
}
</style>
