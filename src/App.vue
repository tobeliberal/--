<template>
  <div id="app">
    <!-- 路由视图：根据不同路径显示不同组件 -->
    <template v-if="$route.meta.requiresAuth">
      <!-- 需要认证的页面使用布局组件 -->
      <Layout />
    </template>
    <template v-else>
      <!-- 不需要认证的页面（如登录页）直接显示 -->
      <router-view />
    </template>
  </div>
</template>

<script setup>
import Layout from './components/Layout.vue'
</script>

<style>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #333;
}

#app {
  height: 100vh;
}

/* 修复Element Plus表格的一些样式问题 */
.el-table {
  margin-top: 20px;
}

/* 通用卡片样式 */
.card {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

/* 通用标题样式 */
.page-title {
  font-size: 20px;
  font-weight: 500;
  margin-bottom: 20px;
  color: #303133;
}
</style>