<script setup>
console.log('App.vue loaded')
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
const router = useRouter()
const user = ref(null)
function checkUser(event) {
  // 优先使用事件中的用户数据
  if (event && event.detail && event.detail.user) {
    console.log('从事件获取用户:', event.detail.user)
    user.value = event.detail.user
    return
  }
  
  // 否则从 localStorage 读取
  try {
    const u = localStorage.getItem('user')
    console.log('从 localStorage 获取的用户:', u)
    user.value = u ? JSON.parse(u) : null
    
    // 如果存在 token，设置 axios 请求头
    const token = localStorage.getItem('token')
    console.log('token:', token)
    if (token) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    } else {
      delete axios.defaults.headers.common['Authorization'];
    }
  } catch (e) {
    console.error('解析用户数据出错:', e)
    user.value = null
  }
}

onMounted(() => {
  console.log('App.vue 已挂载')
  checkUser()
  window.addEventListener('user-changed', checkUser)
})
function goProfile() {
  if (!user.value) router.push('/login')
  else router.push('/personalcenter')
}
</script>

<template>
  <div>
    <nav class="navbar">
      <div class="navbar-container">
        <div class="navbar-brand">
          <i class="fas fa-video"></i>
          <span>自然连心</span>
        </div>
        <div class="navbar-menu">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/activity" class="nav-link">活动</router-link>
          <router-link to="/route" class="nav-link">路线</router-link>
          <router-link to="/volunteer-center" class="nav-link">义工中心</router-link>
          <router-link to="/video-create" class="nav-link">视频合成</router-link>
        </div>
        <div class="navbar-actions">
          <a class="nav-link" title="个人中心/登录" @click="goProfile">
            <i class="fas fa-user"></i>
            <span>{{ user ? '个人中心' : '登录' }}</span>
          </a>
          <router-link v-if="user && user.role === 'admin'" to="/user-list" class="btn-secondary">
            <i class="fas fa-users-cog"></i>
            用户管理
          </router-link>
        </div>
      </div>
    </nav>
    <main>
      <router-view />
    </main>
  </div>
</template>

<style scoped>
main { 
  min-height: 80vh; 
  background: #f8f9fa; 
  padding: 2rem 0; 
}
</style>
<style>
html, body {
  min-width: 360px;
  width: 100%;
  font-size: 16px;
  box-sizing: border-box;
}
body {
  margin: 0;
  padding: 0;
  width: 100%;
  overflow-x: auto;
}
</style>
