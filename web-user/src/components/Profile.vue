<template>
  <div class="profile-container">
    <div class="profile-card">
      <h2>个人中心</h2>
      <p>欢迎，{{ user.username }}！</p>
      <p>您的身份：<span>{{ user.role === 'admin' ? '管理员' : '会员' }}</span></p>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    console.log('Profile.vue data user:', localStorage.getItem('user')) 
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}')
    }
    
  },
  created() {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      this.user = JSON.parse(userStr)
      console.log('Profile.vue created user:', this.user)
    } else {
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.profile-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  background: #f5f5f5;
}
.profile-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  padding: 2rem 3rem;
  min-width: 320px;
  text-align: center;
}
</style> 