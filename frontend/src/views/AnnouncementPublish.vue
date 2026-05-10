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
        <h2 class="page-title">📝 发布公告</h2>
        <p class="page-subtitle">发布社区公告，系统将自动通知目标角色用户</p>
      </div>

      <div class="form-card animate-fade-in-up" style="animation-delay: 0.1s">
        <Transition name="toast">
          <div v-if="toast.show" :class="['toast', `toast-${toast.type}`]">
            <span class="toast-icon">{{ toast.type === 'success' ? '✓' : '⚠️' }}</span>
            <span class="toast-message">{{ toast.message }}</span>
          </div>
        </Transition>

        <form @submit.prevent="handlePublish" class="publish-form">
          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">📌</span>
              公告标题 <span class="required">*</span>
            </label>
            <input
              v-model="form.title"
              type="text"
              class="form-input"
              placeholder="请输入公告标题"
              required
              maxlength="200"
            />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">⚡</span>
                紧急程度 <span class="required">*</span>
              </label>
              <select v-model="form.urgency" class="form-select">
                <option value="NORMAL">🟢 普通</option>
                <option value="IMPORTANT">🟡 重要</option>
                <option value="URGENT">🔴 紧急</option>
              </select>
            </div>

            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">👥</span>
                目标角色 <span class="required">*</span>
              </label>
              <select v-model="form.targetRole" class="form-select">
                <option value="ALL">📢 全部用户</option>
                <option value="RESIDENT">🏠 仅居民</option>
                <option value="PROVIDER">🛠️ 仅服务商</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">📄</span>
              公告正文 <span class="required">*</span>
            </label>
            <textarea
              v-model="form.content"
              class="form-textarea"
              placeholder="请输入公告正文内容"
              required
              rows="10"
            ></textarea>
          </div>

          <div class="form-actions">
            <button type="button" @click="$router.push('/dashboard')" class="btn btn-secondary">
              取消
            </button>
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              <span v-if="submitting" class="btn-loading"></span>
              {{ submitting ? '发布中...' : '发布公告' }}
            </button>
          </div>
        </form>
      </div>

      <div v-if="myAnnouncements.length > 0" class="section-card animate-fade-in-up" style="animation-delay: 0.2s">
        <div class="section-header">
          <h3 class="section-title">
            <span class="title-icon">📋</span>
            我发布的公告
          </h3>
        </div>
        <div class="announcement-list">
          <div
            v-for="item in myAnnouncements"
            :key="item.id"
            class="announcement-item"
            @click="viewStats(item)"
          >
            <div class="announcement-left">
              <span :class="['urgency-dot', `urgency-${item.urgency.toLowerCase()}`]"></span>
              <div class="announcement-info">
                <span class="announcement-title">{{ item.title }}</span>
                <span class="announcement-meta">
                  {{ item.targetRole === 'ALL' ? '全部用户' : item.targetRole === 'RESIDENT' ? '居民' : '服务商' }}
                  · {{ formatDate(item.createdAt) }}
                </span>
              </div>
            </div>
            <div class="announcement-stats">
              <span class="stats-text">
                {{ item.totalReadCount || 0 }}/{{ item.totalUserCount || 0 }} 已读
              </span>
              <div class="stats-bar">
                <div
                  class="stats-progress"
                  :style="{ width: getReadPercent(item) + '%' }"
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useNotificationStore } from '../stores/notification'
import { announcementApi } from '../api'

const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const submitting = ref(false)
const myAnnouncements = ref([])

const toast = reactive({
  show: false,
  type: 'error',
  message: ''
})

function showToast(type, message, duration = 3000) {
  toast.type = type
  toast.message = message
  toast.show = true
  setTimeout(() => { toast.show = false }, duration)
}

const form = reactive({
  title: '',
  content: '',
  urgency: 'NORMAL',
  targetRole: 'ALL'
})

async function handlePublish() {
  if (!form.title.trim()) {
    showToast('error', '请输入公告标题')
    return
  }
  if (!form.content.trim()) {
    showToast('error', '请输入公告正文')
    return
  }

  submitting.value = true
  try {
    const response = await announcementApi.publish({
      title: form.title.trim(),
      content: form.content.trim(),
      urgency: form.urgency,
      targetRole: form.targetRole
    })
    if (response.code === 200) {
      showToast('success', '公告发布成功！已自动通知目标用户')
      form.title = ''
      form.content = ''
      form.urgency = 'NORMAL'
      form.targetRole = 'ALL'
      loadMyAnnouncements()
    } else {
      showToast('error', response.message || '发布公告失败')
    }
  } catch (error) {
    showToast('error', error.message || '发布公告失败')
  } finally {
    submitting.value = false
  }
}

async function loadMyAnnouncements() {
  try {
    const response = await announcementApi.my()
    if (response.code === 200) {
      myAnnouncements.value = response.data
    }
  } catch (error) {
    console.error('Failed to load my announcements:', error)
  }
}

function viewStats(item) {
  router.push(`/announcement/stats/${item.id}`)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

function getReadPercent(item) {
  if (!item.totalUserCount || item.totalUserCount === 0) return 0
  return Math.round(((item.totalReadCount || 0) / item.totalUserCount) * 100)
}

onMounted(() => {
  if (userStore.userRole !== 'ADMIN') {
    router.push('/dashboard')
    return
  }
  loadMyAnnouncements()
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

.btn-back:hover {
  color: var(--primary-color);
}

.logo-icon {
  font-size: 1.75rem;
}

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

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  font-size: 0.9375rem;
  color: var(--text-primary);
}

.user-role {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.btn-sm {
  padding: 0.5rem 1rem;
  font-size: 0.8125rem;
}

.page-main {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.page-title-section {
  margin-bottom: 2rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.page-subtitle {
  color: var(--text-secondary);
  font-size: 0.9375rem;
}

.form-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
  position: relative;
}

.form-textarea {
  width: 100%;
  padding: 0.875rem 1rem;
  border: 2px solid var(--border-color);
  border-radius: var(--radius-lg);
  font-size: 0.9375rem;
  background-color: var(--background-color);
  transition: all var(--transition-fast);
  resize: vertical;
  min-height: 200px;
  font-family: inherit;
  line-height: 1.6;
}

.form-textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  background-color: white;
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1.5rem;
}

.required {
  color: var(--danger-color);
}

.label-icon {
  font-size: 0.875rem;
}

.btn-loading {
  width: 1rem;
  height: 1rem;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-right: 0.5rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.section-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
  margin-top: 1.5rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1rem;
  font-weight: 700;
  color: var(--text-primary);
}

.title-icon {
  font-size: 1.125rem;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.announcement-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: var(--background-color);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 2px solid transparent;
}

.announcement-item:hover {
  border-color: var(--primary-light);
  transform: translateX(4px);
}

.announcement-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex: 1;
  min-width: 0;
}

.urgency-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.urgency-normal { background: #22c55e; }
.urgency-important { background: #f59e0b; }
.urgency-urgent { background: #ef4444; }

.announcement-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.announcement-title {
  font-weight: 600;
  font-size: 0.9375rem;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.announcement-meta {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.announcement-stats {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.375rem;
  flex-shrink: 0;
  margin-left: 1rem;
}

.stats-text {
  font-size: 0.75rem;
  color: var(--text-secondary);
  font-weight: 600;
}

.stats-bar {
  width: 80px;
  height: 4px;
  background: var(--border-color);
  border-radius: 2px;
  overflow: hidden;
}

.stats-progress {
  height: 100%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 2px;
  transition: width 0.3s ease;
}

.toast {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  border-radius: var(--radius-lg);
  font-size: 0.9375rem;
  font-weight: 500;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  z-index: 1000;
  max-width: 90%;
}

.toast-error {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #b91c1c;
  border: 1px solid #fca5a5;
}

.toast-success {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #15803d;
  border: 1px solid #86efac;
}

.toast-enter-active { animation: toastIn 0.3s ease-out; }
.toast-leave-active { animation: toastOut 0.3s ease-in; }

@keyframes toastIn {
  from { opacity: 0; transform: translateX(-50%) translateY(-20px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
}

@keyframes toastOut {
  from { opacity: 1; transform: translateX(-50%) translateY(0); }
  to { opacity: 0; transform: translateX(-50%) translateY(-20px); }
}

@media (max-width: 768px) {
  .header-content { padding: 0.75rem 1rem; }
  .header-left .logo { display: none; }
  .user-details { display: none; }
  .page-main { padding: 1rem; }
  .form-row { grid-template-columns: 1fr; }
  .announcement-item { flex-direction: column; align-items: flex-start; gap: 0.75rem; }
  .announcement-stats { align-items: flex-start; margin-left: 0; }
}
</style>
