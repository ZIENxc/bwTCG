/**
 * 应用入口：创建 Vue 实例，挂载 Pinia / Router
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import 'element-plus/theme-chalk/dark/css-vars.css'

import App from './App.vue'
import router from './router'
import '@/styles/index.scss'

// 启用 Element Plus 暗色主题：在 <html> 添加 dark 类，使 dark css-vars 生效
document.documentElement.classList.add('dark')

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')
