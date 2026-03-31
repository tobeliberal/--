import { createRouter, createWebHistory } from 'vue-router'
import { userStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

// 路由配置
const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: {
      requiresAuth: false,
      title: '登录 - 超市管理系统'
    }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: {
      requiresAuth: true,
      permission: 'dashboard',
      title: '仪表盘'
    }
  },
  {
    path: '/inventory',
    name: 'Inventory',
    component: () => import('@/views/Inventory.vue'),
    meta: {
      requiresAuth: true,
      permission: 'inventory:view',
      title: '库存管理'
    }
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('@/views/Checkout.vue'),
    meta: {
      requiresAuth: true,
      permission: 'checkout:use',
      title: '智能收银'
    }
  },
  {
    path: '/rfid-inbound',
    name: 'RFIDInbound',
    component: () => import('@/views/RFIDInbound.vue'),
    meta: {
      requiresAuth: true,
      permission: 'inventory:manage',
      title: 'RFID 商品入库'
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面不存在'
    }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由前置守卫
router.beforeEach((to, from, next) => {
  const store = userStore()
  
  // 设置页面标题
  if (to.meta.title) {
    document.title = to.meta.title
  }
  
  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    // 检查是否已登录
    if (!store.isLoggedIn) {
      // 未登录，重定向到登录页面
      return next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    }
    
    // 检查是否有权限访问
    if (to.meta.permission && store.permissions && !store.permissions.includes(to.meta.permission)) {
      // 没有权限，显示提示并重定向到首页
      ElMessage.error('您没有权限访问该页面')
      return next({ path: '/dashboard' })
    }
  }
  
  next()
})

// 路由后置守卫
router.afterEach(() => {
  // 可以在这里添加页面加载完成后的操作
})

export default router