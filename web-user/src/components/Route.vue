<template>
  <div class="route-page">
    <!-- Banner轮播区域 -->
    <div class="banner-section">
      <div class="banner-content">
        <div class="banner-text">
          <h2 class="banner-title">探索精选徒步路线</h2>
          <p class="banner-subtitle">发现最适合亲子家庭的户外路线</p>
          <div class="banner-filters">
            <span class="filter-tag active">全部路线</span>
            <span class="filter-tag">自然探索</span>
            <span class="filter-tag">历史文化</span>
            <span class="filter-tag">亲子友好</span>
            <span class="filter-tag">新手推荐</span>
            <span class="filter-tag">风景优美</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 推荐路线板块 -->
      <section class="routes-section">
        <div class="section-header">
          <h2 class="section-title">推荐路线</h2>
          
          <!-- 筛选功能 -->
          <div class="filter-controls">
            <select class="filter-select">
              <option>全部城市</option>
              <option>北京</option>
              <option>上海</option>
              <option>广州</option>
              <option>深圳</option>
            </select>
            
            <select class="filter-select">
              <option>全部难度</option>
              <option>简单</option>
              <option>中等</option>
              <option>困难</option>
            </select>
            
            <select class="filter-select">
              <option>全部长度</option>
              <option>0-3公里</option>
              <option>3-8公里</option>
              <option>8公里以上</option>
            </select>
            
            <button class="btn-secondary">重置</button>
          </div>
        </div>
        
        <!-- 路线卡片轮播 -->
        <div class="carousel-container">
          <div v-if="loading" class="loading">
            <p>加载中...</p>
          </div>
          
          <div v-else-if="recommendRoutes.length === 0" class="no-routes">
            <p>暂无推荐路线</p>
            <button class="btn-primary" @click="goToUpload">上传路线</button>
          </div>
          
          <div v-else>
            <!-- 轮播页1 -->
            <div class="carousel-slide active" id="route-slide-1">
              <div 
                v-for="route in recommendRoutes.slice(0, 2)" 
                :key="route.id" 
                class="route-card"
              >
                <div class="route-layout">
                  <div class="route-image-section">
                    <div class="route-image">
                      <img 
                        :src="getRouteImage(route)" 
                        :alt="route.displayName"
                        @error="handleImageError"
                      >
                      <div :class="['difficulty-badge', getDifficultyClass(route.difficulty)]">
                        {{ route.difficulty || '简单' }}
                      </div>
                      <div class="play-button">
                        <i class="fas fa-play"></i>
                      </div>
                    </div>
                  </div>
                  <div class="route-content-section">
                    <h3 class="route-title">{{ route.displayName }}</h3>
                    
                    <div class="route-meta">
                      <div class="meta-item">
                        <i class="fas fa-route"></i>
                        <span>总长度: {{ route.length || 0 }}公里</span>
                      </div>
                      <div class="meta-item">
                        <i class="far fa-calendar-alt"></i>
                        <span>适合月份: {{ route.season || '全年' }}</span>
                      </div>
                      <div class="meta-item">
                        <i class="fas fa-map-marker-alt"></i>
                        <span>城市: {{ route.city || '未知' }}</span>
                      </div>
                    </div>
                    
                    <div class="route-tags">
                      <span 
                        v-for="tag in getRouteTags(route.tags)" 
                        :key="tag"
                        :class="['tag', getTagClass(tag)]"
                      >
                        {{ tag }}
                      </span>
                    </div>
                    
                    <p class="route-description">
                      {{ route.description || '暂无描述' }}
                    </p>
                    
                    <div class="route-actions">
                      <button class="btn-primary">
                        <i class="fas fa-bell"></i> 订阅
                      </button>
                      <button 
                        class="btn-secondary" 
                        @click="goToRouteDetail(route.displayName, route.difficulty, route.length + '公里', route.season, route.id)"
                      >
                        查看完整路线
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 轮播页2 -->
            <div class="carousel-slide" id="route-slide-2" v-if="recommendRoutes.length > 2">
              <div 
                v-for="route in recommendRoutes.slice(2, 4)" 
                :key="route.id" 
                class="route-card"
              >
                <div class="route-layout">
                  <div class="route-image-section">
                    <div class="route-image">
                      <img 
                        :src="getRouteImage(route)" 
                        :alt="route.displayName"
                        @error="handleImageError"
                      >
                      <div :class="['difficulty-badge', getDifficultyClass(route.difficulty)]">
                        {{ route.difficulty || '简单' }}
                      </div>
                      <div class="play-button">
                        <i class="fas fa-play"></i>
                      </div>
                    </div>
                  </div>
                  <div class="route-content-section">
                    <h3 class="route-title">{{ route.displayName }}</h3>
                    
                    <div class="route-meta">
                      <div class="meta-item">
                        <i class="fas fa-route"></i>
                        <span>总长度: {{ route.length || 0 }}公里</span>
                      </div>
                      <div class="meta-item">
                        <i class="far fa-calendar-alt"></i>
                        <span>适合月份: {{ route.season || '全年' }}</span>
                      </div>
                      <div class="meta-item">
                        <i class="fas fa-map-marker-alt"></i>
                        <span>城市: {{ route.city || '未知' }}</span>
                      </div>
                    </div>
                    
                    <div class="route-tags">
                      <span 
                        v-for="tag in getRouteTags(route.tags)" 
                        :key="tag"
                        :class="['tag', getTagClass(tag)]"
                      >
                        {{ tag }}
                      </span>
                    </div>
                    
                    <p class="route-description">
                      {{ route.description || '暂无描述' }}
                    </p>
                    
                    <div class="route-actions">
                      <button class="btn-primary">
                        <i class="fas fa-bell"></i> 订阅
                      </button>
                      <button 
                        class="btn-secondary" 
                        @click="goToRouteDetail(route.displayName, route.difficulty, route.length + '公里', route.season, route.id)"
                      >
                        查看完整路线
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 轮播按钮 -->
          <button class="carousel-btn prev" @click="changeRouteSlide(-1)">
            <i class="fas fa-chevron-left"></i>
          </button>
          <button class="carousel-btn next" @click="changeRouteSlide(1)">
            <i class="fas fa-chevron-right"></i>
          </button>
          
          <!-- 轮播指示器 -->
          <div class="carousel-indicators">
            <div class="scroll-indicator active" @click="goToRouteSlide(0)"></div>
            <div class="scroll-indicator" @click="goToRouteSlide(1)"></div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Route',
  data() {
    return {
      currentRouteSlide: 0,
      totalRouteSlides: 2,
      loading: true,
      recommendRoutes: []
    }
  },
  mounted() {
    this.loadRecommendRoutes()
    this.setupDragRoute()
  },
  methods: {
    // 加载推荐路线
    async loadRecommendRoutes() {
      try {
        const token = localStorage.getItem('token')
        if (!token) {
          console.error('未登录')
          return
        }
        
        const res = await fetch('/api/route/recommend', {
          headers: {
            'Authorization': 'Bearer ' + token
          }
        })
        
        const data = await res.json()
        if (data.code === 0) {
          this.recommendRoutes = data.data || []
        } else {
          console.error('获取推荐路线失败:', data.msg)
        }
      } catch (error) {
        console.error('加载推荐路线出错:', error)
      } finally {
        this.loading = false
      }
    },
    
    // 获取路线图片
    getRouteImage(route) {
      if (route.thumbnailUrl) {
        return route.thumbnailUrl
      }
      // 默认图片
      return 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400&h=300&fit=crop'
    },
    
    // 处理图片加载错误
    handleImageError(event) {
      event.target.src = 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400&h=300&fit=crop'
    },
    
    // 获取难度等级样式类
    getDifficultyClass(difficulty) {
      switch (difficulty) {
        case '简单':
          return 'difficulty-easy'
        case '中等':
          return 'difficulty-medium'
        case '困难':
          return 'difficulty-hard'
        default:
          return 'difficulty-easy'
      }
    },
    
    // 获取路线标签
    getRouteTags(tagsStr) {
      if (!tagsStr) return []
      try {
        return JSON.parse(tagsStr)
      } catch (e) {
        return []
      }
    },
    
    // 获取标签样式类
    getTagClass(tag) {
      if (tag.includes('亲子') || tag.includes('友好')) {
        return 'tag-family'
      } else if (tag.includes('历史') || tag.includes('文化')) {
        return 'tag-history'
      } else {
        return 'tag-nature'
      }
    },
    
    // 跳转到路线上传页面
    goToUpload() {
      this.$router.push('/route-upload')
    },
    
    // 跳转到路线详情页
    goToRouteDetail(title, difficulty, length, season, routeId) {
      this.$router.push({
        name: 'route-detail',
        params: {
          kmlName: title,
          id: routeId || '1'
        },
        query: {
          title: title,
          difficulty: difficulty,
          length: length,
          season: season
        }
      })
    },
    // 轮播相关方法
    changeRouteSlide(direction) {
      this.currentRouteSlide += direction
      
      if (this.currentRouteSlide >= this.totalRouteSlides) {
        this.currentRouteSlide = 0
      } else if (this.currentRouteSlide < 0) {
        this.currentRouteSlide = this.totalRouteSlides - 1
      }
      
      this.showRouteSlide(this.currentRouteSlide)
    },
    goToRouteSlide(index) {
      this.currentRouteSlide = index
      this.showRouteSlide(this.currentRouteSlide)
    },
    showRouteSlide(index) {
      // 隐藏所有轮播页
      const slides = document.querySelectorAll('[id^="route-slide-"]')
      slides.forEach(slide => {
        slide.classList.remove('active')
        slide.style.transform = 'translateX(0)'
      })
      
      // 显示当前轮播页
      const currentSlide = document.getElementById(`route-slide-${index + 1}`)
      if (currentSlide) {
        currentSlide.classList.add('active')
        currentSlide.style.transform = 'translateX(0)'
      }
      
      // 更新指示器
      const indicators = document.querySelectorAll('.scroll-indicator')
      indicators.forEach((indicator, i) => {
        indicator.classList.toggle('active', i === index)
      })
    },
    setupDragRoute() {
      const container = document.querySelector('.carousel-container')
      if (!container) return
      
      let isDragging = false
      let startPosX = 0
      let currentTranslate = 0
      let prevTranslate = 0
      
      container.addEventListener('mousedown', (e) => {
        isDragging = true
        startPosX = e.clientX
        prevTranslate = currentTranslate
        container.style.cursor = 'grabbing'
      })
      
      container.addEventListener('mousemove', (e) => {
        if (!isDragging) return
        
        const currentPosX = e.clientX
        const diffX = currentPosX - startPosX
        currentTranslate = prevTranslate + diffX
        
        // 实时更新轮播图位置
        const activeSlide = container.querySelector('.carousel-slide.active')
        if (activeSlide) {
          activeSlide.style.transition = 'none'
          activeSlide.style.transform = `translateX(${currentTranslate}px)`
        }
      })
      
      container.addEventListener('mouseup', () => {
        if (!isDragging) return
        
        isDragging = false
        container.style.cursor = 'grab'
        
        // 计算移动距离，决定是否切换
        const movedBy = currentTranslate - prevTranslate
        
        if (movedBy < -100 && this.currentRouteSlide < this.totalRouteSlides - 1) {
          // 向左拖动，切换下一张
          this.changeRouteSlide(1)
        } else if (movedBy > 100 && this.currentRouteSlide > 0) {
          // 向右拖动，切换上一张
          this.changeRouteSlide(-1)
        }
        
        // 重置位置
        const activeSlide = container.querySelector('.carousel-slide.active')
        if (activeSlide) {
          activeSlide.style.transition = 'transform 0.3s ease-out'
          activeSlide.style.transform = 'translateX(0)'
        }
        
        currentTranslate = 0
        prevTranslate = 0
      })
      
      container.addEventListener('mouseleave', () => {
        if (isDragging) {
          isDragging = false
          container.style.cursor = 'grab'
          
          // 重置位置
          const activeSlide = container.querySelector('.carousel-slide.active')
          if (activeSlide) {
            activeSlide.style.transition = 'transform 0.3s ease-out'
            activeSlide.style.transform = 'translateX(0)'
          }
          
          currentTranslate = 0
          prevTranslate = 0
        }
      })
    }
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;700&display=swap');

.route-page {
  font-family: 'Noto Sans SC', sans-serif;
  background-color: #f8fafc;
  color: #333333;
  min-height: 100vh;
  margin: 0;
  padding: 0;
}

/* Banner区域 */
.banner-section {
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.3) 0%, rgba(0, 0, 0, 0.4) 100%);
  height: 300px;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: -60px; /* 与导航栏无缝连接 */
  padding-top: 60px; /* 补偿导航栏高度 */
}

.banner-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=1200&h=300&fit=crop') center/cover;
  opacity: 0.8;
}

.banner-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: white;
  max-width: 800px;
  padding: 0 2rem;
}

.banner-title {
  font-size: 2.5rem;
  font-weight: bold;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.banner-subtitle {
  font-size: 1rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.banner-filters {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 1rem;
}

.filter-tag {
  display: inline-block;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 500;
  background-color: rgba(255, 255, 255, 0.9);
  color: #333;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.filter-tag:hover {
  background-color: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
}

.filter-tag.active {
  background-color: #FF9800;
  color: white;
  border-color: #FF9800;
}

/* 主要内容区域 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 3rem 2rem;
}

/* 路线板块 */
.routes-section {
  margin-bottom: 4rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.section-title {
  font-size: 2rem;
  font-weight: bold;
  color: #1f2937;
  margin: 0;
}

.filter-controls {
  display: flex;
  gap: 1rem;
  align-items: center;
  flex-wrap: wrap;
}

.filter-select {
  padding: 0.5rem 1rem;
  border: 1px solid #d1d5db;
  border-radius: 9999px;
  font-size: 0.875rem;
  background: white;
  color: #374151;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-select:focus {
  outline: none;
  border-color: #4CAF50;
  box-shadow: 0 0 0 3px rgba(76, 175, 80, 0.1);
}

/* 轮播容器样式 */
.carousel-container {
  position: relative;
  overflow: visible;
  padding: 0 50px;
  cursor: grab;
  user-select: none;
}

.carousel-container:active {
  cursor: grabbing;
}

.carousel-slide {
  display: none;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  transition: transform 0.3s ease-out;
}

.carousel-slide.active {
  display: grid;
}

/* 轮播按钮样式 */
.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.9);
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  z-index: 10;
}

.carousel-btn:hover {
  background-color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.carousel-btn.prev {
  left: 0;
}

.carousel-btn.next {
  right: 0;
}

.carousel-btn i {
  color: #666;
  font-size: 16px;
}

/* 加载和空状态样式 */
.loading,
.no-routes {
  text-align: center;
  padding: 3rem;
  color: #6b7280;
}

.loading p,
.no-routes p {
  font-size: 1.125rem;
  margin-bottom: 1rem;
}

.no-routes .btn-primary {
  margin-top: 1rem;
}

/* 轮播指示器样式 */
.carousel-indicators {
  display: flex;
  justify-content: center;
  gap: 0.5rem;
  margin-top: 1.5rem;
}

.scroll-indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.2);
  cursor: pointer;
  transition: all 0.3s ease;
}

.scroll-indicator:hover {
  background-color: rgba(0, 0, 0, 0.3);
}

.scroll-indicator.active {
  background-color: #4CAF50;
  transform: scale(1.2);
}

/* 路线卡片样式 */
.route-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  width: 100%;
}

.route-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.route-layout {
  display: flex;
  flex-direction: row;
}

.route-image-section {
  width: 50%;
  position: relative;
}

.route-image {
  position: relative;
  height: 100%;
  min-height: 300px;
  overflow: hidden;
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

.play-button {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 50px;
  height: 50px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s ease;
  cursor: pointer;
}

.route-card:hover .play-button {
  opacity: 1;
}

.play-button i {
  color: #4CAF50;
  font-size: 18px;
}

.difficulty-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  color: white;
}

.difficulty-easy {
  background-color: #4CAF50;
}

.difficulty-medium {
  background-color: #FF9800;
}

.difficulty-hard {
  background-color: #F44336;
}

.route-content-section {
  width: 50%;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.route-title {
  font-size: 1.5rem;
  font-weight: bold;
  color: #1f2937;
  margin-bottom: 1rem;
  line-height: 1.3;
}

.route-meta {
  margin-bottom: 1rem;
}

.meta-item {
  display: flex;
  align-items: center;
  color: #6b7280;
  font-size: 0.875rem;
  margin-bottom: 0.5rem;
}

.meta-item i {
  margin-right: 0.5rem;
  color: #4CAF50;
  width: 16px;
}

.route-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.tag {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.tag-nature {
  background-color: #E8F5E9;
  color: #2E7D32;
}

.tag-history {
  background-color: #F3E5F5;
  color: #7B1FA2;
}

.tag-family {
  background-color: #E3F2FD;
  color: #1565C0;
}

.route-description {
  color: #6b7280;
  font-size: 0.875rem;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  flex-grow: 1;
}

.route-actions {
  display: flex;
  gap: 0.75rem;
}

/* 按钮样式 */
.btn-primary {
  background-color: #4CAF50;
  color: white;
  border: none;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex: 1;
  justify-content: center;
}

.btn-primary:hover {
  background-color: #3d8b40;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.btn-secondary {
  border: 1px solid #6b7280;
  color: #6b7280;
  background: white;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex: 1;
  justify-content: center;
}

.btn-secondary:hover {
  border-color: #4CAF50;
  color: #4CAF50;
  transform: translateY(-2px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner-title {
    font-size: 1.5rem;
  }
  
  .banner-subtitle {
    font-size: 0.875rem;
  }
  
  .main-content {
    padding: 2rem 1rem;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .filter-controls {
    width: 100%;
    justify-content: flex-start;
  }
  
  .carousel-slide {
    grid-template-columns: 1fr;
  }
  
  .route-layout {
    flex-direction: column;
  }
  
  .route-image-section,
  .route-content-section {
    width: 100%;
  }
  
  .route-image {
    min-height: 200px;
  }
  
  .carousel-container {
    padding: 0 20px;
  }
  
  .banner-filters {
    gap: 0.5rem;
  }
  
  .filter-tag {
    font-size: 0.625rem;
    padding: 0.375rem 0.75rem;
  }
}

@media (max-width: 480px) {
  .banner-title {
    font-size: 1.25rem;
  }
  
  .section-title {
    font-size: 1.5rem;
  }
  
  .route-actions {
    flex-direction: column;
  }
  
  .btn-primary,
  .btn-secondary {
    width: 100%;
  }
}
</style>
