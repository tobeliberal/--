<template>
  <div class="dashboard-container">
    <h1 class="page-title">欢迎来到超市管理系统</h1>
    
    <div class="card">
      <div class="welcome-info">
        <h2>您好，{{ username }}</h2>
        <p>今天是 {{ currentDate }}</p>
      </div>
      
      <div class="dashboard-stats">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.productCount }}</div>
              <div class="stat-label">商品种类</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.lowStockCount }}</div>
              <div class="stat-label">低库存商品</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.supplierCount }}</div>
              <div class="stat-label">供应商数量</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.categoryCount }}</div>
              <div class="stat-label">商品类别</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
    
    <div class="card">
      <h3>快速操作</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-button type="primary" @click="navigateTo('/inventory')" class="action-btn">
            <el-icon><GoodsFilled /></el-icon>
            库存管理
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="success" @click="navigateTo('/rfid-inbound')" class="action-btn">
            <el-icon><View /></el-icon>
            RFID入库
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="warning" @click="navigateTo('/checkout')" class="action-btn">
            <el-icon><ShoppingCart /></el-icon>
            智能收银
          </el-button>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { userStore } from '@/stores/user'
import { GoodsFilled, View, ShoppingCart } from '@element-plus/icons-vue'

const store = userStore()
const router = useRouter()

// 获取用户名
const username = computed(() => {
  return store.userInfo?.username || '未知用户'
})

// 获取当前日期
const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

// 统计数据（模拟）
const stats = ref({
  productCount: 120,
  lowStockCount: 8,
  supplierCount: 15,
  categoryCount: 6
})

// 导航到指定页面
const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.dashboard-container {
  width: 100%;
}

.welcome-info {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.welcome-info h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.welcome-info p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.dashboard-stats {
  margin-top: 20px;
}

.stat-card {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  transition: transform 0.3s;
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #1890ff;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.action-btn {
  width: 100%;
  height: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  font-size: 14px;
}

.action-btn .el-icon {
  font-size: 24px;
  margin-bottom: 5px;
}
</style>