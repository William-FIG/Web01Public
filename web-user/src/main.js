import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import axios from 'axios'
import './assets/main.css'
import envConfig from './config/env.js'

// 使用环境配置设置axios基础URL
axios.defaults.baseURL = envConfig.getApiBaseURL()

// 从 localStorage 加载 token
const token = localStorage.getItem('token')
if (token) {
  axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
}
createApp(App).use(router).mount('#app')