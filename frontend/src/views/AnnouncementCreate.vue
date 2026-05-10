<template>
  <div class="announcement-create">
    <div class="page-header">
      <h2 class="page-title">
        <span class="title-icon">📝</span>
        发布公告
      </h2>
    </div>

    <div class="form-container">
      <form @submit.prevent="handleSubmit" class="announcement-form">
        <div class="form-group">
          <label class="form-label">公告标题 <span class="required">*</span></label>
          <input
            v-model="form.title"
            type="text"
            class="form-input"
            placeholder="请输入公告标题"
            maxlength="200"
            required
          />
          <span class="char-count">{{ form.title.length }}/200</span>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label">紧急程度</label>
            <select v-model="form.urgency" class="form-select">
              <option value="LOW">低</option>
              <option value="MEDIUM">中</option>
              <option value="HIGH">高</option>
              <option value="URGENT">紧急</option>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">目标角色 <span class="required">*</span></label>
            <div class="checkbox-group">
              <label class="checkbox-item">
                <input type="checkbox" v-model="selectedRoles" value="RESIDENT" />
                <span>居民</span>
              </label>
              <label class="checkbox-item">
                <input type="checkbox" v-model="selectedRoles" value="PROVIDER" />
                <span>服务商</span>
              </label>
              <label class="checkbox-item">
                <input type="checkbox" v-model="selectedRoles" value="ADMIN" />
                <span>物业管理员</span>
              </label>
            </div>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">公告正文 <span class="required">*</span></label>
          <textarea
            v-model="form.content"
            class="form-textarea"
            placeholder="请输入公告正文内容..."
            rows="8"
            required
          ></textarea>
        </div>

        <div class="form-actions">
          <button type="button" class="btn btn-outline" @click="handleReset">
            重置
          </button>
          <button type="submit" class="btn btn-primary" :disabled="loading">
            <span v-if="loading">发布中...</span>
            <span v-else>发布公告</span>
          </button>
        </div>
      </form>
    </div>

    <Transition name="toast">
      <div v-if="showToast" class="toast" :class="toastType">
        <span class="toast-icon">{{ toastType === 'success' ? '✅' : '❌' }}</span>
        {{ toastMessage }}
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { announcementApi } from '../api'
import router from '../router'

const form = reactive({
  title: '',
  content: '',
  urgency: 'MEDIUM'
})

const selectedRoles = ref(['RESIDENT', 'PROVIDER'])
const loading = ref(false)
const showToast = ref(false)
const toastMessage = ref('')
const toastType = ref('success')

function showMessage(message, type = 'success') {
  toastMessage.value = message
  toastType.value = type
  showToast.value = true
  setTimeout(() => {
    showToast.value = false
  }, 3000)
}

async function handleSubmit() {
  if (selectedRoles.value.length === 0) {
    showMessage('请至少选择一个目标角色', 'error')
    return
  }

  loading.value = true
  try {
    const response = await announcementApi.create({
      title: form.title,
      content: form.content,
      urgency: form.urgency,
      targetRoles: selectedRoles.value.join(',')
    })

    if (response.code === 200) {
      showMessage('公告发布成功！')
      setTimeout(() => {
        router.push('/announcement-stats')
      }, 1500)
    } else {
      showMessage(response.message || '发布失败', 'error')
    }
  } catch (error) {
    showMessage(error.message || '发布失败，请稍后重试', 'error')
  } finally {
    loading.value = false
  }
}

function handleReset() {
  form.title = ''
  form.content = ''
  form.urgency = 'MEDIUM'
  selectedRoles.value = ['RESIDENT', 'PROVIDER']
}
</script>

<style scoped>
.announcement-create {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-header {
  background: white;
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
  padding: 1.5rem 2rem;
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

.form-container {
  max-width: 800px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.announcement-form {
  background: white;
  border-radius: var(--radius-2xl);
  padding: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.form-group {
  margin-bottom: 1.5rem;
  position: relative;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: var(--text-primary);
  font-size: 0.9375rem;
}

.required {
  color: #ef4444;
}

.form-input,
.form-select,
.form-textarea {
  width: 100%;
  padding: 0.75rem 1rem;
  border: 2px solid var(--border-color);
  border-radius: var(--radius-lg);
  font-size: 1rem;
  color: var(--text-primary);
  background: var(--background-color);
  transition: all var(--transition-fast);
  font-family: inherit;
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  background: white;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.form-textarea {
  resize: vertical;
  line-height: 1.6;
}

.char-count {
  position: absolute;
  right: 0.75rem;
  bottom: 0.75rem;
  font-size: 0.75rem;
  color: var(--text-secondary);
  background: var(--background-color);
  padding: 0.125rem 0.5rem;
  border-radius: var(--radius-sm);
}

.checkbox-group {
  display: flex;
  gap: 1.5rem;
  flex-wrap: wrap;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  padding: 0.5rem 0.75rem;
  border-radius: var(--radius-md);
  background: var(--background-color);
  transition: all var(--transition-fast);
}

.checkbox-item:hover {
  background: var(--primary-light);
}

.checkbox-item input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: var(--primary-color);
}

.checkbox-item span {
  font-size: 0.9375rem;
  color: var(--text-primary);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
  padding-top: 1.5rem;
  border-top: 1px solid rgba(226, 232, 240, 0.8);
}

.btn {
  padding: 0.75rem 2rem;
  font-size: 1rem;
  font-weight: 600;
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
}

.btn-primary {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-outline {
  background: transparent;
  color: var(--text-primary);
  border: 2px solid var(--border-color);
}

.btn-outline:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: var(--primary-light);
}

.toast {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  padding: 1rem 2rem;
  border-radius: var(--radius-lg);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  z-index: 1000;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.toast.success {
  background: #10b981;
  color: white;
}

.toast.error {
  background: #ef4444;
  color: white;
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
  .page-header {
    padding: 1rem;
  }
  
  .form-container {
    padding: 1rem;
    margin: 1rem auto;
  }
  
  .announcement-form {
    padding: 1.5rem;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .checkbox-group {
    gap: 0.5rem;
  }
}
</style>
