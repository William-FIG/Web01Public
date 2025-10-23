<template>
  <div class="personal-center">
    <!-- 顶部信息栏 -->
    <div class="info-section">
      <div class="avatar-section">
        <img :src="userAvatar" alt="用户头像" class="avatar" />
        <div class="avatar-upload-hint">点击更换头像</div>
      </div>
      
      <div class="user-info">
        <h2 class="user-name">{{ user.username }}</h2>
        <div class="user-badge">
          <span class="badge">{{ user.role === 'admin' ? '管理员' : '普通用户' }}</span>
        </div>
        <p class="user-phone">手机号: {{ user.phone || '未填写' }} <span class="verified"><i class="fas fa-check-circle"></i> 已验证</span></p>
        <div class="user-stats">
          <div class="stat-item">
            <i class="fas fa-calendar-alt"></i> 注册时间: {{ registerDate }}
          </div>
          <div class="stat-item">
            <i class="fas fa-route"></i> 上传{{ uploadedRoutes.length }}条路线
      </div>
          <div class="stat-item">
            <i class="fas fa-calendar-check"></i> 参与{{ joinedActivities.length }}次活动
      </div>
        </div>
      </div>
        </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧导航菜单 -->
      <div class="sidebar">
        <ul class="nav-menu">
          <li v-for="item in navItems" :key="item.id">
            <a 
              :class="['nav-link', { active: activeTab === item.id }]" 
              @click="switchTab(item.id)"
            >
              <i :class="item.icon"></i>
              {{ item.title }}
            </a>
          </li>
        </ul>
      </div>
      
      <!-- 右侧内容区 -->
      <div class="content-area">
        <!-- 我的路线 -->
        <div v-if="activeTab === 'routes'" class="tab-content">
          <div class="section-header">
            <h2 class="section-title">收藏的路线</h2>
          </div>
          
          <div class="route-grid">
            <div v-for="item in favoriteRoutes" :key="item.id" class="route-card" @click="goToRouteDetail(item)">
              <div class="route-image">
                <img v-if="item.thumbnailUrl" :src="item.thumbnailUrl" alt="路线图片" />
                <div v-else class="placeholder-image">
                  <i class="fas fa-route"></i>
                </div>
              </div>
              <div class="route-info">
                <div class="route-header">
                  <h3 class="route-name">{{ item.name || item.displayName }}</h3>
                  <span class="route-status">已收藏</span>
                </div>
                <div class="route-meta">
                  <span class="meta-item">
                    <i class="fas fa-map-marker-alt"></i> {{ item.city || '未知城市' }}
                  </span>
                  <span class="meta-item">
                    <i class="fas fa-ruler"></i> {{ item.length || '未知长度' }}
                  </span>
                  <span class="meta-item">
                    <i class="fas fa-clock"></i> {{ formatDate(item.createTime) }}
                  </span>
                </div>
                <div class="route-actions">
                  <button class="route-btn primary">查看详情</button>
                  <button class="route-btn secondary" @click.stop="removeFavorite(item.id)">
                    <i class="fas fa-heart-broken"></i> 取消收藏
                  </button>
                </div>
              </div>
            </div>
            <div v-if="favoriteRoutes.length === 0" class="empty-state">
              <i class="fas fa-heart"></i>
              <p>暂无收藏路线</p>
              <p class="empty-desc">去发现页面收藏您喜欢的路线吧</p>
            </div>
          </div>
        </div>

        <!-- 我的活动 -->
        <div v-if="activeTab === 'activities'" class="tab-content">
          <div class="section-header">
            <h2 class="section-title">我的活动</h2>
          </div>
          
          <!-- 已参与活动 -->
          <div class="activity-section">
            <h3 class="subsection-title">
              <i class="fas fa-calendar-plus"></i> 已参与活动
            </h3>
            <div class="activity-grid">
              <div v-for="item in joinedActivities" :key="item.id" class="activity-card" @click="goToDetail(item)">
                <div class="activity-image">
                  <img v-if="item.img || item.routeImg" :src="item.img || item.routeImg" alt="活动图片" />
                  <div v-else class="placeholder-image">
                    <i class="fas fa-calendar"></i>
                  </div>
                </div>
                <div class="activity-info">
                  <h4 class="activity-title">{{ item.title }}</h4>
                  <div class="activity-meta">
                    <span class="meta-item">
                      <i class="fas fa-clock"></i> {{ item.time }}
                    </span>
                  </div>
                  <div class="activity-status active">已参与</div>
                </div>
              </div>
              <div v-if="joinedActivities.length === 0" class="empty-state">
                <i class="fas fa-calendar-check"></i>
                <p>暂无参与活动</p>
              </div>
            </div>
          </div>

          <!-- 已组织活动 -->
          <div class="activity-section">
            <h3 class="subsection-title">
              <i class="fas fa-users"></i> 已组织活动
            </h3>
            <div class="activity-grid">
              <div v-for="item in organizedActivities" :key="item.id" class="activity-card" @click="goToDetail(item)">
                <div class="activity-image">
                  <img v-if="item.img" :src="item.img" alt="活动图片" />
                  <div v-else class="placeholder-image">
                    <i class="fas fa-calendar"></i>
                  </div>
                </div>
                <div class="activity-info">
                  <h4 class="activity-title">{{ item.title }}</h4>
                  <div class="activity-meta">
                    <span class="meta-item">
                      <i class="fas fa-map-marker-alt"></i> {{ item.location || (item.route && item.route.displayName) || '未填写' }}
                    </span>
                    <span class="meta-item">
                      <i class="fas fa-clock"></i> {{ item.time }}
                    </span>
                  </div>
                  <div class="activity-status organizer">已组织</div>
                </div>
              </div>
              <div v-if="organizedActivities.length === 0" class="empty-state">
                <i class="fas fa-users"></i>
                <p>暂无组织活动</p>
          </div>
        </div>
      </div>
      </div>
      
        <!-- 我的视频 -->
        <div v-if="activeTab === 'videos'" class="tab-content">
          <div class="section-header">
            <h2 class="section-title">我的视频</h2>
          </div>

          <!-- 活动视频 -->
          <div class="video-section">
            <h3 class="subsection-title">
              <i class="fas fa-calendar-video"></i> 活动视频
            </h3>
            <div class="video-grid">
              <div class="empty-state">
                <i class="fas fa-video"></i>
                <p>暂无活动视频</p>
                <p class="empty-desc">参与活动后，相关的视频将在这里显示</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 账户设置 -->
        <div v-if="activeTab === 'settings'" class="tab-content">
          <div class="section-header">
            <h2 class="section-title">账户设置</h2>
          </div>
          
          <div class="settings-section">
            <h3 class="subsection-title">
              <i class="fas fa-user-circle"></i> 个人信息
            </h3>
            <div class="settings-form">
              <div class="form-group">
                <label>用户名</label>
                <input type="text" :value="user.username" disabled />
              </div>
              <div class="form-group">
                <label>手机号</label>
                <input type="text" :value="user.phone || '未填写'" disabled />
              </div>
              <div class="form-group">
                <label>邮箱</label>
                <input type="email" :value="user.email || '未填写'" disabled />
              </div>
            </div>
      </div>
      
          <div class="settings-section">
            <h3 class="subsection-title">
              <i class="fas fa-sign-out-alt"></i> 账户操作
            </h3>
            <div class="settings-actions">
              <button class="danger-btn" @click="logout">
                <i class="fas fa-sign-out-alt"></i> 退出登录
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import img1 from '../assets/recommend1.jpeg'

const router = useRouter()
const user = ref({ username: '', phone: '', email: '' })
const uploadedRoutes = ref([])
const favoriteRoutes = ref([])
const joinedActivities = ref([])
const organizedActivities = ref([])
const activeTab = ref('routes')
const userAvatar = ref(img1)
const registerDate = ref('2024-03-15')

const navItems = [
  { id: 'routes', title: '我的路线', icon: 'fas fa-route' },
  { id: 'activities', title: '我的活动', icon: 'fas fa-calendar-check' },
  { id: 'videos', title: '我的视频', icon: 'fas fa-video' },
  { id: 'settings', title: '账户设置', icon: 'fas fa-cog' }
]

function switchTab(tabId) {
  activeTab.value = tabId
}

function logout() {
  localStorage.removeItem('user')
  localStorage.removeItem('token')  
  window.dispatchEvent(new Event('user-changed'))
  router.push('/login')
}

function goToUpload() { router.push('/route-upload') }

function goToRouteDetail(item) {
  let kmlFileName = item.name
  if (item.xmlPath && item.xmlPath.trim() !== '') {
    const pathParts = item.xmlPath.split('/')
    kmlFileName = pathParts[pathParts.length - 1]
  } else if (!(item.name && item.name.includes('.'))) {
    alert('无法获取 KML 文件名，请检查数据')
    return
  }
  router.push({ name: 'route-detail', params: { kmlName: kmlFileName, id: item.id } })
}

async function fetchUploadedRoutes() {
  const userStr = localStorage.getItem('user')
  const token = localStorage.getItem('token')
  if (userStr && token) {
    const userObj = JSON.parse(userStr)
    const res1 = await fetch('/api/route/username/' + encodeURIComponent(userObj.username), {
      method: 'GET', headers: { 'Authorization': 'Bearer ' + token }
    })
    const data1 = await res1.json()
    uploadedRoutes.value = data1.data || []
  }
}

async function fetchFavoriteRoutes() {
  const userStr = localStorage.getItem('user')
  const token = localStorage.getItem('token')
  if (userStr && token) {
    try {
      const userObj = JSON.parse(userStr)
      const res = await fetch('/api/route/favorites/' + encodeURIComponent(userObj.username), {
        method: 'GET', 
        headers: { 'Authorization': 'Bearer ' + token }
      })
      const data = await res.json()
      if (data.code === 0) {
        favoriteRoutes.value = data.data || []
      } else {
        favoriteRoutes.value = []
      }
    } catch (error) {
      console.error('获取收藏路线失败:', error)
      favoriteRoutes.value = []
    }
  }
}

async function removeFavorite(routeId) {
  if (!confirm('确定要取消收藏这条路线吗？')) {
    return
  }
  
  const token = localStorage.getItem('token')
  if (token) {
    try {
      const res = await fetch(`/api/route/favorite/${routeId}`, {
        method: 'DELETE',
        headers: { 
          'Authorization': 'Bearer ' + token,
          'Content-Type': 'application/json'
        }
      })
      const data = await res.json()
      if (data.code === 0) {
        alert('取消收藏成功！')
        await fetchFavoriteRoutes() // 重新加载收藏列表
      } else {
        alert('取消收藏失败：' + data.msg)
      }
    } catch (error) {
      console.error('取消收藏失败:', error)
      alert('取消收藏失败，请重试')
    }
  }
}

function loadJoinedActivities() {
  joinedActivities.value = JSON.parse(localStorage.getItem('joinedActivities') || '[]')
}



function goToDetail(item) {
  if (!item.id) { alert('该活动数据不完整，无法查看详情'); return }
  const activityWithStatus = {
    ...item,
    title: item.title || item.name,
    status: getActivityStatus(item),
    organizers: item.organizers || [{ name: '张老师', phone: '13800000001' }],
    participants: item.participants || [{ name: '李明', phone: '13900000001' }],
    plan: item.plan || {
      title: item.title || item.name,
      time: item.time,
      activities: '徒步、摄影、野餐',
      process: '集合→徒步→休息→返回',
      notes: '请携带足够的水和食物，注意安全'
    }
  }
  let query = {}
  try { query.activity = JSON.stringify(activityWithStatus) } catch (e) {}
  router.push({ name: 'activity-detail', params: { id: item.id }, query })
}

function getActivityStatus(item) {
  const today = new Date()
  const dayStart = new Date(today.getFullYear(), today.getMonth(), today.getDate())
  const m = String(item.time || '').match(/\d{4}-\d{2}-\d{2}/)
  const d = m ? new Date(m[0]) : new Date(item.time)
  if (isNaN(d.getTime())) return '可报名'
  const activityDay = new Date(d.getFullYear(), d.getMonth(), d.getDate())
  if (activityDay.getTime() > dayStart.getTime()) return '可报名'
  if (activityDay.getTime() === dayStart.getTime()) return '进行中'
  return '结束'
}



function formatDate(dateString) { 
  if (!dateString) return ''; 
  const date = new Date(dateString); 
  return date.toLocaleString('zh-CN') 
}



onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) { Object.assign(user.value, JSON.parse(userStr)) }
  await fetchUploadedRoutes()
  await fetchFavoriteRoutes()
  loadJoinedActivities()
  organizedActivities.value = JSON.parse(localStorage.getItem('organizedActivities') || '[]')
  window.addEventListener('joined-activities-changed', loadJoinedActivities)
})

onUnmounted(() => {
  window.removeEventListener('joined-activities-changed', loadJoinedActivities)
})
</script>

<style scoped>
.personal-center {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  background: #f8fafc;
  min-height: 100vh;
}

/* 顶部信息栏 */
.info-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 2rem;
  margin-bottom: 2rem;
  display: flex;
  align-items: center;
  gap: 2rem;
}

.avatar-section {
  text-align: center;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #4CAF50;
  cursor: pointer;
  transition: transform 0.2s;
}

.avatar:hover {
  transform: scale(1.05);
}

.avatar-upload-hint {
  font-size: 0.875rem;
  color: #666;
  margin-top: 0.5rem;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 0.5rem;
}

.user-badge {
  margin-bottom: 1rem;
}

.badge {
  background: #e8f5e9;
  color: #2e7d32;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.875rem;
  font-weight: 500;
}

.user-phone {
  color: #666;
  margin-bottom: 1rem;
}

.verified {
  color: #4CAF50;
  margin-left: 0.5rem;
}

.user-stats {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.stat-item {
  background: #f5f5f5;
  padding: 0.5rem 1rem;
  border-radius: 9999px;
  font-size: 0.875rem;
  color: #666;
}

.stat-item i {
  margin-right: 0.25rem;
  color: #4CAF50;
}

/* 主内容区 */
.main-content {
  display: flex;
  gap: 2rem;
}

/* 侧边栏 */
.sidebar {
  width: 250px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
  height: fit-content;
  position: sticky;
  top: 2rem;
}

.nav-menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-menu li {
  margin-bottom: 0.5rem;
}

.nav-link {
  display: flex;
  align-items: center;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  color: #666;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.nav-link:hover {
  background: rgba(76, 175, 80, 0.1);
  color: #4CAF50;
}

.nav-link.active {
  background: rgba(76, 175, 80, 0.2);
  color: #4CAF50;
  font-weight: 500;
}

.nav-link i {
  margin-right: 0.75rem;
  width: 20px;
  text-align: center;
}

/* 内容区 */
.content-area {
  flex: 1;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 2rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.section-title {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
}

.action-buttons {
  display: flex;
  gap: 0.5rem;
}

.action-btn {
  background: #4CAF50;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.action-btn:hover {
  background: #3d8b40;
  transform: translateY(-1px);
}

/* 路线网格 */
.route-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.route-card {
  background: white;
  border-radius: 12px;
  border: 1px solid #e9ecef;
  transition: all 0.3s ease;
  cursor: pointer;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.route-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.route-image {
  width: 100%;
  height: 160px;
  overflow: hidden;
  position: relative;
}

.route-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.route-card:hover .route-image img {
  transform: scale(1.05);
}

.placeholder-image {
  width: 100%;
  height: 100%;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ccc;
  font-size: 2rem;
}

.route-info {
  padding: 1.5rem;
}

.route-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.route-name {
  font-size: 1.125rem;
  font-weight: bold;
  color: #333;
  margin: 0;
  flex: 1;
  margin-right: 1rem;
}

.route-status {
  background: #fff3cd;
  color: #856404;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 500;
  white-space: nowrap;
}

.route-meta {
  margin-bottom: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.meta-item {
  color: #666;
  font-size: 0.875rem;
  display: flex;
  align-items: center;
}

.meta-item i {
  margin-right: 0.5rem;
  color: #4CAF50;
  width: 16px;
  text-align: center;
}

.route-actions {
  display: flex;
  gap: 0.75rem;
}

.route-btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.route-btn.primary {
  background: #4CAF50;
  color: white;
  flex: 1;
  justify-content: center;
}

.route-btn.primary:hover {
  background: #3d8b40;
  transform: translateY(-1px);
}

.route-btn.secondary {
  background: #f8f9fa;
  color: #666;
  border: 1px solid #e9ecef;
}

.route-btn.secondary:hover {
  background: #e9ecef;
  color: #333;
}

/* 活动部分 */
.activity-section {
  margin-bottom: 3rem;
}

.subsection-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.subsection-title i {
  color: #4CAF50;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
}

.activity-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.activity-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.activity-image {
  position: relative;
  height: 160px;
  overflow: hidden;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder-image {
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ccc;
  font-size: 2rem;
}

.activity-info {
  padding: 1rem;
}

.activity-title {
  font-size: 1rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 0.5rem;
}

.activity-meta {
  margin-bottom: 0.5rem;
}

.activity-status {
  display: inline-block;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 500;
}

.activity-status.active {
  background: #e8f5e9;
  color: #2e7d32;
}

.activity-status.organizer {
  background: #e3f2fd;
  color: #1565c0;
}

/* 视频部分 */
.video-section {
  margin-bottom: 3rem;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
}



/* 设置部分 */
.settings-section {
  margin-bottom: 2rem;
}

.settings-form {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  font-weight: 500;
  color: #333;
  margin-bottom: 0.5rem;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 0.875rem;
}

.form-group input:disabled {
  background: #f5f5f5;
  color: #666;
}

.settings-actions {
  display: flex;
  gap: 1rem;
}

.danger-btn {
  background: #ef4444;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 6px;
  font-size: 0.875rem;
  cursor: pointer;
  transition: background 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.danger-btn:hover {
  background: #dc2626;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 3rem 1rem;
  color: #666;
  grid-column: 1 / -1;
}

.empty-state i {
  font-size: 3rem;
  color: #ccc;
  margin-bottom: 1rem;
}

.empty-state p {
  font-size: 1.125rem;
  margin-bottom: 1rem;
}

.empty-desc {
  font-size: 0.875rem;
  color: #999;
  margin-top: 0.5rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .personal-center {
    padding: 1rem;
  }
  
  .info-section {
    flex-direction: column;
    text-align: center;
  }
  
  .main-content {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    position: static;
  }
  
  .section-header {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }
  
  .action-buttons {
    flex-wrap: wrap;
  }
  
  .route-grid,
  .activity-grid,
  .video-grid {
    grid-template-columns: 1fr;
  }
  
  .user-stats {
    justify-content: center;
  }
}
</style>
