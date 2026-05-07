import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '监控概览' }
      },
      {
        path: 'hosts',
        name: 'Hosts',
        component: () => import('@/views/Hosts.vue'),
        meta: { title: '主机管理' }
      },
      {
        path: 'hosts/:id',
        name: 'HostDetail',
        component: () => import('@/views/HostDetail.vue'),
        meta: { title: '主机详情' }
      },
      {
        path: 'databases',
        name: 'Databases',
        component: () => import('@/views/Databases.vue'),
        meta: { title: '数据库管理' }
      },
      {
        path: 'databases/:id',
        name: 'DatabaseDetail',
        component: () => import('@/views/DatabaseDetail.vue'),
        meta: { title: '数据库详情' }
      },
      {
        path: 'alerts',
        name: 'Alerts',
        component: () => import('@/views/Alerts.vue'),
        meta: { title: '告警中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth !== false && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.path === '/login' && authStore.isAuthenticated) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
