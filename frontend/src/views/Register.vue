<template>
  <div class="auth-container">
    <!-- Toast 提示 -->
    <Transition name="toast">
      <div v-if="toast.show" :class="['toast', `toast-${toast.type}`]">
        <span class="toast-icon">{{ toast.type === 'success' ? '✓' : '⚠️' }}</span>
        <span class="toast-message">{{ toast.message }}</span>
      </div>
    </Transition>

    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="bg-circle bg-circle-1"></div>
      <div class="bg-circle bg-circle-2"></div>
      <div class="bg-circle bg-circle-3"></div>
    </div>

    <div class="auth-card card card-glass animate-scale-in">
      <div class="auth-header">
        <div class="auth-logo">
          <span class="logo-icon">🏘️</span>
        </div>
        <h1 class="auth-title">智能社区服务平台</h1>
        <p class="auth-subtitle">创建新账号，加入智慧社区</p>
      </div>

      <form @submit.prevent="handleRegister" class="auth-form">
        <!-- 角色选择 -->
        <div class="role-selector">
          <label class="form-label">
            <span class="label-icon">👥</span>
            选择角色
          </label>
          <div class="role-options">
            <button 
              type="button"
              class="role-option" 
              :class="{ active: form.role === 'RESIDENT' }"
              @click="form.role = 'RESIDENT'"
            >
              <span class="role-icon">🏠</span>
              <span class="role-name">居民</span>
            </button>
            <button 
              type="button"
              class="role-option" 
              :class="{ active: form.role === 'ADMIN' }"
              @click="form.role = 'ADMIN'"
            >
              <span class="role-icon">⚙️</span>
              <span class="role-name">管理员</span>
            </button>
            <button 
              type="button"
              class="role-option" 
              :class="{ active: form.role === 'PROVIDER' }"
              @click="form.role = 'PROVIDER'"
            >
              <span class="role-icon">🛠️</span>
              <span class="role-name">服务商</span>
            </button>
          </div>
        </div>

        <!-- 基本信息 -->
        <div class="form-section">
          <div class="section-title">基本信息</div>
          
          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">👤</span>
              用户名 <span class="required">*</span>
            </label>
            <input
              v-model="form.username"
              type="text"
              class="form-input"
              placeholder="3-20位字母、数字、下划线"
              required
            />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">🔒</span>
                密码 <span class="required">*</span>
              </label>
              <input
                v-model="form.password"
                type="password"
                class="form-input"
                placeholder="6-20位密码"
                required
              />
            </div>

            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">🔐</span>
                确认密码 <span class="required">*</span>
              </label>
              <input
                v-model="form.confirmPassword"
                type="password"
                class="form-input"
                placeholder="请再次输入密码"
                required
              />
            </div>
          </div>
        </div>

        <!-- 个人信息 -->
        <div class="form-section">
          <div class="section-title">个人信息</div>
          
          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">📝</span>
              真实姓名
            </label>
            <input
              v-model="form.realName"
              type="text"
              class="form-input"
              placeholder="请输入真实姓名"
            />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">📧</span>
                邮箱
              </label>
              <input
                v-model="form.email"
                type="email"
                class="form-input"
                placeholder="请输入邮箱"
              />
            </div>

            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">📱</span>
                手机号
              </label>
              <input
                v-model="form.phone"
                type="tel"
                class="form-input"
                placeholder="请输入手机号"
              />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">📍</span>
              地址
            </label>
            <input
              v-model="form.address"
              type="text"
              class="form-input"
              placeholder="请输入地址"
            />
          </div>
        </div>

        <!-- 服务商特有字段 -->
        <div v-if="form.role === 'PROVIDER'" class="form-section provider-section">
          <div class="section-title">
            <span class="section-icon">🏢</span>
            服务商信息
          </div>
          
          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">🏭</span>
              公司名称 <span class="required">*</span>
            </label>
            <input
              v-model="form.companyName"
              type="text"
              class="form-input"
              placeholder="请输入公司名称"
              required
            />
          </div>

          <div class="form-group">
            <label class="form-label">
              <span class="label-icon">🔧</span>
              服务类型 <span class="required">*</span>
            </label>
            <select v-model="form.serviceType" class="form-select" required>
              <option value="">请选择服务类型</option>
              <option value="家政服务">🧹 家政服务</option>
              <option value="维修服务">🔨 维修服务</option>
              <option value="配送服务">🚚 配送服务</option>
              <option value="医疗服务">🏥 医疗服务</option>
              <option value="教育培训">📚 教育培训</option>
              <option value="其他服务">📦 其他服务</option>
            </select>
          </div>
        </div>

        <button
          type="submit"
          class="btn btn-primary btn-block"
          :disabled="userStore.loading"
        >
          <span v-if="userStore.loading" class="btn-loading"></span>
          {{ userStore.loading ? '注册中...' : '立即注册' }}
        </button>
      </form>

      <div class="auth-footer">
        <p>已有账号？<router-link to="/login" class="link">立即登录</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

// Toast 状态
const toast = reactive({
  show: false,
  type: 'error',
  message: ''
})

// 显示 Toast
function showToast(type, message, duration = 3000) {
  toast.type = type
  toast.message = message
  toast.show = true
  
  setTimeout(() => {
    toast.show = false
  }, duration)
}

const form = reactive({
  role: 'RESIDENT',
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: '',
  address: '',
  companyName: '',
  serviceType: ''
})

async function handleRegister() {
  // 验证密码
  if (form.password !== form.confirmPassword) {
    showToast('error', '两次输入的密码不一致')
    return
  }

  // 服务商验证
  if (form.role === 'PROVIDER') {
    if (!form.companyName) {
      showToast('error', '服务商必须填写公司名称')
      return
    }
    if (!form.serviceType) {
      showToast('error', '服务商必须选择服务类型')
      return
    }
  }

  const result = await userStore.register(form)
  if (result.success) {
    showToast('success', '注册成功，即将跳转到登录页面...')
    setTimeout(() => {
      router.push('/login')
    }, 2000)
  } else {
    showToast('error', result.message)
  }
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.bg-circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.bg-circle-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  left: -50px;
  animation-delay: 2s;
}

.bg-circle-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 10%;
  animation-delay: 4s;
}

.auth-card {
  width: 100%;
  max-width: 540px;
  position: relative;
  z-index: 1;
  max-height: 90vh;
  overflow-y: auto;
}

.auth-header {
  text-align: center;
  margin-bottom: 1.5rem;
}

.auth-logo {
  margin-bottom: 0.75rem;
}

.logo-icon {
  font-size: 2.5rem;
  display: inline-block;
  animation: float 3s ease-in-out infinite;
}

.auth-title {
  font-size: 1.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 0.375rem;
  letter-spacing: -0.02em;
}

.auth-subtitle {
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.auth-form {
  margin-bottom: 1.25rem;
}

/* 角色选择器 */
.role-selector {
  margin-bottom: 1.5rem;
}

.role-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
}

.role-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.375rem;
  padding: 1rem 0.5rem;
  background-color: var(--background-color);
  border: 2px solid transparent;
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.role-option:hover {
  border-color: var(--border-color);
  transform: translateY(-2px);
}

.role-option.active {
  border-color: var(--primary-color);
  background-color: var(--primary-light);
}

.role-icon {
  font-size: 1.5rem;
}

.role-name {
  font-size: 0.8125rem;
  font-weight: 600;
  color: var(--text-secondary);
}

.role-option.active .role-name {
  color: var(--primary-color);
}



/* 表单分区 */
.form-section {
  margin-bottom: 1.25rem;
  padding-bottom: 1.25rem;
  border-bottom: 1px solid var(--border-color);
}

.form-section:last-of-type {
  border-bottom: none;
  margin-bottom: 1.5rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.8125rem;
  font-weight: 700;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-bottom: 1rem;
}

.section-icon {
  font-size: 1rem;
}

.provider-section {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  margin: 0 -2rem;
  padding: 1.25rem 2rem;
  border-radius: 0;
  border-bottom: none;
}

.provider-section .section-title {
  color: #b45309;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.label-icon {
  font-size: 0.875rem;
}

.auth-footer {
  text-align: center;
  color: var(--text-secondary);
  font-size: 0.9375rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.required {
  color: var(--danger-color);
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

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* Toast 样式 */
.toast {
  position: fixed;
  top: 2rem;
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

.toast-icon {
  font-size: 1.25rem;
  flex-shrink: 0;
}

.toast-message {
  line-height: 1.4;
}

/* Toast 动画 */
.toast-enter-active {
  animation: toastIn 0.3s ease-out;
}

.toast-leave-active {
  animation: toastOut 0.3s ease-in;
}

@keyframes toastIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

@keyframes toastOut {
  from {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
  to {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
}

@media (max-width: 540px) {
  .auth-container {
    padding: 1rem;
  }
  
  .auth-card {
    padding: 1.5rem;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .role-options {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .provider-section {
    margin: 0 -1.5rem;
    padding: 1rem 1.5rem;
  }
}
</style>
