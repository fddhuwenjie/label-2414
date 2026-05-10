<template>
  <div class="dashboard">
    <Transition name="toast">
      <div v-if="showToast" class="toast">
        <span class="toast-icon">🚧</span>
        {{ toastMessage }}
      </div>
    </Transition>
    <header class="dashboard-header">
      <div class="header-content">
        <div class="header-left">
          <span class="logo-icon">🏘️</span>
          <h1 class="logo">智能社区服务平台</h1>
        </div>
        <div class="header-right">
          <button class="notification-btn" @click="goToNotifications">
            <span class="notification-icon">🔔</span>
            <Transition name="badge">
              <span v-if="notificationStore.unreadCount > 0" class="notification-badge">
                {{ notificationStore.unreadCount > 99 ? '99+' : notificationStore.unreadCount }}
              </span>
            </Transition>
          </button>
          <div class="user-info">
            <div class="user-avatar">
              {{ (userStore.user?.realName || userStore.user?.username || '用户').charAt(0) }}
            </div>
            <div class="user-details">
              <span class="user-name">{{ userStore.user?.realName || userStore.user?.username }}</span>
              <span class="user-role">{{ userStore.roleLabel }}</span>
            </div>
            <button @click="handleLogout" class="btn btn-outline btn-sm">
              <span class="btn-icon-text">🚪</span>
              退出
            </button>
          </div>
        </div>
      </div>
    </header>

    <main class="dashboard-main">
      <div class="welcome-section animate-fade-in-up">
        <div class="welcome-card">
          <div class="welcome-content">
            <div class="welcome-text">
              <span class="welcome-greeting">{{ getGreeting() }}，</span>
              <h2 class="welcome-name">{{ userStore.user?.realName || userStore.user?.username }}！</h2>
              <p class="welcome-subtitle">欢迎回到智能社区服务平台</p>
            </div>
            <div class="welcome-illustration">
              <span class="illustration-emoji">{{ getRoleEmoji() }}</span>
            </div>
          </div>
          <div class="welcome-stats">
            <div class="stat-item">
              <span class="stat-icon">📅</span>
              <div class="stat-info">
                <span class="stat-value">{{ getCurrentDate() }}</span>
                <span class="stat-label">今日日期</span>
              </div>
            </div>
            <div class="stat-item">
              <span class="stat-icon">🎭</span>
              <div class="stat-info">
                <span class="stat-value">{{ userStore.roleLabel }}</span>
                <span class="stat-label">当前角色</span>
              </div>
            </div>
            <div class="stat-item">
              <span class="stat-icon">🔔</span>
              <div class="stat-info">
                <span class="stat-value">{{ notificationStore.unreadCount }}</span>
                <span class="stat-label">未读通知</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="content-grid">
        <div class="section-card animate-fade-in-up" style="animation-delay: 0.1s">
          <div class="section-header">
            <h3 class="section-title">
              <span class="title-icon">🚀</span>
              快捷功能
            </h3>
          </div>
          <div class="feature-grid">
            <template v-if="userStore.userRole === 'RESIDENT'">
              <div class="feature-card" v-for="feature in residentFeatures" :key="feature.name" @click="handleFeatureClick(feature)">
                <div class="feature-icon-wrapper" :style="{ background: feature.gradient }">
                  <span class="feature-icon">{{ feature.icon }}</span>
                </div>
                <span class="feature-name">{{ feature.name }}</span>
                <span class="feature-desc">{{ feature.desc }}</span>
              </div>
            </template>

            <template v-else-if="userStore.userRole === 'ADMIN'">
              <div class="feature-card" v-for="feature in adminFeatures" :key="feature.name" @click="handleFeatureClick(feature)">
                <div class="feature-icon-wrapper" :style="{ background: feature.gradient }">
                  <span class="feature-icon">{{ feature.icon }}</span>
                </div>
                <span class="feature-name">{{ feature.name }}</span>
                <span class="feature-desc">{{ feature.desc }}</span>
              </div>
            </template>

            <template v-else-if="userStore.userRole === 'PROVIDER'">
              <div class="feature-card" v-for="feature in providerFeatures" :key="feature.name" @click="handleFeatureClick(feature)">
                <div class="feature-icon-wrapper" :style="{ background: feature.gradient }">
                  <span class="feature-icon">{{ feature.icon }}</span>
                </div>
                <span class="feature-name">{{ feature.name }}</span>
                <span class="feature-desc">{{ feature.desc }}</span>
              </div>
            </template>
          </div>
        </div>

        <div class="section-card animate-fade-in-up" style="animation-delay: 0.2s">
          <div class="section-header">
            <h3 class="section-title">
              <span class="title-icon">👤</span>
              账号信息
            </h3>
          </div>
          <div class="info-list">
            <div class="info-item">
              <div class="info-icon">👤</div>
              <div class="info-content">
                <span class="info-label">用户名</span>
                <span class="info-value">{{ userStore.user?.username }}</span>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">📧</div>
              <div class="info-content">
                <span class="info-label">邮箱</span>
                <span class="info-value">{{ userStore.user?.email || '未设置' }}</span>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">📱</div>
              <div class="info-content">
                <span class="info-label">手机号</span>
                <span class="info-value">{{ userStore.user?.phone || '未设置' }}</span>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">📍</div>
              <div class="info-content">
                <span class="info-label">地址</span>
                <span class="info-value">{{ userStore.user?.address || '未设置' }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="userStore.userRole === 'PROVIDER'" class="section-card provider-card animate-fade-in-up" style="animation-delay: 0.3s">
          <div class="section-header">
            <h3 class="section-title">
              <span class="title-icon">🏢</span>
              服务商信息
            </h3>
          </div>
          <div class="info-list">
            <div class="info-item">
              <div class="info-icon">🏭</div>
              <div class="info-content">
                <span class="info-label">公司名称</span>
                <span class="info-value">{{ userStore.user?.companyName || '未设置' }}</span>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">🔧</div>
              <div class="info-content">
                <span class="info-label">服务类型</span>
                <span class="info-value highlight">{{ userStore.user?.serviceType || '未设置' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../stores/user'
import { useNotificationStore } from '../stores/notification'
import router from '../router'

const userStore = useUserStore()
const notificationStore = useNotificationStore()

const showToast = ref(false)
const toastMessage = ref('')

function showFeatureToast(featureName) {
  toastMessage.value = `「${featureName}」功能正在开发中...`
  showToast.value = true
  setTimeout(() => {
    showToast.value = false
  }, 2000)
}

function handleFeatureClick(feature) {
  if (feature.route) {
    router.push(feature.route)
  } else {
    showFeatureToast(feature.name)
  }
}

function goToNotifications() {
  router.push('/notifications')
}

const residentFeatures = [
  { icon: '🏠', name: '我的房屋', desc: '查看房屋信息', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { icon: '📋', name: '报修申请', desc: '提交维修请求', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { icon: '💰', name: '缴费中心', desc: '物业费用缴纳', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { icon: '📢', name: '社区公告', desc: '查看最新通知', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', route: '/notifications' }
]

const adminFeatures = [
  { icon: '👥', name: '居民管理', desc: '管理社区居民', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { icon: '🔧', name: '报修处理', desc: '处理维修工单', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { icon: '📊', name: '公告统计', desc: '查看公告统计', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', route: '/announcement-stats' },
  { icon: '📝', name: '公告发布', desc: '发布社区公告', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', route: '/announcement-create' }
]

const providerFeatures = [
  { icon: '📦', name: '服务订单', desc: '查看服务订单', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { icon: '⭐', name: '服务评价', desc: '查看用户评价', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { icon: '💼', name: '服务管理', desc: '管理服务项目', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { icon: '📈', name: '收益统计', desc: '查看收益报表', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
]

function getGreeting() {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
}

function getRoleEmoji() {
  const role = userStore.userRole
  if (role === 'RESIDENT') return '🏠'
  if (role === 'ADMIN') return '⚙️'
  if (role === 'PROVIDER') return '🛠️'
  return '👋'
}

function getCurrentDate() {
  const now = new Date()
  return `${now.getMonth() + 1}月${now.getDate()}日`
}

function handleLogout() {
  notificationStore.stopPolling()
  userStore.logout()
}

onMounted(() => {
  notificationStore.startPolling(30000)
})

onUnmounted(() => {
  notificationStore.stopPolling()
})
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.dashboard-header {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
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

.header-right {
  display: flex;
  align-items: center;
  gap: 1rem;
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
  letter-spacing: -0.02em;
}

.notification-btn {
  position: relative;
  background: var(--background-color);
  border: none;
  border-radius: var(--radius-lg);
  padding: 0.625rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
}

.notification-btn:hover {
  background: var(--primary-light);
  transform: scale(1.05);
}

.notification-icon {
  font-size: 1.25rem;
}

.notification-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  font-size: 0.6875rem;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
}

.badge-enter-active,
.badge-leave-active {
  transition: all 0.3s ease;
}

.badge-enter-from,
.badge-leave-to {
  opacity: 0;
  transform: scale(0);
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

.btn-icon-text {
  margin-right: 0.25rem;
}

.dashboard-main {
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem;
}

.welcome-section {
  margin-bottom: 2rem;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--radius-2xl);
  padding: 2rem;
  color: white;
  position: relative;
  overflow: hidden;
}

.welcome-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  position: relative;
  z-index: 1;
}

.welcome-greeting {
  font-size: 1rem;
  opacity: 0.9;
}

.welcome-name {
  font-size: 1.75rem;
  font-weight: 800;
  margin: 0.25rem 0;
  letter-spacing: -0.02em;
}

.welcome-subtitle {
  opacity: 0.8;
  font-size: 0.9375rem;
}

.welcome-illustration {
  position: relative;
  z-index: 1;
}

.illustration-emoji {
  font-size: 4rem;
  animation: float 3s ease-in-out infinite;
}

.welcome-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  position: relative;
  z-index: 1;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  padding: 0.875rem 1rem;
  border-radius: var(--radius-lg);
}

.stat-icon {
  font-size: 1.5rem;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-weight: 700;
  font-size: 0.9375rem;
}

.stat-label {
  font-size: 0.75rem;
  opacity: 0.8;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
  gap: 1.5rem;
}

.section-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(226, 232, 240, 0.8);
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

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.feature-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 1.25rem 1rem;
  background: var(--background-color);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 2px solid transparent;
}

.feature-card:hover {
  transform: translateY(-4px);
  border-color: var(--primary-light);
  box-shadow: 0 8px 25px rgba(99, 102, 241, 0.15);
}

.feature-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 0.75rem;
}

.feature-icon {
  font-size: 1.5rem;
}

.feature-name {
  font-weight: 600;
  font-size: 0.9375rem;
  color: var(--text-primary);
  margin-bottom: 0.25rem;
}

.feature-desc {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 0.875rem;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.875rem;
  padding: 0.75rem;
  background: var(--background-color);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.info-item:hover {
  background: var(--primary-light);
}

.info-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  background: white;
  border-radius: var(--radius-md);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.info-content {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.info-label {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.info-value {
  font-weight: 600;
  font-size: 0.9375rem;
  color: var(--text-primary);
}

.info-value.highlight {
  color: var(--primary-color);
}

.provider-card {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-color: #fcd34d;
}

.provider-card .info-item {
  background: rgba(255, 255, 255, 0.6);
}

.provider-card .info-item:hover {
  background: rgba(255, 255, 255, 0.9);
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.toast {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 0.875rem 1.5rem;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9375rem;
  z-index: 1000;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.toast-icon {
  font-size: 1.125rem;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(-20px);
}

@media (max-width: 768px) {
  .header-content {
    padding: 0.75rem 1rem;
  }
  
  .header-left .logo {
    display: none;
  }
  
  .user-details {
    display: none;
  }
  
  .dashboard-main {
    padding: 1rem;
  }
  
  .welcome-content {
    flex-direction: column;
    text-align: center;
    gap: 1rem;
  }
  
  .welcome-stats {
    grid-template-columns: 1fr;
  }
  
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .feature-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
