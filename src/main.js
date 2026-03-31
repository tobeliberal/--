import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import { userStore } from './stores/user'

// 创建Vue应用实例
const app = createApp(App)

// 创建Pinia实例
const pinia = createPinia()

// 使用插件
app.use(ElementPlus)
app.use(router)
app.use(pinia)

// 初始化用户状态
const store = userStore()
store.init()

// 挂载应用
app.mount('#app')