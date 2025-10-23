<template>
  <div class="create-route-container">
    <div class="header">
      <h2 class="page-title">选择路线</h2>
      <button class="back-btn" @click="goBack">返回</button>
    </div>

    <!-- 选择路线区域 -->
    <div class="selection-section">
      <!-- 第一栏：选择个人路线 -->
      <div class="selection-card">
        <div class="card-header">
          <h3>我的路线</h3>
          <p class="card-desc">选择您已上传的个人路线</p>
        </div>
        <div class="route-list">
          <div 
            v-for="route in uploadedRoutes" 
            :key="route.id" 
            class="route-item"
            :class="{ selected: selectedRoute?.id === route.id }"
            @click="selectRoute(route)"
          >
            <img :src="getRouteThumb(route)" class="route-thumb" alt="thumb" />
            <div class="route-info">
              <div class="route-name">{{ route.displayName }}</div>
              <div class="route-meta">上传时间: {{ formatDate(route.createTime) }}</div>
            </div>
            <button class="select-btn">选择</button>
          </div>
          <div v-if="uploadedRoutes.length === 0" class="no-routes">
            <p>暂无个人路线</p>
            <button class="upload-btn" @click="goToUpload">上传路线</button>
          </div>
        </div>
      </div>

      <!-- 第二栏：搜索所有路线 -->
      <div class="selection-card">
        <div class="card-header">
          <h3>搜索路线</h3>
          <p class="card-desc">搜索所有用户上传的路线</p>
        </div>
        <div class="search-box">
          <input 
            v-model="searchKeyword" 
            @input="searchRoutes"
            placeholder="输入路线名称或地点搜索..."
            class="search-input"
          />
          <button class="search-btn" @click="searchRoutes">搜索</button>
        </div>
        <div class="route-list">
          <div 
            v-for="route in searchResults" 
            :key="route.id" 
            class="route-item"
            :class="{ selected: selectedRoute?.id === route.id }"
            @click="selectRoute(route)"
          >
            <img :src="getRouteThumb(route)" class="route-thumb" alt="thumb" />
            <div class="route-info">
              <div class="route-name">{{ route.displayName }}</div>
              <div class="route-meta">
                上传者: {{ route.username }} | 时间: {{ formatDate(route.createTime) }}
              </div>
            </div>
            <button class="select-btn">选择</button>
          </div>
          <div v-if="searchResults.length === 0 && searchKeyword" class="no-results">
            <p>未找到相关路线</p>
          </div>
          <div v-if="!searchKeyword && searchResults.length === 0" class="no-search">
            <p>暂无可显示的路线</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 已选择路线预览 -->
    <div v-if="selectedRoute" class="preview-section">
      <h3>已选择路线</h3>
      <div class="selected-route-preview">
        <div class="route-header">
          <h4>{{ selectedRoute.displayName }}</h4>
          <div class="route-meta">
            上传者: {{ selectedRoute.username || '我' }} | 
            时间: {{ formatDate(selectedRoute.createTime) }}
          </div>
        </div>
        <div class="route-map">
          <RouteDetail :kmlName="selectedRoute.name" :editable="false" />
        </div>
        <div class="route-actions">
          <button class="confirm-btn" @click="confirmRoute">确认选择此路线</button>
          <button class="change-btn" @click="selectedRoute = null">重新选择</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import RouteDetail from './RouteDetail.vue'
import img1 from '../assets/recommend1.jpeg'
import img2 from '../assets/recommend2.jpeg'
import img3 from '../assets/recommend3.jpeg'
import img4 from '../assets/recommend4.jpeg'
import img5 from '../assets/recommend5.jpeg'
import img6 from '../assets/recommend6.jpeg'

export default {
  components: { RouteDetail },
  data() {
    return {
      uploadedRoutes: [],
      searchResults: [],
      selectedRoute: null,
      searchKeyword: '',
      allRoutes: [], // 存储所有路线数据
      thumbs: [img1, img2, img3, img4, img5, img6]
    }
  },
  mounted() {
    this.loadUploadedRoutes()
    this.loadAllRoutes()
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    },
    goBack() {
      this.$router.push('/activity')
    },
    goToUpload() {
      this.$router.push('/route-upload')
    },
    async loadUploadedRoutes() {
      const userStr = localStorage.getItem('user')
      const token = localStorage.getItem('token')
      if (userStr && token) {
        try {
          const userObj = JSON.parse(userStr)
          const res = await fetch('/api/route/username/' + encodeURIComponent(userObj.username), {
            method: 'GET',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          this.uploadedRoutes = data.data || []
        } catch (error) {
          console.error('获取上传路线失败:', error)
          this.uploadedRoutes = []
        }
      }
    },
    async loadAllRoutes() {
      const token = localStorage.getItem('token')
      try {
        if (token) {
          const res = await fetch('/api/route/all', {
            method: 'GET',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          this.allRoutes = Array.isArray(data.data) ? data.data : []
        } else {
          this.allRoutes = []
        }
      } catch (error) {
        console.error('获取所有路线失败:', error)
        this.allRoutes = []
      } finally {
        // 无搜索词时默认显示全部路线
        if (!this.searchKeyword) {
          this.searchResults = [...this.allRoutes]
        }
      }
    },
    searchRoutes() {
      const keyword = (this.searchKeyword || '').trim().toLowerCase()
      if (!keyword) {
        // 显示全部
        this.searchResults = [...this.allRoutes]
        return
      }
      
      this.searchResults = this.allRoutes.filter(route => {
        const name = (route.displayName || '').toLowerCase()
        const user = (route.username || '').toLowerCase()
        return name.includes(keyword) || user.includes(keyword)
      })
    },
    getRouteThumb(route) {
      // 优先使用后端返回的缩略图/图片
      if (route.thumbnailUrl) return route.thumbnailUrl
      if (route.img) return route.img
      // 根据id/name稳定选取一张占位图
      const key = route.id || route.name || 0
      const idx = Math.abs(String(key).split('').reduce((s, c) => s + c.charCodeAt(0), 0)) % this.thumbs.length
      return this.thumbs[idx]
    },
    selectRoute(route) {
      this.selectedRoute = route
    },
    confirmRoute() {
      if (!this.selectedRoute) {
        alert('请先选择一条路线')
        return
      }
      
      // 跳转到create-activity并传递路线参数
      this.$router.push({
        path: '/create-activity',
        query: { route: JSON.stringify(this.selectedRoute) }
      })
    }
  }
}
</script>

<style scoped>
.create-route-container {
  max-width: 1200px;
  margin: 2rem auto;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  padding: 2rem;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #1abc9c;
}

.page-title {
  font-size: 2rem;
  color: #1abc9c;
  margin: 0;
}

.back-btn {
  background: #6366f1;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.7rem 1.5rem;
  cursor: pointer;
  font-size: 1rem;
}

.back-btn:hover {
  background: #5856eb;
}

.selection-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
  margin-bottom: 3rem;
}

.selection-card {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(60,120,180,0.04);
}

.card-header {
  margin-bottom: 1.5rem;
}

.card-header h3 {
  color: #1abc9c;
  font-size: 1.3rem;
  margin-bottom: 0.5rem;
}

.card-desc {
  color: #666;
  font-size: 0.9rem;
  margin: 0;
}

.search-box {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.search-input {
  flex: 1;
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
}

.search-input:focus {
  outline: none;
  border-color: #1abc9c;
}

.search-btn {
  background: #1abc9c;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.8rem 1.5rem;
  cursor: pointer;
  font-size: 1rem;
}

.search-btn:hover {
  background: #16a085;
}

.route-list {
  max-height: 420px;
  overflow-y: auto;
}

.route-item {
  display: flex;
  gap: 0.8rem;
  align-items: center;
  padding: 0.8rem;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 1rem;
  cursor: pointer;
  transition: all 0.2s;
}

.route-item:hover {
  background: #fff;
  box-shadow: 0 2px 8px rgba(60,120,180,0.08);
}

.route-item.selected {
  background: #e8f5e8;
  border-color: #1abc9c;
}

.route-thumb {
  width: 72px;
  height: 48px;
  object-fit: cover;
  border-radius: 6px;
  flex-shrink: 0;
}

.route-info {
  flex: 1;
}

.route-name {
  font-weight: bold;
  color: #333;
  margin-bottom: 0.3rem;
}

.route-meta {
  font-size: 0.9rem;
  color: #666;
}

.select-btn {
  background: #1abc9c;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 0.5rem 1rem;
  cursor: pointer;
  font-size: 0.9rem;
}

.select-btn:hover {
  background: #16a085;
}

.no-routes,
.no-results,
.no-search {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.upload-btn {
  background: #6366f1;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 0.5rem 1rem;
  cursor: pointer;
  margin-top: 1rem;
}

.upload-btn:hover {
  background: #5856eb;
}

.preview-section {
  margin-top: 3rem;
  padding-top: 2rem;
  border-top: 1px solid #eee;
}

.preview-section h3 {
  color: #2c3e50;
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
}

.selected-route-preview {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(60,120,180,0.04);
}

.route-header {
  margin-bottom: 1rem;
}

.route-header h4 {
  color: #1abc9c;
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
}

.route-map {
  margin-bottom: 1.5rem;
  border-radius: 8px;
  overflow: hidden;
}

.route-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.confirm-btn,
.change-btn {
  padding: 0.8rem 2rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: background 0.2s;
}

.confirm-btn {
  background: #28a745;
  color: #fff;
}

.confirm-btn:hover {
  background: #218838;
}

.change-btn {
  background: #6c757d;
  color: #fff;
}

.change-btn:hover {
  background: #5a6268;
}

@media (max-width: 768px) {
  .create-route-container {
    padding: 1rem;
    margin: 1rem;
  }
  
  .page-title {
    font-size: 1.5rem;
  }
  
  .selection-section {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  
  .search-box {
    flex-direction: column;
  }
  
  .route-actions {
    flex-direction: column;
  }
}
</style>
