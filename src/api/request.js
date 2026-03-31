import axios from 'axios'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 基础URL
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 获取token并添加到请求头
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 根据后端返回的状态码处理
    if (res.code !== 200) {
      // 这里可以根据具体的业务需求进行错误处理
      console.error('请求失败:', res.message || '未知错误')
      return Promise.reject(new Error(res.message || '未知错误'))
    } else {
      return res
    }
  },
  error => {
    console.error('响应错误:', error)
    // 处理网络错误、超时等情况
    if (error.code === 'ECONNABORTED') {
      console.error('请求超时，请稍后重试')
    } else if (error.response) {
      // 根据HTTP状态码处理不同的错误
      switch (error.response.status) {
        case 401:
          console.error('未授权，请重新登录')
          // 这里可以跳转到登录页面
          break
        case 403:
          console.error('拒绝访问')
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器内部错误')
          break
        default:
          console.error(`请求失败: ${error.response.status}`)
      }
    }
    return Promise.reject(error)
  }
)

export default service