<template>
  <div class="announcement-manage">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <button @click="goBack" class="btn btn-outline btn-sm">
            ← 返回
          </button>
          <h1 class="page-title">公告管理</h1>
        </div>
        <button @click="showPublishModal = true" class="btn btn-primary btn-sm">
          + 发布公告
        </button>
      </div>
    </header>

    <main class="page-main">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="announcements.length === 0" class="empty-state">
        <span class="empty-icon">📋</span>
        <p class="empty-text">暂无公告</p>
      </div>

      <div v-else class="announcement-list">
        <div 
          v-for="announcement in announcements" 
          :key="announcement.id"
          class="announcement-card"
        >
          <div class="card-header">
            <div class="header-left">
              <span :class="['priority-badge', getPriorityClass(announcement.priority)]">
                {{ getPriorityLabel(announcement.priority) }}
              </span>
              <h3 class="announcement-title">{{ announcement.title }}</h3>
              <span :class="['status-badge', getStatusClass(announcement.status)]">
                {{ getStatusLabel(announcement.status) }}
              </span>
            </div>
            <div class="header-actions">
              <button @click="viewStats(announcement)" class="btn btn-text btn-sm">
                📊 统计
              </button>
              <button 
                v-if="announcement.status === 1" 
                @click="revokeAnnouncement(announcement.id)" 
                class="btn btn-text btn-sm btn-danger"
              >
                撤销
              </button>
              <button @click="deleteAnnouncement(announcement.id)" class="btn btn-text btn-sm btn-danger">
                删除
              </button>
            </div>
          </div>
          
          <div class="card-body">
            <p class="announcement-preview">{{ truncateText(announcement.content, 150) }}</p>
          </div>

          <div class="card-footer">
            <div class="footer-info">
              <span>目标角色：{{ announcement.targetRoles?.map(r => getRoleLabel(r)).join('、') }}</span>
              <span>发布时间：{{ formatTime(announcement.publishTime) }}</span>
            </div>
            <div v-if="announcement.totalCount !== undefined" class="stats-bar">
              <div class="stats-info">
                <span>已读：{{ announcement.readCount }} / {{ announcement.totalCount }}</span>
                <span class="read-rate">{{ getReadRate(announcement) }}%</span>
              </div>
              <div class="progress-bar">
                <div 
                  class="progress-fill" 
                  :style="{ width: getReadRate(announcement) + '%' }"
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="hasMore && !loading" class="load-more">
        <button @click="loadMore" class="btn btn-outline">加载更多</button>
      </div>
    </main>

    <div v-if="showPublishModal" class="modal-overlay" @click.self="showPublishModal = false">
      <div class="modal-content publish-modal">
        <div class="modal-header">
          <h2>发布公告</h2>
          <button @click="showPublishModal = false" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handlePublish" class="publish-form">
            <div class="form-group">
              <label class="form-label">公告标题 *</label>
              <input 
                v-model="formData.title" 
                type="text" 
                class="form-input"
                placeholder="请输入公告标题"
                required
              >
            </div>

            <div class="form-group">
              <label class="form-label">紧急程度</label>
              <div class="priority-options">
                <label 
                  v-for="p in priorities" 
                  :key="p.value"
                  :class="['priority-option', { selected: formData.priority === p.value }]"
                >
                  <input 
                    type="radio" 
                    :value="p.value" 
                    v-model="formData.priority"
                    class="hidden"
                  >
                  <span :class="['priority-dot', getPriorityClass(p.value)]"></span>
                  {{ p.label }}
                </label>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">目标角色 *</label>
              <div class="role-options">
                <label 
                  v-for="role in roles" 
                  :key="role.value"
                  :class="['role-option', { selected: formData.targetRoles.includes(role.value) }]"
                >
                  <input 
                    type="checkbox" 
                    :value="role.value" 
                    v-model="formData.targetRoles"
                    class="hidden"
                  >
                  <span class="checkbox-custom">{{ formData.targetRoles.includes(role.value) ? '✓' : '' }}</span>
                  {{ role.label }}
                </label>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">公告内容 *</label>
              <textarea 
                v-model="formData.content" 
                class="form-textarea"
                placeholder="请输入公告内容"
                rows="8"
                required
              ></textarea>
            </div>

            <div class="form-actions">
              <button type="button" @click="showPublishModal = false" class="btn btn-outline">
                取消
              </button>
              <button type="submit" class="btn btn-primary" :disabled="publishing">
                {{ publishing ? '发布中...' : '发布公告' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div v-if="showStatsModal && currentStats" class="modal-overlay" @click.self="showStatsModal = false">
      <div class="modal-content stats-modal">
        <div class="modal-header">
          <h2>阅读统计</h2>
          <button @click="showStatsModal = false" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <h3 class="stats-title">{{ currentAnnouncement?.title }}</h3>
          <div class="stats-grid">
            <div class="stats-card">
              <span class="stats-icon">👥</span>
              <span class="stats-value">{{ currentStats.totalCount }}</span>
              <span class="stats-label">总人数</span>
            </div>
            <div class="stats-card stats-read">
              <span class="stats-icon">✅</span>
              <span class="stats-value">{{ currentStats.readCount }}</span>
              <span class="stats-label">已读</span>
            </div>
            <div class="stats-card stats-unread">
              <span class="stats-icon">⏳</span>
              <span class="stats-value">{{ currentStats.unreadCount }}</span>
              <span class="stats-label">未读</span>
            </div>
            <div class="stats-card stats-rate">
              <span class="stats-icon">📈</span>
              <span class="stats-value">{{ currentStats.readRate }}%</span>
              <span class="stats-label">阅读率</span>
            </div>
          </div>
          <div class="stats-progress">
            <div class="progress-info">
              <span>阅读进度</span>
              <span>{{ currentStats.readRate }}%</span>
            </div>
            <div class="progress-bar-large">
              <div 
                class="progress-fill" 
                :style="{ width: currentStats.readRate + '%' }"
              ></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { announcementApi } from '../api'

const router = useRouter()

const priorities = [
  { label: '低', value: 'LOW' },
  { label: '普通', value: 'NORMAL' },
  { label: '高', value: 'HIGH' },
  { label: '紧急', value: 'URGENT' }
]

const roles = [
  { label: '居民', value: 'RESIDENT' },
  { label: '服务商', value: 'PROVIDER' }
]

const announcements = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)
const hasMore = computed(() => announcements.value.length < total.value)

const showPublishModal = ref(false)
const publishing = ref(false)
const formData = ref({
  title: '',
  content: '',
  priority: 'NORMAL',
  targetRoles: []
})

const showStatsModal = ref(false)
const currentAnnouncement = ref(null)
const currentStats = ref(null)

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

function getStatusClass(status) {
  const classes = {
    0: 'status-draft',
    1: 'status-published',
    2: 'status-revoked'
  }
  return classes[status] || 'status-draft'
}

function getStatusLabel(status) {
  const labels = {
    0: '草稿',
    1: '已发布',
    2: '已撤销'
  }
  return labels[status] || '未知'
}

function getRoleLabel(role) {
  const labels = {
    'RESIDENT': '居民',
    'ADMIN': '管理员',
    'PROVIDER': '服务商'
  }
  return labels[role] || role
}

function getReadRate(announcement) {
  if (!announcement.totalCount || announcement.totalCount === 0) return 0
  return Math.round((announcement.readCount / announcement.totalCount) * 100)
}

function formatTime(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function truncateText(text, maxLength) {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

async function fetchAnnouncements(reset = false) {
  if (reset) {
    page.value = 1
    announcements.value = []
  }
  
  loading.value = true
  try {
    const response = await announcementApi.getMyList({
      page: page.value,
      pageSize: pageSize
    })
    
    if (response.code === 200) {
      if (reset) {
        announcements.value = response.data.list
      } else {
        announcements.value = [...announcements.value, ...response.data.list]
      }
      total.value = response.data.total
    }
  } catch (error) {
    console.error('Failed to fetch announcements:', error)
  } finally {
    loading.value = false
  }
}

function loadMore() {
  page.value++
  fetchAnnouncements()
}

async function handlePublish() {
  if (!formData.value.title.trim()) {
    alert('请输入公告标题')
    return
  }
  if (!formData.value.content.trim()) {
    alert('请输入公告内容')
    return
  }
  if (formData.value.targetRoles.length === 0) {
    alert('请至少选择一个目标角色')
    return
  }

  publishing.value = true
  try {
    const response = await announcementApi.publish({
      title: formData.value.title,
      content: formData.value.content,
      priority: formData.value.priority,
      targetRoles: formData.value.targetRoles
    })
    
    if (response.code === 200) {
      showPublishModal.value = false
      resetForm()
      fetchAnnouncements(true)
    } else {
      alert(response.message || '发布失败')
    }
  } catch (error) {
    alert('发布失败，请稍后重试')
  } finally {
    publishing.value = false
  }
}

function resetForm() {
  formData.value = {
    title: '',
    content: '',
    priority: 'NORMAL',
    targetRoles: []
  }
}

async function viewStats(announcement) {
  currentAnnouncement.value = announcement
  showStatsModal.value = true
  
  try {
    const response = await announcementApi.getStats(announcement.id)
    if (response.code === 200) {
      currentStats.value = response.data
    }
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

async function revokeAnnouncement(id) {
  if (!confirm('确定要撤销此公告吗？撤销后用户将无法查看。')) {
    return
  }
  
  try {
    await announcementApi.revoke(id)
    const announcement = announcements.value.find(a => a.id === id)
    if (announcement) {
      announcement.status = 2
    }
  } catch (error) {
    alert('撤销失败，请稍后重试')
  }
}

async function deleteAnnouncement(id) {
  if (!confirm('确定要删除此公告吗？此操作不可恢复。')) {
    return
  }
  
  try {
    await announcementApi.delete(id)
    announcements.value = announcements.value.filter(a => a.id !== id)
  } catch (error) {
    alert('删除失败，请稍后重试')
  }
}

function goBack() {
  router.push('/dashboard')
}

onMounted(() => {
  fetchAnnouncements(true)
})
</script>

<style scoped>
.announcement-manage {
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
  max-width: 900px;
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
  max-width: 900px;
  margin: 0 auto;
  padding: 2rem;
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

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.announcement-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
  transition: all var(--transition-fast);
}

.announcement-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
  gap: 1rem;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.announcement-title {
  font-size: 1.0625rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 0.5rem;
  flex-shrink: 0;
}

.card-body {
  margin-bottom: 1rem;
}

.announcement-preview {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.card-footer {
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.footer-info {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  margin-bottom: 0.75rem;
  font-size: 0.8125rem;
  color: var(--text-secondary);
}

.stats-bar {
  margin-top: 0.75rem;
}

.stats-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  font-size: 0.8125rem;
  color: var(--text-secondary);
}

.read-rate {
  font-weight: 600;
  color: var(--primary-color);
}

.progress-bar {
  height: 6px;
  background: var(--background-color);
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.priority-badge,
.status-badge {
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

.status-draft {
  background: #f3f4f6;
  color: #6b7280;
}

.status-published {
  background: #dcfce7;
  color: #16a34a;
}

.status-revoked {
  background: #fee2e2;
  color: #dc2626;
}

.btn-text {
  background: none;
  border: none;
  color: var(--primary-color);
  cursor: pointer;
  padding: 0.375rem 0.75rem;
  font-size: 0.875rem;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.btn-text:hover {
  background: var(--primary-light);
}

.btn-text.btn-danger {
  color: #ef4444;
}

.btn-text.btn-danger:hover {
  background: #fee2e2;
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
  width: 100%;
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.publish-modal {
  max-width: 600px;
}

.stats-modal {
  max-width: 500px;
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

.publish-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-primary);
}

.form-input,
.form-textarea {
  padding: 0.75rem 1rem;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: 0.9375rem;
  transition: all var(--transition-fast);
  font-family: inherit;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
}

.priority-options,
.role-options {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.priority-option,
.role-option {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.625rem 1rem;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 0.875rem;
}

.priority-option:hover,
.role-option:hover {
  border-color: var(--primary-color);
}

.priority-option.selected,
.role-option.selected {
  border-color: var(--primary-color);
  background: var(--primary-light);
}

.priority-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.checkbox-custom {
  width: 18px;
  height: 18px;
  border: 2px solid var(--border-color);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: bold;
  color: white;
  transition: all var(--transition-fast);
}

.role-option.selected .checkbox-custom {
  background: var(--primary-color);
  border-color: var(--primary-color);
}

.hidden {
  display: none;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 0.5rem;
}

.stats-title {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 1.5rem 0;
  text-align: center;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.stats-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 1.25rem;
  background: var(--background-color);
  border-radius: var(--radius-lg);
  gap: 0.5rem;
}

.stats-icon {
  font-size: 1.5rem;
}

.stats-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stats-label {
  font-size: 0.8125rem;
  color: var(--text-secondary);
}

.stats-card.stats-read .stats-value {
  color: #16a34a;
}

.stats-card.stats-unread .stats-value {
  color: #f59e0b;
}

.stats-card.stats-rate .stats-value {
  color: var(--primary-color);
}

.stats-progress {
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.75rem;
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.progress-bar-large {
  height: 12px;
  background: var(--background-color);
  border-radius: 6px;
  overflow: hidden;
}
</style>
