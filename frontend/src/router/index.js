import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { guest: true }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/notifications',
    name: 'NotificationCenter',
    component: () => import('../views/NotificationCenter.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/announcement/publish',
    name: 'AnnouncementPublish',
    component: () => import('../views/AnnouncementPublish.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/announcement/stats/:id',
    name: 'AnnouncementStats',
    component: () => import('../views/AnnouncementStats.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  // 如果需要认证
  if (to.meta.requiresAuth) {
    if (!userStore.isLoggedIn) {
      // 尝试检查认证状态
      await userStore.checkAuth()
      if (!userStore.isLoggedIn) {
        next('/login')
        return
      }
    }
  }

  // 如果需要管理员权限
  if (to.meta.requiresAdmin && userStore.userRole !== 'ADMIN') {
    next('/dashboard')
    return
  }

  // 如果是访客页面且已登录
  if (to.meta.guest && userStore.isLoggedIn) {
    next('/dashboard')
    return
  }

  next()
})

export default router
