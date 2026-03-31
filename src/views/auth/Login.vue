<template>
  <div class="login-container">
    <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
      <h2 class="login-title">超市管理系统</h2>
      <el-form-item prop="username">
        <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="User" />
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="loginForm.password" type="password" placeholder="密码"
                 prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
      </el-form-item>
      <el-form-item prop="role">
        <el-select v-model="loginForm.role" placeholder="请选择角色">
          <el-option label="管理员" value="admin" />
          <el-option label="收银员" value="cashier" />
          <el-option label="库管" value="storekeeper" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" class="login-button" :loading="loading" @click="handleLogin">
        <template #icon>
          <el-icon><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><path d="M17,18a1,1,0,0,1-.7-.29l-3-3a1,1,0,0,1,0-1.42l3-3a1,1,0,0,1,1.4,1.42L15.41,14H20a1,1,0,0,1,1,1A1,1,0,0,1,20,16H15.41l1.3,1.29A1,1,0,0,1,17,18Z"/><path d="M13,12a1,1,0,0,1-1-1V5A1,1,0,0,1,13,4h6a1,1,0,0,1,1,1v6a1,1,0,0,1-1,1H13Zm0-8H12V12a1,1,0,0,1-2,0V4H5A3,3,0,0,0,2,7v10a3,3,0,0,0,3,3h8a1,1,0,0,1,0,2H5a5,5,0,0,1-5-5V7A5,5,0,0,1,5,2h8a1,1,0,0,1,1,1Z"/></svg></el-icon>
        </template>
        {{ loading ? '登录中...' : '登录' }}
      </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userStore } from '@/stores/user'
import { ElIcon } from 'element-plus'

const router = useRouter()
const store = userStore()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  role: 'admin'  // 默认选择管理员角色
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    const valid = await loginFormRef.value.validate()
    if (!valid) return
    
    loading.value = true
    
    // 调用登录方法
    const success = await store.login(loginForm)
    
    if (success) {
      ElMessage.success('登录成功')
      
      // 获取重定向路径
      const redirect = router.currentRoute.value.query.redirect || '/dashboard'
      
      // 跳转到首页或重定向路径
      router.push(redirect)
    } else {
      throw new Error('用户名或密码错误')
    }
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-form {
  background: white;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  width: 400px;
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.login-button {
  width: 100%;
}
</style>