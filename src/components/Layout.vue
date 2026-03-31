<template>
  <div class="layout-container">
    <!-- 侧边栏导航 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h2>超市管理系统</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        router
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/inventory">
            <el-icon><GoodsFilled /></el-icon>
            <span>库存管理</span>
          </el-menu-item>
          <el-menu-item index="/rfid-inbound">
            <el-icon><View /></el-icon>
            <span>RFID入库管理</span>
          </el-menu-item>
          <el-menu-item index="/checkout">
            <el-icon><ShoppingCart /></el-icon>
            <span>智能收银</span>
          </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区域 -->
    <el-container class="main-container">
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-button type="text" @click="toggleSidebar" class="sidebar-toggle">
            <el-icon v-if="!isSidebarCollapse"><ArrowLeft /></el-icon>
            <el-icon v-else><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userInfo.username || '未登录' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { userStore } from '@/stores/user'
import {
  HomeFilled,
  GoodsFilled,
  View,
  ShoppingCart,
  User,
  ArrowLeft,
  ArrowRight
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const store = userStore()
const isSidebarCollapse = ref(false)

// 获取当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 获取用户信息
const userInfo = computed(() => {
  return store.userInfo || { username: '' }
})

// 切换侧边栏折叠状态
const toggleSidebar = () => {
  isSidebarCollapse.value = !isSidebarCollapse.value
}

// 退出登录
const handleLogout = () => {
  store.logout()
  router.push('/login')
}

// 组件挂载时检查登录状态
onMounted(() => {
  if (!store.isLoggedIn) {
    router.push('/login')
  }
})
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background-color: #001529;
  height: 100%;
  overflow-y: auto;
  transition: width 0.3s ease;
}

.sidebar.collapse {
  width: 64px;
}

.logo {
  text-align: center;
  padding: 20px 0;
  background-color: #001529;
  border-bottom: 1px solid #1890ff;
}

.logo h2 {
  color: #fff;
  margin: 0;
  font-size: 18px;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
}

.sidebar-toggle {
  color: #606266;
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
}

.user-info .el-icon {
  margin-right: 5px;
}

.content {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
  flex: 1;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>