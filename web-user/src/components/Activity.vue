<template>
  <div class="activity-page">
    <!-- Banner区域 -->
    <div class="banner-section">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="banner-title">发现精彩亲子活动</h1>
          <p class="banner-subtitle">与孩子一起探索自然，创造美好回忆</p>
        </div>
        <div class="banner-filters">
          <span class="filter-tag active">全部活动</span>
          <span class="filter-tag">自然探索</span>
          <span class="filter-tag">历史文化</span>
          <span class="filter-tag">亲子游戏</span>
          <span class="filter-tag">户外运动</span>
          <span class="filter-tag">科普教育</span>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 近期活动板块 -->
      <section class="activity-section">
        <div class="section-header">
          <h2 class="section-title">近期活动（未来7天）</h2>
          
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
              <option>全部日期</option>
              <option>近1周</option>
              <option>近1个月</option>
            </select>
            
            <select class="filter-select">
              <option>全部年龄</option>
              <option>3-6岁</option>
              <option>7-12岁</option>
              <option>13+岁</option>
            </select>
            
            <button class="btn-secondary">重置</button>
          </div>
        </div>
        
        <!-- 活动卡片轮播容器 -->
        <div class="carousel-container" v-if="upcomingActivities.length">
          <!-- 轮播页1 -->
          <div class="carousel-slide active" id="upcoming-slide-1">
            <div class="activity-card" v-for="(item, index) in upcomingActivities.slice(0, 2)" :key="item.id">
              <div class="status-label status-open">报名中</div>
              <img :src="item.img" class="activity-image" alt="活动图片" />
              
              <div class="activity-content">
                <div class="activity-header">
                  <h3 class="activity-title">{{ item.title }}</h3>
                  <span class="activity-location">{{ item.location }}</span>
                </div>
                
                <div class="activity-meta">
                  <div class="meta-item">
                    <i class="far fa-calendar-alt"></i>
                    <span>{{ item.time }}</span>
                  </div>
                  <div class="meta-item">
                    <i class="fas fa-child"></i>
                    <span>适合年龄: 5-12岁</span>
                  </div>
                </div>
                
                <div class="organizer-info">
                  <img src="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=32&h=32&fit=crop&crop=face" alt="组织者" class="organizer-avatar" />
                  <span class="organizer-name">{{ item.organizerName || '自然探索团队' }}</span>
                  <button class="contact-btn">
                    <i class="fas fa-phone-alt"></i>
                  </button>
                  <button class="contact-btn">
                    <i class="fab fa-weixin"></i>
                  </button>
                </div>
                
                <div class="progress-section">
                  <div class="progress-info">
                    <span>已报名: {{ item.currentParticipants || 0 }}/{{ item.maxParticipants || 30 }}人</span>
                    <span>{{ Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) }}%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) + '%' }"></div>
                  </div>
                </div>
                
                <p class="activity-description">在专业向导带领下，探索森林的奥秘，学习植物知识，体验户外生存技能，培养孩子的观察力和环保意识...</p>
                
                <button class="btn-primary" @click.stop="goToDetail(item)">
                  <i class="fas fa-info-circle"></i> 查看详情
                </button>
              </div>
            </div>
          </div>
          
          <!-- 轮播页2 -->
          <div class="carousel-slide" id="upcoming-slide-2" v-if="upcomingActivities.length > 2">
            <div class="activity-card" v-for="(item, index) in upcomingActivities.slice(2, 4)" :key="item.id">
              <div class="status-label status-open">报名中</div>
              <img :src="item.img" class="activity-image" alt="活动图片" />
              
              <div class="activity-content">
                <div class="activity-header">
                  <h3 class="activity-title">{{ item.title }}</h3>
                  <span class="activity-location">{{ item.location }}</span>
                </div>
                
                <div class="activity-meta">
                  <div class="meta-item">
                    <i class="far fa-calendar-alt"></i>
                    <span>{{ item.time }}</span>
                  </div>
                  <div class="meta-item">
                    <i class="fas fa-child"></i>
                    <span>适合年龄: 5-12岁</span>
                  </div>
                </div>
                
                <div class="organizer-info">
                  <img src="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=32&h=32&fit=crop&crop=face" alt="组织者" class="organizer-avatar" />
                  <span class="organizer-name">{{ item.organizerName || '自然探索团队' }}</span>
                  <button class="contact-btn">
                    <i class="fas fa-phone-alt"></i>
                  </button>
                  <button class="contact-btn">
                    <i class="fab fa-weixin"></i>
                  </button>
                </div>
                
                <div class="progress-section">
                  <div class="progress-info">
                    <span>已报名: {{ item.currentParticipants || 0 }}/{{ item.maxParticipants || 30 }}人</span>
                    <span>{{ Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) }}%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) + '%' }"></div>
                  </div>
                </div>
                
                <p class="activity-description">在专业向导带领下，探索森林的奥秘，学习植物知识，体验户外生存技能，培养孩子的观察力和环保意识...</p>
                
                <button class="btn-primary" @click.stop="goToDetail(item)">
                  <i class="fas fa-info-circle"></i> 查看详情
                </button>
              </div>
            </div>
          </div>
          
          <!-- 轮播页3 -->
          <div class="carousel-slide" id="upcoming-slide-3" v-if="upcomingActivities.length > 4">
            <div class="activity-card" v-for="(item, index) in upcomingActivities.slice(4, 6)" :key="item.id">
              <div class="status-label status-open">报名中</div>
              <img :src="item.img" class="activity-image" alt="活动图片" />
              
              <div class="activity-content">
                <div class="activity-header">
                  <h3 class="activity-title">{{ item.title }}</h3>
                  <span class="activity-location">{{ item.location }}</span>
                </div>
                
                <div class="activity-meta">
                  <div class="meta-item">
                    <i class="far fa-calendar-alt"></i>
                    <span>{{ item.time }}</span>
                  </div>
                  <div class="meta-item">
                    <i class="fas fa-child"></i>
                    <span>适合年龄: 5-12岁</span>
                  </div>
                </div>
                
                <div class="organizer-info">
                  <img src="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=32&h=32&fit=crop&crop=face" alt="组织者" class="organizer-avatar" />
                  <span class="organizer-name">{{ item.organizerName || '自然探索团队' }}</span>
                  <button class="contact-btn">
                    <i class="fas fa-phone-alt"></i>
                  </button>
                  <button class="contact-btn">
                    <i class="fab fa-weixin"></i>
                  </button>
                </div>
                
                <div class="progress-section">
                  <div class="progress-info">
                    <span>已报名: {{ item.currentParticipants || 0 }}/{{ item.maxParticipants || 30 }}人</span>
                    <span>{{ Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) }}%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) + '%' }"></div>
                  </div>
                </div>
                
                <p class="activity-description">在专业向导带领下，探索森林的奥秘，学习植物知识，体验户外生存技能，培养孩子的观察力和环保意识...</p>
                
                <button class="btn-primary" @click.stop="goToDetail(item)">
                  <i class="fas fa-info-circle"></i> 查看详情
                </button>
              </div>
            </div>
          </div>
          
          <!-- 轮播按钮 -->
          <button class="carousel-btn prev" @click="changeUpcomingSlide(-1)" v-if="totalUpcomingSlides > 1">
            <i class="fas fa-chevron-left"></i>
          </button>
          <button class="carousel-btn next" @click="changeUpcomingSlide(1)" v-if="totalUpcomingSlides > 1">
            <i class="fas fa-chevron-right"></i>
          </button>
          
          <!-- 轮播指示器 -->
          <div class="flex justify-center mt-6 mb-4" v-if="totalUpcomingSlides > 1">
            <div class="flex space-x-2" id="upcoming-indicators">
              <div 
                v-for="(slide, index) in totalUpcomingSlides" 
                :key="index"
                class="scroll-indicator" 
                :class="{ 'active': currentUpcomingSlide === index }"
                @click="goToUpcomingSlide(index)"
              ></div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <i class="fas fa-calendar-times"></i>
          <p>未来7天暂无活动</p>
        </div>
      </section>

      <!-- 搜索活动板块 -->
      <section class="activity-section">
        <div class="section-header">
          <h2 class="section-title">往期精彩活动</h2>
        </div>
        
        <div class="search-section">
          <div class="search-box">
            <input 
              v-model="searchQuery" 
              @input="filterSearchActivities" 
              class="search-input" 
              placeholder="输入活动名称/地点/时间进行搜索..." 
            />
            <button class="search-btn">
              <i class="fas fa-search"></i>
            </button>
          </div>
        </div>
        
        <div class="activity-grid">
          <div class="activity-card" v-for="item in filteredActivities" :key="item.id">
            <div class="status-label status-open">报名中</div>
            <img :src="item.img" class="activity-image" alt="活动图片" />
            
            <div class="activity-content">
              <div class="activity-header">
                <h3 class="activity-title">{{ item.title }}</h3>
                <span class="activity-location">{{ item.location }}</span>
              </div>
              
              <div class="activity-meta">
                <div class="meta-item">
                  <i class="far fa-calendar-alt"></i>
                  <span>{{ item.time }}</span>
                </div>
                <div class="meta-item">
                  <i class="fas fa-child"></i>
                  <span>适合年龄: 5-12岁</span>
                </div>
              </div>
              
              <div class="organizer-info">
                <img src="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=32&h=32&fit=crop&crop=face" alt="组织者" class="organizer-avatar" />
                <span class="organizer-name">{{ item.organizerName || '自然探索团队' }}</span>
                <button class="contact-btn">
                  <i class="fas fa-phone-alt"></i>
                </button>
                <button class="contact-btn">
                  <i class="fab fa-weixin"></i>
                </button>
              </div>
              
              <div class="progress-section">
                <div class="progress-info">
                  <span>已报名: {{ item.currentParticipants || 0 }}/{{ item.maxParticipants || 30 }}人</span>
                  <span>{{ Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) }}%</span>
                </div>
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: Math.round(((item.currentParticipants || 0) / (item.maxParticipants || 30)) * 100) + '%' }"></div>
                </div>
              </div>
              
              <p class="activity-description">在专业向导带领下，探索森林的奥秘，学习植物知识，体验户外生存技能，培养孩子的观察力和环保意识...</p>
              
              <button class="btn-primary" @click.stop="goToDetail(item)">
                <i class="fas fa-info-circle"></i> 查看详情
              </button>
            </div>
          </div>
          <div v-if="filteredActivities.length === 0" class="empty-state">
            <i class="fas fa-search"></i>
            <p>未找到匹配活动</p>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import img1 from '../assets/recommend1.jpeg'
import img2 from '../assets/recommend2.jpeg'
import img3 from '../assets/recommend3.jpeg'
import img4 from '../assets/recommend4.jpeg'
import img5 from '../assets/recommend5.jpeg'
import img6 from '../assets/recommend6.jpeg'

export default {
  async mounted() {
    // 检查是否有从NewRoute.vue返回的路线信息
    const selectedRouteParam = this.$route.query.selectedRoute
    
    if (selectedRouteParam) {
      try {
        this.selectedRoute = JSON.parse(selectedRouteParam)
        // 清除URL参数
        this.$router.replace({ path: '/activity', query: {} })
      } catch (error) {
        console.error('解析路线数据失败:', error)
      }
    }
    await this.loadPublicActivities()
    
    // 初始化轮播拖拽功能
    this.$nextTick(() => {
      this.setupDragUpcoming()
    })
  },
  data() {
    return {
      selectedRoute: null, // 新增：存储从NewRoute.vue选择的路线
      // 参与者视图数据
      allActivities: [],
      upcomingActivities: [],
      searchQuery: '',
      filteredActivities: [],
      // 轮播相关数据
      currentUpcomingSlide: 0,
      // 兜底示例数据
      seedActivities: [
        { id: 1, img: img1, title: '双龙潭环线', location: '双龙潭', time: '2025-07-01', route: '环线' },
        { id: 2, img: img2, title: '哈巴黑海小环线', location: '哈巴黑海', time: '2025-07-10', route: '环线' },
        { id: 3, img: img3, title: '梅里北坡', location: '梅里北坡', time: '2025-07-15', route: '穿越' },
        { id: 4, img: img4, title: '鹿角梁', location: '鹿角梁', time: '2025-07-20', route: '环线' },
        { id: 5, img: img5, title: '大轿顶', location: '大轿顶', time: '2025-07-25', route: '环线' },
        { id: 6, img: img6, title: '老药山', location: '老药山', time: '2025-07-30', route: '穿越' }
      ]
    }
  },
  computed: {
    totalUpcomingSlides() {
      return Math.ceil(this.upcomingActivities.length / 2)
    }
  },
  methods: {
    goToDetail(item) {
      if (!item.id) {
        alert('该活动数据不完整，无法查看详情')
        return
      }
      
      // 为活动添加状态信息
      const activityWithStatus = {
        ...item,
        status: this.getActivityStatus(item),
        organizers: item.organizers || [{ name: '张老师', phone: '13800000001' }],
        participants: item.participants || [{ name: '李明', phone: '13900000001' }],
        plan: item.plan || {
          title: item.title,
          time: item.time,
          activities: '徒步、摄影、野餐',
          process: '集合→徒步→休息→返回',
          notes: '请携带足够的水和食物，注意安全'
        }
      }
      
      let query = {}
      try {
        query.activity = JSON.stringify(activityWithStatus)
      } catch (e) {}
      this.$router.push({
        name: 'activity-detail',
        params: { id: item.id },
        query
      })
    },
    getActivityStatus(item) {
      // 基于日期计算
      const today = new Date()
      const dayStart = new Date(today.getFullYear(), today.getMonth(), today.getDate())
      const m = String(item.time || '').match(/\d{4}-\d{2}-\d{2}/)
      const d = m ? new Date(m[0]) : new Date(item.time)
      if (isNaN(d.getTime())) return '可报名'
      const activityDay = new Date(d.getFullYear(), d.getMonth(), d.getDate())
      if (activityDay.getTime() > dayStart.getTime()) return '可报名'
      if (activityDay.getTime() === dayStart.getTime()) return '进行中'
      return '结束'
    },
    async loadPublicActivities() {
      try {
        // 从后端API获取已发布的活动
        const token = localStorage.getItem('token')
        if (token) {
          const res = await fetch('/api/activity/list', {
            method: 'GET',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          if (data.code === 0 && data.data) {
            // 规范化：确保必要字段
            const normalize = (a) => ({
              id: a.id,
              title: a.title || a.name,
              location: a.location || a.routeName || '未填写',
              time: a.activityTime ? new Date(a.activityTime).toLocaleString('zh-CN') : '',
              img: a.coverImage || img1,
              route: a.routeName || '路线',
              organizerName: a.organizerName || '组织者',
              maxParticipants: a.maxParticipants || 30,
              currentParticipants: a.currentParticipants || 0,
              price: a.price || 0
            })
            const list = data.data.map(normalize)
            this.allActivities = list
          } else {
            // 如果API调用失败，使用localStorage数据
            this.loadFromLocalStorage()
          }
        } else {
          // 如果没有token，使用localStorage数据
          this.loadFromLocalStorage()
        }
      } catch (error) {
        console.error('获取活动列表失败:', error)
        // 出错时使用localStorage数据
        this.loadFromLocalStorage()
      }
      
      // 计算未来7天
      this.upcomingActivities = this.allActivities.filter(a => {
        const m = String(a.time || '').match(/\d{4}-\d{2}-\d{2}/)
        const d = m ? new Date(m[0]) : new Date(a.time)
        if (isNaN(d.getTime())) return false
        const today = new Date()
        const start = new Date(today.getFullYear(), today.getMonth(), today.getDate())
        const end = new Date(start)
        end.setDate(end.getDate() + 7)
        const day = new Date(d.getFullYear(), d.getMonth(), d.getDate())
        return day.getTime() >= start.getTime() && day.getTime() <= end.getTime()
      })
      // 搜索默认显示全部
      this.filteredActivities = [...this.allActivities]
    },
    
    loadFromLocalStorage() {
      // 平台公开活动来源：已发布活动（localStorage）+ 兜底示例
      const published = JSON.parse(localStorage.getItem('organizedActivities') || '[]')
      // 规范化：确保必要字段
      const normalize = (a) => ({
        id: a.id,
        title: a.title || a.name,
        location: a.location || (a.route && a.route.displayName) || '未填写',
        time: a.time || (a.plan && a.plan.time) || '',
        img: a.img || a.routeImg || img1,
        route: a.route || a.routeType || '路线'
      })
      const list = [...published.map(normalize)]
      // 如果没有数据，用示例补齐
      if (list.length === 0) list.push(...this.seedActivities)
      this.allActivities = list
    },
    filterSearchActivities() {
      const kw = (this.searchQuery || '').trim().toLowerCase()
      if (!kw) {
        this.filteredActivities = [...this.allActivities]
        return
      }
      this.filteredActivities = this.allActivities.filter(a =>
        String(a.title || '').toLowerCase().includes(kw) ||
        String(a.location || '').toLowerCase().includes(kw) ||
        String(a.time || '').toLowerCase().includes(kw)
      )
    },
    // 轮播相关方法
    changeUpcomingSlide(direction) {
      this.currentUpcomingSlide += direction
      
      if (this.currentUpcomingSlide >= this.totalUpcomingSlides) {
        this.currentUpcomingSlide = 0
      } else if (this.currentUpcomingSlide < 0) {
        this.currentUpcomingSlide = this.totalUpcomingSlides - 1
      }
      
      this.showUpcomingSlide(this.currentUpcomingSlide)
    },
    goToUpcomingSlide(index) {
      this.currentUpcomingSlide = index
      this.showUpcomingSlide(this.currentUpcomingSlide)
    },
    showUpcomingSlide(index) {
      // 隐藏所有轮播页
      const slides = document.querySelectorAll('[id^="upcoming-slide-"]')
      slides.forEach(slide => {
        slide.classList.remove('active')
        slide.style.transform = 'translateX(0)'
      })
      
      // 显示当前轮播页
      const currentSlide = document.getElementById(`upcoming-slide-${index + 1}`)
      if (currentSlide) {
        currentSlide.classList.add('active')
        currentSlide.style.transform = 'translateX(0)'
      }
    },
    setupDragUpcoming() {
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
        
        if (movedBy < -100 && this.currentUpcomingSlide < this.totalUpcomingSlides - 1) {
          // 向左拖动，切换下一张
          this.changeUpcomingSlide(1)
        } else if (movedBy > 100 && this.currentUpcomingSlide > 0) {
          // 向右拖动，切换上一张
          this.changeUpcomingSlide(-1)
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

.activity-page {
  font-family: 'Noto Sans SC', sans-serif;
  background-color: #f8fafc;
  min-height: 100vh;
  margin: 0;
  padding: 0;
}

/* Banner区域 */
.banner-section {
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.892) 0%, rgba(0, 0, 0, 0.861) 100%);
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
  background: url('https://images.unsplash.com/photo-1517486808906-6ca8b3f04846?w=1200&h=300&fit=crop') center/cover;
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
  font-size: 1.125rem;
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
  font-size: 0.625rem;
  font-weight: 500;
  background-color: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-tag:hover,
.filter-tag.active {
  background-color: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

/* 主要内容区域 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 3rem 2rem;
}

.activity-section {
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
  font-size: 1.75rem;
  font-weight: bold;
  color: #1f2937;
}

.filter-controls {
  display: flex;
  gap: 1rem;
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
  border-color: #10b981;
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.1);
}

/* 搜索区域 */
.search-section {
  margin-bottom: 2rem;
}

.search-box {
  background: white;
  border-radius: 50px;
  padding: 1rem 1.5rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  max-width: 500px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 1rem;
  color: #374151;
  background: transparent;
}

.search-input::placeholder {
  color: #9ca3af;
}

.search-btn {
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.search-btn:hover {
  background: #f3f4f6;
  color: #10b981;
}

/* 活动网格 */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 2rem;
}

.activity-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
}

.activity-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.status-label {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 500;
  z-index: 10;
}

.status-open {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.activity-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.activity-content {
  padding: 1.5rem;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.5rem;
}

.activity-title {
  font-size: 1.25rem;
  font-weight: bold;
  color: #1f2937;
  line-height: 1.4;
}

.activity-location {
  color: #6b7280;
  font-size: 0.875rem;
  white-space: nowrap;
  margin-left: 1rem;
}

.activity-meta {
  margin-bottom: 1rem;
}

.meta-item {
  display: flex;
  align-items: center;
  color: #6b7280;
  font-size: 0.875rem;
  margin-bottom: 0.25rem;
}

.meta-item i {
  margin-right: 0.5rem;
  color: #10b981;
  width: 16px;
}

.organizer-info {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
}

.organizer-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin-right: 0.5rem;
}

.organizer-name {
  color: #374151;
  font-size: 0.875rem;
  flex: 1;
}

.contact-btn {
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 4px;
  transition: all 0.3s ease;
  margin-left: 0.25rem;
}

.contact-btn:hover {
  color: #10b981;
  background: #f3f4f6;
}

.progress-section {
  margin-bottom: 1rem;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 0.75rem;
  color: #6b7280;
  margin-bottom: 0.25rem;
}

.progress-bar {
  height: 8px;
  border-radius: 4px;
  background-color: #e5e7eb;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 4px;
  background-color: #10b981;
  transition: width 0.3s ease;
}

.activity-description {
  color: #6b7280;
  font-size: 0.875rem;
  line-height: 1.5;
  margin-bottom: 1rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 按钮样式 */
.btn-primary {
  background-color: #FF9800;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  width: 100%;
}

.btn-primary:hover {
  background-color: #f57c00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 152, 0, 0.2);
}

.btn-secondary {
  border: 1px solid #6b7280;
  color: #6b7280;
  background: white;
  padding: 0.5rem 1rem;
  border-radius: 9999px;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-secondary:hover {
  border-color: #10b981;
  color: #10b981;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #6b7280;
  grid-column: 1 / -1;
}

.empty-state i {
  font-size: 3rem;
  color: #d1d5db;
  margin-bottom: 1rem;
}

.empty-state p {
  font-size: 1.125rem;
  margin: 0;
}

/* 轮播容器样式 */
.carousel-container {
  position: relative;
  overflow: hidden;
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

/* 滑动指示器样式 */
.scroll-indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #E5E7EB;
  cursor: pointer;
  transition: all 0.3s ease;
}

.scroll-indicator:hover {
  background-color: #D1D5DB;
}

.scroll-indicator.active {
  background-color: #4CAF50;
  transform: scale(1.2);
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
  
  .activity-grid {
    grid-template-columns: 1fr;
  }
  
  .banner-filters {
    gap: 0.5rem;
  }
  
  .filter-tag {
    font-size: 0.5rem;
    padding: 0.375rem 0.75rem;
  }
  
  .carousel-slide {
    grid-template-columns: 1fr;
  }
  
  .carousel-container {
    padding: 0 20px;
  }
}
</style>
