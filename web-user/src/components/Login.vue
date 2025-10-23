<template>
  <div class="login-bg">
    <div class="login-card">
      <h2>登录</h2>
      <form @submit.prevent="login">
        <input v-model="username" type="text" placeholder="用户名" required />
        <input v-model="password" type="password" placeholder="密码" required />
        <button type="submit">登录</button>
      </form>
      <div class="register-tip">没有账号？<router-link to="/register">去注册</router-link></div>
      <button @click="devLoginAliyun" class="dev-login-btn">开发模式登录（写入阿里云万能token）</button>
      <button @click="debugAuth" class="debug-btn">调试认证状态</button>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
export default {
  data() {
    return {
      username: '',
      password: ''
    }
  },
  methods: {
    login() {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      axios.post('/api/auth/login', {
        username: this.username,
        password: this.password
      }).then(res => {
        let user = null;
        console.log('后端返回：', res.data)
        // 适配 user 在 data 外层的情况
        if (res.data.code === 0) {
          if (res.data.user) {
            user = res.data.user;
          }
        }
        console.log('最终user:', user)
        if (user) {
          localStorage.setItem('user', JSON.stringify(user))
          localStorage.setItem('token', res.data.token)
          console.log('token:', res.data.token)
          
          // 更新videoService的token
          import('@/services/videoService').then(module => {
            module.default.setToken(res.data.token)
          })
          
          window.dispatchEvent(new CustomEvent('user-changed', { detail: { user } }))
          this.$router.push('/profile')
        } else {
          alert(res.data.msg || '登录失败')
        }
      }).catch(error => {
        console.error('登录失败:', error)
        alert('登录失败，请检查用户名和密码')
      })
    },
    debugAuth() {
      console.log('=== 认证状态调试 ===')
      console.log('localStorage token:', localStorage.getItem('token'))
      console.log('localStorage user:', localStorage.getItem('user'))
      
      // 调用videoService的调试方法
      import('@/services/videoService').then(module => {
        module.default.debugAuthStatus()
      })
    }
  }
}

// 你从后端获得的万能token
const aliyunDevToken = 'your-dev-token'; // TODO: 换成后端给你的真实token

function devLoginAliyun() {
  localStorage.setItem('aliyunToken', aliyunDevToken);
  alert('已写入阿里云后端万能token，后续所有/clip/app/xxx请求将自动带上该token');
}
</script>

<style scoped>
.login-bg { background: #f5f5f5; min-height: 100vh; }
.navbar { display: flex; gap: 2rem; background: #fff; padding: 1rem 2rem; border-bottom: 1px solid #e0e0e0; align-items: center; }
.navbar-right { margin-left: auto; }
.login-link { color: #1abc9c; font-weight: bold; }
.navbar a { color: #222; text-decoration: none; font-weight: bold; font-size: 1rem; transition: color 0.2s; }
.navbar a.active, .navbar a.router-link-exact-active { color: #1abc9c; }
.login-card { background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); padding: 2.5rem 3rem; min-width: 340px; text-align: center; margin: 3rem auto 0 auto; }
.login-card input { display: block; width: 100%; margin: 1rem 0; padding: 0.5rem; border: 1px solid #ddd; border-radius: 6px; }
.login-card button { width: 100%; background: #1abc9c; color: #fff; border: none; border-radius: 6px; padding: 0.7rem 0; font-size: 1.1rem; margin-top: 1rem; cursor: pointer; }
.register-tip { margin-top: 1rem; color: #888; font-size: 0.98rem; }
.register-tip a { color: #1a73e8; text-decoration: underline; }
.dev-login-btn {
  margin-top: 2rem;
  background: #6366f1;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.7rem 2rem;
  font-size: 1.1rem;
  cursor: pointer;
}
.debug-btn {
  margin-top: 1rem;
  background: #10b981;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.7rem 2rem;
  font-size: 1.1rem;
  cursor: pointer;
}
</style>
