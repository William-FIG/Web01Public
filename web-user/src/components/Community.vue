<template>
  <div class="community-bg">
    <div class="main-content">
      <div class="forum-cards">
        <div class="forum-card" v-for="(item, idx) in forums" :key="item.id" @click="goToForum(item.id)">
          <img :src="item.img" class="forum-img" />
          <div class="forum-caption">{{ item.title }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import img1 from '../assets/recommend1.jpeg'
import img2 from '../assets/recommend2.jpeg'
import img3 from '../assets/recommend3.jpeg'
import img4 from '../assets/recommend4.jpeg'
import img5 from '../assets/recommend5.jpeg'
import img6 from '../assets/recommend6.jpeg'

const forums = [
  { id: 1, img: img1, title: '双龙潭环线论坛' },
  { id: 2, img: img2, title: '哈巴黑海小环线论坛' },
  { id: 3, img: img3, title: '梅里北坡论坛' },
  { id: 4, img: img4, title: '鹿角梁论坛' },
  { id: 5, img: img5, title: '大轿顶论坛' },
  { id: 6, img: img6, title: '老药山论坛' }
]

const router = useRouter()
function goToForum(id) {
  router.push({ name: 'forum-detail', params: { id } })
}
</script>

<style scoped>
.community-bg { background: #eaf7fa; min-height: 100vh; }
.navbar { display: flex; gap: 2rem; background: #fff; padding: 1rem 2rem; border-bottom: 1px solid #e0e0e0; align-items: center; }
.navbar-right { margin-left: auto; }
.login-link { color: #1abc9c; font-weight: bold; }
.navbar a { color: #222; text-decoration: none; font-weight: bold; font-size: 1rem; transition: color 0.2s; }
.navbar a.active, .navbar a.router-link-exact-active { color: #1abc9c; }
.main-content { max-width: 1100px; margin: 2.5rem auto; background: #fff; border-radius: 16px; box-shadow: 0 2px 12px 0 rgba(60,120,180,0.08); padding: 2.5rem 2rem; }
.forum-cards { display: grid; grid-template-columns: repeat(3, 1fr); gap: 2rem; }
.forum-card { background: #f8fafc; border-radius: 12px; box-shadow: 0 2px 8px 0 rgba(60,120,180,0.04); padding: 1rem; display: flex; flex-direction: column; align-items: center; }
.forum-img { width: 100%; height: 140px; object-fit: cover; border-radius: 8px; margin-bottom: 0.8rem; }
.forum-caption { color: #222; font-size: 1rem; text-align: center; }
</style>
