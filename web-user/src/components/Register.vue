<template>
  <div class="register-bg">
    <div class="register-card">
      <h2>注册</h2>
      <form @submit.prevent="register">
        <input v-model="username" type="text" placeholder="用户名" required />
        <input v-model="email" type="email" placeholder="邮箱（可选）" />
        <input v-model="password" type="password" placeholder="密码" required />
        <input v-model="confirmPassword" type="password" placeholder="确认密码" required />
        <button type="submit">注册</button>
      </form>
      <div class="login-tip">已有账号？<router-link to="/login">去登录</router-link></div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
export default {
  data() {
    return {
      username: '',
      email: '',
      password: '',
      confirmPassword: ''
    }
  },
  methods: {
    register() {
      if (this.password !== this.confirmPassword) {
        alert('两次密码不一致！')
        return
      }
      axios.post('/api/auth/register', {
        username: this.username,
        email: this.email,
        password: this.password
      }).then(res => {
        let user = null;
        if (res.data.code === 0 && res.data.data) {
          if (res.data.data.user) {
            user = res.data.data.user;
          } else if (res.data.data.username) {
            user = res.data.data;
          }
        }
        if (user) {
          localStorage.setItem('user', JSON.stringify(user))
          window.dispatchEvent(new Event('user-changed'))
          this.$router.push('/profile')
        } else {
          alert(res.data.msg || '注册失败')
        }
      })
    }
  }
}
</script>

<style scoped>
.register-bg { background: #f5f5f5; min-height: 100vh; }
.navbar { display: flex; gap: 2rem; background: #fff; padding: 1rem 2rem; border-bottom: 1px solid #e0e0e0; align-items: center; }
.navbar-right { margin-left: auto; }
.login-link { color: #1abc9c; font-weight: bold; }
.navbar a { color: #222; text-decoration: none; font-weight: bold; font-size: 1rem; transition: color 0.2s; }
.navbar a.active, .navbar a.router-link-exact-active { color: #1abc9c; }
.register-card { background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); padding: 2.5rem 3rem; min-width: 340px; text-align: center; margin: 3rem auto 0 auto; }
.register-card input { display: block; width: 100%; margin: 1rem 0; padding: 0.5rem; border: 1px solid #ddd; border-radius: 6px; }
.register-card button { width: 100%; background: #1abc9c; color: #fff; border: none; border-radius: 6px; padding: 0.7rem 0; font-size: 1.1rem; margin-top: 1rem; cursor: pointer; }
.login-tip { margin-top: 1rem; color: #888; font-size: 0.98rem; }
.login-tip a { color: #1a73e8; text-decoration: underline; }
</style>
