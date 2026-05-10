<template>
  <div class="announcement-stats">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">
          <span class="title-icon">📊</span>
          公告统计
        </h2>
      </div>
      <div class="header-right">
        <button class="btn btn-primary btn-sm" @click="goToCreate">
          <span>+ 发布新公告</span>
        </button>
      </div>
    </div>

    <div class="stats-container">
      <div v-if="loading" class="loading-state">
        <span class="loading-icon">⏳</span>
        <span>加载中...</span>
      </div>

      <div v-else-if="announcements.length === 0" class="empty-state">
        <span class="empty-icon">📭</span>
        <span class="empty-text">暂无公告</span>
        <button class="btn btn-primary" @click="goToCreate">发布第一条公告</button>
      </div>

      <div v-else class="stats-list">
        <TransitionGroup name="card" tag="div">
          <div v-for="announcement in announcements" :key="announcement.id" class="stats-card">
            <div class="card-header">
              <div class="card-title-section">
                <div class="urgency-badge" :class="getUrgencyClass(announcement.urgency)">
                  {{ getUrgencyLabel(announcement.urgency) }}
                </div>
                <h3 class="card-title">{{ announcement.title }}</h3>
              </div>
              <span class="card-date">{{ formatDate(announcement.createdAt) }}</span>
            </div>

            <div class="card-content">
              <p class="card-preview">{{ truncateContent(announcement.content) }}</p>
            </div>

            <div class="card-stats">
              <div class="stat-item">
                <div class="stat-icon total">👥</div>
                <div class="stat-info">
                  <span class="stat-value">{{ announcement.totalCount }}</span>
                  <span class="stat-label">目标人数</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon read">✅</div>
                <div class="stat-info">
                  <span class="stat-value">{{ announcement.readCount }}</span>
                  <span class="stat-label">已读</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon unread">⏳</div>
                <div class="stat-info">
                  <span class="stat-value">{{ announcement.totalCount - announcement.readCount }}</span>
                  <span class="stat-label">未读</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon rate">📈</div>
                <div class="stat-info">
                  <span class="stat-value">{{ getReadRate(announcement) }}%</span>
                  <span class="stat-label">阅读率</span>
                </div>
              </div>
            </div>

            <div class="progress-section">
              <div class="progress-label">
                <span>阅读进度</span>
                <span>{{ announcement.readCount }}/{{ announcement.totalCount }}</span>
              </div>
              <div class="progress-bar">
                <div 
                  class="progress-fill" 
                  :style="{ width: getReadRate(announcement) + '%' }"
                  :class="getProgressClass(announcement)"
                ></div>
              </div>
            </div>

            <div class="target-roles">
              <span class="roles-label">目标角色：</span>
              <span 
                v-for="role in announcement.targetRoles.split(',')" 
                :key="role" 
                class="role-tag"
              >
                {{ getRoleLabel(role) }}
              </span>
            </div>
          </div>
        </TransitionGroup>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { announcementApi } from '../api'
import router from '../router'

const announcements = ref([])
const loading = ref(true)

async function loadAnnouncements() {
  loading.value = true
  try {
    const response = await announcementApi.list()
    if (response.code === 200) {
      announcements.value = response.data || []
    }
  } catch (error) {
    console.error('Failed to load announcements:', error)
  } finally {
    loading.value = false
  }
}

function goToCreate() {
  router.push('/announcement-create')
}

function truncateContent(content) {
  if (!content) return ''
  return content.length > 150 ? content.substring(0, 150) + '...' : content
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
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

function getReadRate(announcement) {
  if (announcement.totalCount === 0) return 0
  return Math.round((announcement.readCount / announcement.totalCount) * 100)
}

function getProgressClass(announcement) {
  const rate = getReadRate(announcement)
  if (rate >= 80) return 'progress-high'
  if (rate >= 50) return 'progress-medium'
  return 'progress-low'
}

function getRoleLabel(role) {
  const labels = {
    'RESIDENT': '居民',
    'ADMIN': '物业管理员',
    'PROVIDER': '服务商'
  }
  return labels[role] || role
}

onMounted(() => {
  loadAnnouncements()
})
</script>

<style scoped>
.announcement-stats {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-header {
  background: white;
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
  padding: 1.5rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
}

.page-title {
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

.btn-sm {
  padding: 0.5rem 1rem;
  font-size: 0.875rem;
}

.btn-primary {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  border: none;
  border-radius: var(--radius-lg);
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
}

.stats-container {
  max-width: 1000px;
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

.stats-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.stats-card {
  background: white;
  border-radius: var(--radius-2xl);
  padding: 1.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  transition: all var(--transition-fast);
  border: 1px solid rgba(226, 232, 240, 0.8);
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.card-title-section {
  display: flex;
  align-items: center;
  gap: 0.75rem;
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

.card-title {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 700;
  color: var(--text-primary);
}

.card-date {
  font-size: 0.875rem;
  color: var(--text-secondary);
  flex-shrink: 0;
}

.card-content {
  margin-bottom: 1.25rem;
}

.card-preview {
  margin: 0;
  color: var(--text-secondary);
  line-height: 1.6;
}

.card-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  margin-bottom: 1.25rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background: var(--background-color);
  border-radius: var(--radius-lg);
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
}

.stat-icon.total {
  background: #e0e7ff;
}

.stat-icon.read {
  background: #d1fae5;
}

.stat-icon.unread {
  background: #fef3c7;
}

.stat-icon.rate {
  background: #dbeafe;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.progress-section {
  margin-bottom: 1rem;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-bottom: 0.5rem;
}

.progress-bar {
  height: 8px;
  background: var(--background-color);
  border-radius: var(--radius-full);
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: var(--radius-full);
  transition: width 0.5s ease;
}

.progress-high {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.progress-medium {
  background: linear-gradient(90deg, #f59e0b, #fbbf24);
}

.progress-low {
  background: linear-gradient(90deg, #6366f1, #8b5cf6);
}

.target-roles {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.roles-label {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.role-tag {
  padding: 0.25rem 0.75rem;
  background: var(--primary-light);
  color: var(--primary-color);
  border-radius: var(--radius-full);
  font-size: 0.75rem;
  font-weight: 500;
}

.card-enter-active,
.card-leave-active {
  transition: all 0.3s ease;
}

.card-enter-from,
.card-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

@media (max-width: 768px) {
  .page-header {
    padding: 1rem;
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }
  
  .stats-container {
    padding: 1rem;
    margin: 1rem auto;
  }
  
  .card-header {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .card-title-section {
    flex-wrap: wrap;
  }
  
  .card-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
