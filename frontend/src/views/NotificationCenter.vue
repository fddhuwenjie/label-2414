<template>
  <div class="notification-center">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <button @click="goBack" class="btn btn-outline btn-sm">
            ← 返回
          </button>
          <h1 class="page-title">通知中心</h1>
        </div>
        <button 
          v-if="notificationStore.hasUnread" 
          @click="handleMarkAllAsRead" 
          class="btn btn-primary btn-sm"
        >
          全部已读
        </button>
      </div>
    </header>

    <main class="page-main">
      <div class="filter-tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.value"
          @click="currentFilter = tab.value"
          :class="['tab-btn', { active: currentFilter === tab.value }]"
        >
          {{ tab.label }}
          <span v-if="tab.value !== 'all' && getTabCount(tab.value) > 0" class="tab-count">
            {{ getTabCount(tab.value) }}
          </span>
        </button>
      </div>

      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="notifications.length === 0" class="empty-state">
        <span class="empty-icon">📭</span>
        <p class="empty-text">暂无通知</p>
      </div>

      <div v-else class="notification-list">
        <div 
          v-for="notification in notifications" 
          :key="notification.id"
          :class="['notification-item', { unread: !notification.isRead }]"
          @click="handleViewDetail(notification)"
        >
          <div class="notification-priority">
            <span :class="['priority-badge', getPriorityClass(notification.announcementPriority)]">
              {{ getPriorityLabel(notification.announcementPriority) }}
            </span>
          </div>
          <div class="notification-content">
            <div class="notification-header">
              <h3 class="notification-title">
                <span v-if="!notification.isRead" class="unread-dot"></span>
                {{ notification.announcementTitle }}
              </h3>
              <span class="notification-time">{{ formatTime(notification.announcementPublishTime) }}</span>
            </div>
            <p class="notification-preview">{{ truncateText(notification.announcementContent, 100) }}</p>
            <div class="notification-footer">
              <span class="publisher">发布者：{{ notification.publisherName }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="hasMore && !loading" class="load-more">
        <button @click="loadMore" class="btn btn-outline">加载更多</button>
      </div>
    </main>

    <div v-if="showDetailModal" class="modal-overlay" @click.self="closeDetail">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ currentDetail?.announcementTitle }}</h2>
          <button @click="closeDetail" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-meta">
            <span :class="['priority-badge', getPriorityClass(currentDetail?.announcementPriority)]">
              {{ getPriorityLabel(currentDetail?.announcementPriority) }}
            </span>
            <span class="meta-publisher">发布者：{{ currentDetail?.publisherName }}</span>
            <span class="meta-time">{{ formatTime(currentDetail?.announcementPublishTime) }}</span>
          </div>
          <div class="detail-content">
            {{ currentDetail?.announcementContent }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { notificationApi } from '../api'
import { useNotificationStore } from '../stores/notification'

const router = useRouter()
const notificationStore = useNotificationStore()

const tabs = [
  { label: '全部', value: 'all' },
  { label: '未读', value: 'unread' },
  { label: '已读', value: 'read' }
]

const currentFilter = ref('all')
const notifications = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 20
const total = ref(0)
const hasMore = computed(() => notifications.value.length < total.value)

const showDetailModal = ref(false)
const currentDetail = ref(null)

function getTabCount(tab) {
  if (tab === 'unread') return notificationStore.unreadCount
  return total.value
}

function getPriorityClass(priority) {
  const classes = {
    'LOW': 'priority-low',
    'NORMAL': 'priority-normal',
    'HIGH': 'priority-high',
    'URGENT': 'priority-urgent'
  }
  return classes[priority] || 'priority-normal'
}

function getPriorityLabel(priority) {
  const labels = {
    'LOW': '低',
    'NORMAL': '普通',
    'HIGH': '高',
    'URGENT': '紧急'
  }
  return labels[priority] || '普通'
}

function formatTime(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

function truncateText(text, maxLength) {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

async function fetchNotifications(reset = false) {
  if (reset) {
    page.value = 1
    notifications.value = []
  }
  
  loading.value = true
  try {
    const isRead = currentFilter.value === 'all' ? null : currentFilter.value === 'read'
    const response = await notificationApi.getList({
      page: page.value,
      pageSize: pageSize,
      isRead: isRead
    })
    
    if (response.code === 200) {
      if (reset) {
        notifications.value = response.data.list
      } else {
        notifications.value = [...notifications.value, ...response.data.list]
      }
      total.value = response.data.total
    }
  } catch (error) {
    console.error('Failed to fetch notifications:', error)
  } finally {
    loading.value = false
  }
}

function loadMore() {
  page.value++
  fetchNotifications()
}

function handleViewDetail(notification) {
  currentDetail.value = notification
  showDetailModal.value = true
  
  if (!notification.isRead) {
    notificationApi.markAsRead(notification.id).then(() => {
      notification.isRead = true
      notificationStore.decrementCount()
    })
  }
}

function closeDetail() {
  showDetailModal.value = false
  currentDetail.value = null
}

async function handleMarkAllAsRead() {
  try {
    await notificationApi.markAllAsRead()
    notificationStore.resetCount()
    notifications.value.forEach(n => n.isRead = true)
  } catch (error) {
    console.error('Failed to mark all as read:', error)
  }
}

function goBack() {
  router.push('/dashboard')
}

onMounted(() => {
  fetchNotifications(true)
})
</script>

<style scoped>
.notification-center {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.page-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.page-main {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.filter-tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  background: white;
  padding: 0.5rem;
  border-radius: var(--radius-lg);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.tab-btn {
  flex: 1;
  padding: 0.625rem 1rem;
  border: none;
  background: transparent;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-secondary);
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.tab-btn:hover {
  background: var(--background-color);
}

.tab-btn.active {
  background: var(--primary-color);
  color: white;
}

.tab-count {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.125rem 0.5rem;
  border-radius: 10px;
  font-size: 0.75rem;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  color: var(--text-secondary);
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(99, 102, 241, 0.2);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-text {
  font-size: 1rem;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.notification-item {
  display: flex;
  gap: 1rem;
  padding: 1.25rem;
  background: white;
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 1px solid transparent;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.notification-item:hover {
  transform: translateX(4px);
  border-color: var(--primary-light);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.1);
}

.notification-item.unread {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.03) 0%, rgba(139, 92, 246, 0.03) 100%);
  border-left: 3px solid var(--primary-color);
}

.notification-priority {
  flex-shrink: 0;
}

.priority-badge {
  display: inline-block;
  padding: 0.25rem 0.625rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 600;
}

.priority-low {
  background: #e0e7ff;
  color: #4f46e5;
}

.priority-normal {
  background: #e0f2fe;
  color: #0284c7;
}

.priority-high {
  background: #fef3c7;
  color: #d97706;
}

.priority-urgent {
  background: #fee2e2;
  color: #dc2626;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.5rem;
}

.notification-title {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
  flex-shrink: 0;
}

.notification-time {
  font-size: 0.75rem;
  color: var(--text-secondary);
  flex-shrink: 0;
  margin-left: 1rem;
}

.notification-preview {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin: 0 0 0.5rem 0;
  line-height: 1.5;
}

.notification-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.publisher {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.load-more {
  text-align: center;
  margin-top: 1.5rem;
}

.modal-overlay {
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
  border-radius: var(--radius-xl);
  max-width: 600px;
  width: 100%;
  max-height: 80vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h2 {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: var(--background-color);
  border-radius: 50%;
  font-size: 1.5rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.close-btn:hover {
  background: var(--primary-light);
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.meta-publisher,
.meta-time {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.detail-content {
  font-size: 0.9375rem;
  line-height: 1.8;
  color: var(--text-primary);
  white-space: pre-wrap;
}
</style>
