<template>
  <div class="page-layout">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <button @click="$router.push('/announcement/publish')" class="btn btn-ghost btn-back">
            ← 返回
          </button>
          <span class="logo-icon">🏘️</span>
          <h1 class="logo">智能社区服务平台</h1>
        </div>
        <div class="user-info">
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
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <template v-else-if="announcement">
        <div class="page-title-section animate-fade-in-up">
          <h2 class="page-title">📊 公告统计</h2>
          <p class="page-subtitle">查看公告的已读情况统计</p>
        </div>

        <div class="stats-overview animate-fade-in-up" style="animation-delay: 0.05s">
          <div class="stats-card">
            <div class="stats-icon-wrapper" style="background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%)">
              <span class="stats-emoji">📢</span>
            </div>
            <div class="stats-info">
              <span class="stats-value">{{ stats.totalCount || 0 }}</span>
              <span class="stats-label">总通知人数</span>
            </div>
          </div>
          <div class="stats-card">
            <div class="stats-icon-wrapper" style="background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%)">
              <span class="stats-emoji">✅</span>
            </div>
            <div class="stats-info">
              <span class="stats-value">{{ stats.readCount || 0 }}</span>
              <span class="stats-label">已读人数</span>
            </div>
          </div>
          <div class="stats-card">
            <div class="stats-icon-wrapper" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
              <span class="stats-emoji">🕐</span>
            </div>
            <div class="stats-info">
              <span class="stats-value">{{ stats.unreadCount || 0 }}</span>
              <span class="stats-label">未读人数</span>
            </div>
          </div>
        </div>

        <div class="progress-section animate-fade-in-up" style="animation-delay: 0.1s">
          <div class="section-header">
            <h3 class="section-title">已读率</h3>
            <span class="progress-percent">{{ readPercent }}%</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: readPercent + '%' }"></div>
          </div>
        </div>

        <div class="detail-card animate-fade-in-up" style="animation-delay: 0.15s">
          <div class="section-header">
            <h3 class="section-title">公告详情</h3>
            <span :class="['urgency-badge', `badge-${(announcement.urgency || 'NORMAL').toLowerCase()}`]">
              {{ getUrgencyLabel(announcement.urgency) }}
            </span>
          </div>
          <h4 class="detail-title">{{ announcement.title }}</h4>
          <div class="detail-meta">
            <span>👤 {{ announcement.authorName || '管理员' }}</span>
            <span>👥 {{ announcement.targetRole === 'ALL' ? '全部用户' : announcement.targetRole === 'RESIDENT' ? '居民' : '服务商' }}</span>
            <span>📅 {{ formatDate(announcement.createdAt) }}</span>
          </div>
          <div class="detail-content">{{ announcement.content }}</div>
        </div>
      </template>

      <div v-else class="empty-state">
        <span class="empty-icon">🔍</span>
        <p class="empty-text">公告不存在或已被删除</p>
        <button @click="$router.push('/announcement/publish')" class="btn btn-primary" style="margin-top: 1rem">
          返回公告管理
        </button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useNotificationStore } from '../stores/notification'
import { announcementApi } from '../api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const announcement = ref(null)
const stats = ref({})
const loading = ref(true)

const readPercent = computed(() => {
  if (!stats.value.totalCount || stats.value.totalCount === 0) return 0
  return Math.round(((stats.value.readCount || 0) / stats.value.totalCount) * 100)
})

async function loadData() {
  const id = route.params.id
  if (!id) {
    loading.value = false
    return
  }

  try {
    const [detailRes, statsRes] = await Promise.all([
      announcementApi.detail(id),
      announcementApi.stats(id)
    ])
    if (detailRes.code === 200) {
      announcement.value = detailRes.data
    }
    if (statsRes.code === 200) {
      stats.value = statsRes.data
    }
  } catch (error) {
    console.error('Failed to load stats:', error)
  } finally {
    loading.value = false
  }
}

function getUrgencyLabel(urgency) {
  const labels = { NORMAL: '普通', IMPORTANT: '重要', URGENT: '紧急' }
  return labels[urgency] || '普通'
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  if (userStore.userRole !== 'ADMIN') {
    router.push('/dashboard')
    return
  }
  loadData()
  notificationStore.startPolling()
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

.btn-back:hover { color: var(--primary-color); }
.logo-icon { font-size: 1.75rem; }

.logo {
  font-size: 1.25rem;
  font-weight: 800;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-info { display: flex; align-items: center; gap: 1rem; }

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

.page-title-section { margin-bottom: 2rem; }
.page-title { font-size: 1.5rem; font-weight: 800; color: var(--text-primary); margin-bottom: 0.5rem; }
.page-subtitle { color: var(--text-secondary); font-size: 0.9375rem; }

.stats-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 2rem;
}

.stats-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
}

.stats-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stats-emoji { font-size: 1.5rem; }
.stats-info { display: flex; flex-direction: column; }
.stats-value { font-weight: 800; font-size: 1.5rem; color: var(--text-primary); }
.stats-label { font-size: 0.75rem; color: var(--text-secondary); }

.progress-section {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.section-title {
  font-size: 1rem;
  font-weight: 700;
  color: var(--text-primary);
}

.progress-percent {
  font-size: 1.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.progress-bar {
  width: 100%;
  height: 12px;
  background: var(--background-color);
  border-radius: 6px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 6px;
  transition: width 0.5s ease;
}

.detail-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
}

.urgency-badge {
  font-size: 0.6875rem;
  font-weight: 600;
  padding: 0.125rem 0.5rem;
  border-radius: 9999px;
}

.badge-normal { background: #dcfce7; color: #15803d; }
.badge-important { background: #fef3c7; color: #b45309; }
.badge-urgent { background: #fee2e2; color: #b91c1c; }

.detail-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 0.75rem;
}

.detail-meta {
  display: flex;
  gap: 1.5rem;
  font-size: 0.8125rem;
  color: var(--text-secondary);
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.detail-content {
  font-size: 0.9375rem;
  line-height: 1.7;
  color: var(--text-primary);
  background: var(--background-color);
  padding: 1.25rem;
  border-radius: var(--radius-lg);
  white-space: pre-wrap;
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

@media (max-width: 768px) {
  .header-content { padding: 0.75rem 1rem; }
  .header-left .logo { display: none; }
  .user-details { display: none; }
  .page-main { padding: 1rem; }
  .stats-overview { grid-template-columns: 1fr; }
  .detail-meta { flex-direction: column; gap: 0.5rem; }
}
</style>
