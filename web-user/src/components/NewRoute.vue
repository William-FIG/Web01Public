<template>
  <div class="new-route-container">
    <div class="header">
      <h2 class="title">生成路线</h2>
      <button class="back-btn" @click="goBack">返回</button>
    </div>

    <!-- 选择路线区域 -->
    <div class="selection-section">
      <h3>选择路线</h3>
      
      <!-- 第一栏：选择个人路线 -->
      <div class="selection-card">
        <div class="card-header">
          <h4>个人路线</h4>
          <button class="select-btn" @click="showPersonalRoutes = true">选择个人路线</button>
        </div>
        <div v-if="selectedPersonalRoute" class="selected-route">
          <span>已选择: {{ selectedPersonalRoute.displayName }}</span>
          <button class="confirm-btn" @click="confirmPersonalRoute">确定选择</button>
        </div>
      </div>

      <!-- 第二栏：选择已有路线 -->
      <div class="selection-card">
        <div class="card-header">
          <h4>已有路线</h4>
          <button class="select-btn" @click="showAllRoutes = true">已有路线</button>
        </div>
        <div v-if="selectedAllRoute" class="selected-route">
          <span>已选择: {{ selectedAllRoute.displayName }}</span>
          <button class="confirm-btn" @click="confirmAllRoute">确定选择</button>
        </div>
      </div>
    </div>

    <!-- 编辑路线区域 -->
    <div v-if="currentRoute" class="edit-section">
      <h3>编辑路线</h3>
      <div class="route-info">
        <p><strong>路线名称:</strong> {{ currentRoute.displayName }}</p>
        <!-- <p>DEBUG: currentRoute = {{ currentRoute }}</p> -->
        <!-- <p><strong>文件名:</strong> {{ currentRoute.name }}</p> -->
      </div>
      <div class="map-container">
        <RouteDetail 
          :kmlName="currentRoute.name" 
          :editable="true"
          @route-updated="onRouteUpdated"
        />
      </div>
    </div>

    <!-- 确定生成活动按钮 -->
    <div class="action-section">
      <button 
        v-if="currentRoute" 
        class="generate-btn" 
        @click="generateActivity"
      >
        确定此路线生成活动
      </button>
    </div>

    <!-- 个人路线选择弹窗 -->
    <div v-if="showPersonalRoutes" class="modal-overlay" @click="showPersonalRoutes = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>选择个人路线</h3>
          <button class="close-btn" @click="showPersonalRoutes = false">×</button>
        </div>
        <div class="route-list">
          <div 
            v-for="route in personalRoutes" 
            :key="route.id" 
            class="route-item"
            :class="{ selected: selectedPersonalRoute?.id === route.id }"
            @click="selectPersonalRoute(route)"
          >
            <div class="route-info">
              <div class="route-name">{{ route.displayName }}</div>
              <div class="route-meta">上传时间: {{ formatDate(route.createTime) }}</div>
            </div>
            <button class="select-item-btn">选择</button>
          </div>
          <div v-if="personalRoutes.length === 0" class="no-routes">
            暂无个人路线，请先上传路线
          </div>
        </div>
      </div>
    </div>

    <!-- 所有路线选择弹窗 -->
    <div v-if="showAllRoutes" class="modal-overlay" @click="showAllRoutes = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>选择已有路线</h3>
          <button class="close-btn" @click="showAllRoutes = false">×</button>
        </div>
        <div class="route-list">
          <div 
            v-for="route in allRoutes" 
            :key="route.id" 
            class="route-item"
            :class="{ selected: selectedAllRoute?.id === route.id }"
            @click="selectAllRoute(route)"
          >
            <div class="route-info">
              <div class="route-name">{{ route.displayName }}</div>
              <div class="route-meta">上传者: {{ route.username }} | 时间: {{ formatDate(route.createTime) }}</div>
            </div>
            <button class="view-btn" @click.stop="viewRoute(route)">查看</button>
            <button class="select-item-btn">选择</button>
          </div>
          <div v-if="allRoutes.length === 0" class="no-routes">
            暂无路线
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import RouteDetail from './RouteDetail.vue'

export default {
  components: {
    RouteDetail
  },
  data() {
    return {
      showPersonalRoutes: false,
      showAllRoutes: false,
      personalRoutes: [],
      allRoutes: [],
      selectedPersonalRoute: null,
      selectedAllRoute: null,
      currentRoute: null
    }
  },
  async mounted() {
    await this.fetchPersonalRoutes()
    await this.fetchAllRoutes()
    
    // 检查是否有从RouteDetail.vue返回的选中路线
    const selectedRouteParam = this.$route.query.selectedRoute
    if (selectedRouteParam) {
      try {
        const routeData = JSON.parse(selectedRouteParam)
        this.currentRoute = routeData
        // 清除URL参数
        this.$router.replace({ path: '/new-route', query: {} })
      } catch (error) {
        console.error('解析选中路线数据失败:', error)
      }
    }
  },
  methods: {
    goBack() {
      this.$router.push('/activity')
    },
    
    async fetchPersonalRoutes() {
      try {
        const user = JSON.parse(localStorage.getItem('user') || '{}')
        const response = await fetch(`/api/route/username/${user.username}`)
        const data = await response.json()
        if (data.code === 0) {
          this.personalRoutes = data.data
        }
      } catch (error) {
        console.error('获取个人路线失败:', error)
      }
    },
    
    async fetchAllRoutes() {
      try {
        const token = localStorage.getItem('token')
        const response = await fetch('/api/route/approved', {
          method: 'GET',
          headers: { 
            'Authorization': 'Bearer ' + token 
          }
        })
        const data = await response.json()
        if (data.code === 0) {
          this.allRoutes = data.data
        }
      } catch (error) {
        console.error('获取已审核路线失败:', error)
      }
    },
    
    selectPersonalRoute(route) {
      this.selectedPersonalRoute = route
    },
    
    selectAllRoute(route) {
      this.selectedAllRoute = route
    },
    
    confirmPersonalRoute() {
      this.currentRoute = this.selectedPersonalRoute
      this.showPersonalRoutes = false
      this.selectedPersonalRoute = null
    },
    
    confirmAllRoute() {
      this.currentRoute = this.selectedAllRoute
      this.showAllRoutes = false
      this.selectedAllRoute = null
    },
    
    viewRoute(route) {
      this.$router.push({
        path: `/route-detail/${route.name}`,
        query: {
          from: 'newroute',
          id: route.id
        }
      })
    },
    
    onRouteUpdated(updatedRoute) {
      // 处理路线更新事件
      console.log('路线已更新:', updatedRoute)
    },
    
    generateActivity() {
      if (!this.currentRoute) {
        alert('请先选择路线')
        return
      }
      
      // 跳转回Activity.vue并传递路线信息
      this.$router.push({
        path: '/activity',
        query: {
          selectedRoute: JSON.stringify(this.currentRoute),
          mode: 'organizer'
        }
      })
    },
    
    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN')
    }
  }
}
</script>

<style scoped>
.new-route-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  background: #f8fafc;
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.title {
  font-size: 2rem;
  color: #1abc9c;
  margin: 0;
}

.back-btn {
  padding: 0.5rem 1rem;
  background: #6c757d;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.selection-section {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.selection-section h3 {
  color: #1abc9c;
  margin-bottom: 1.5rem;
}

.selection-card {
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 1.5rem;
  margin-bottom: 1rem;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.card-header h4 {
  margin: 0;
  color: #495057;
}

.select-btn {
  padding: 0.5rem 1rem;
  background: #1abc9c;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.selected-route {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #e8f5e8;
  padding: 1rem;
  border-radius: 6px;
}

.confirm-btn {
  padding: 0.5rem 1rem;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.edit-section {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.edit-section h3 {
  color: #1abc9c;
  margin-bottom: 1.5rem;
}

.route-info {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 6px;
  margin-bottom: 1rem;
}

.route-info p {
  margin: 0.5rem 0;
}

.map-container {
  height: 500px;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  overflow: hidden;
}

.action-section {
  text-align: center;
}

.generate-btn {
  padding: 1rem 2rem;
  background: #1abc9c;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(26, 188, 156, 0.3);
}

.generate-btn:hover {
  background: #16a085;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e9ecef;
}

.modal-header h3 {
  margin: 0;
  color: #1abc9c;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #6c757d;
}

.route-list {
  max-height: 60vh;
  overflow-y: auto;
  padding: 1rem;
}

.route-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  border: 1px solid #e9ecef;
  border-radius: 6px;
  margin-bottom: 0.5rem;
  cursor: pointer;
  transition: all 0.2s;
}

.route-item:hover {
  background: #f8f9fa;
}

.route-item.selected {
  background: #e8f5e8;
  border-color: #28a745;
}

.route-info {
  flex: 1;
}

.route-name {
  font-weight: bold;
  color: #495057;
}

.route-meta {
  font-size: 0.9rem;
  color: #6c757d;
  margin-top: 0.25rem;
}

.view-btn, .select-item-btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-left: 0.5rem;
}

.view-btn {
  background: #17a2b8;
  color: white;
}

.select-item-btn {
  background: #1abc9c;
  color: white;
}

.no-routes {
  text-align: center;
  color: #6c757d;
  padding: 2rem;
}
</style>
