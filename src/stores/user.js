import { defineStore } from 'pinia'
import { ref } from 'vue'
import axios from 'axios'

/**
 * 用户状态管理
 */
export const userStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref(null)
  // Token
  const token = ref('')
  // 是否已登录
  const isLoggedIn = ref(false)
  // 用户角色
  const role = ref('')
  // 用户权限列表
  const permissions = ref([])

  /**
   * 登录方法
   * @param {Object} loginData - 登录数据，包含用户名和密码
   */
  const login = async (loginData) => {
    try {
      // 验证用户名和密码
      const validCredentials = (
        (loginData.username === 'admin' && loginData.password === 'admin123') ||
        (loginData.username === 'cashier' && loginData.password === 'cashier123') ||
        (loginData.username === 'storekeeper' && loginData.password === 'storekeeper123')
      )
      
      if (!validCredentials) {
        throw new Error('用户名或密码错误')
      }
      
      // 模拟数据响应
      const mockResponse = {
        data: {
          status: 'success',
          token: 'mock-jwt-token-' + Date.now(),
          userInfo: {
            userId: loginData.username === 'admin' ? '1' : loginData.username === 'cashier' ? '2' : '3',
            username: loginData.username,
            name: loginData.username === 'admin' ? '系统管理员' : loginData.username === 'cashier' ? '张三' : '李四',
            avatar: '',
            role: loginData.username === 'admin' ? 'admin' : loginData.username === 'cashier' ? 'cashier' : 'storekeeper',
            permissions: loginData.username === 'admin' 
              ? ['dashboard', 'inventory:manage', 'inventory:view', 'rfid:manage', 'checkout:use']
              : loginData.username === 'cashier'
                ? ['dashboard', 'checkout:use']
                : ['dashboard', 'inventory:manage', 'inventory:view', 'rfid:manage']
          }
        }
      }
      
      const data = mockResponse.data

      if (data.status === 'success') {
        // 保存Token到本地存储
        token.value = data.token
        localStorage.setItem('token', data.token)
        
        // 保存用户信息
        userInfo.value = data.userInfo
        role.value = data.userInfo.role || ''
        permissions.value = data.userInfo.permissions || []
        isLoggedIn.value = true

        // 设置axios请求头
        axios.defaults.headers.common['Authorization'] = `Bearer ${data.token}`
        
        // 返回成功状态
        return true
      } else {
        throw new Error(data.message || '登录失败')
      }
    } catch (error) {
      if (error.response && error.response.data) {
        throw new Error(error.response.data.message || '登录失败')
      }
      throw error
    }
  }

  /**
   * 登出方法
   */
  const logout = () => {
    // 清除Token
    token.value = ''
    localStorage.removeItem('token')
    
    // 清除用户信息
    userInfo.value = null
    role.value = ''
    permissions.value = []
    isLoggedIn.value = false
    
    // 清除请求头
    delete axios.defaults.headers.common['Authorization']
  }

  /**
   * 获取用户信息
   */
  const getUserInfo = async () => {
    try {
      // 模拟获取用户信息API调用
      // const response = await axios.get('/api/auth/userinfo')
      
      // 模拟用户信息响应
      const mockUserInfo = {
        userId: '1',
        username: 'admin',
        name: '系统管理员',
        avatar: '',
        role: 'admin',
        permissions: ['dashboard', 'inventory:manage', 'inventory:view', 'rfid:manage', 'checkout:use']
      }
      
      userInfo.value = mockUserInfo
      role.value = mockUserInfo.role
      permissions.value = mockUserInfo.permissions
      isLoggedIn.value = true
    } catch (error) {
      // Token过期或无效，清除状态
      logout()
      throw error
    }
  }

  /**
   * 检查用户是否具有指定权限
   * @param {string} permission - 权限标识
   * @returns {boolean} 是否具有权限
   */
  const hasPermission = (permission) => {
    // 管理员拥有所有权限
    if (role.value === 'admin') {
      return true
    }
    // 检查用户是否拥有指定权限
    return permissions.value.includes(permission)
  }

  /**
   * 检查用户是否具有指定角色
   * @param {string|Array} roleName - 角色名称或角色名称数组
   * @returns {boolean} 是否具有指定角色
   */
  const hasRole = (roleName) => {
    if (Array.isArray(roleName)) {
      return roleName.includes(role.value)
    }
    return role.value === roleName
  }

  /**
   * 初始化用户状态
   * 从本地存储中恢复Token
   */
  const init = () => {
    const savedToken = localStorage.getItem('token')
    if (savedToken) {
      token.value = savedToken
      axios.defaults.headers.common['Authorization'] = `Bearer ${savedToken}`
      // 可以在这里调用getUserInfo验证Token是否有效
    }
  }

  return {
    userInfo,
    token,
    isLoggedIn,
    role,
    permissions,
    login,
    logout,
    getUserInfo,
    init,
    hasPermission,
    hasRole
  }
})