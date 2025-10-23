<template>
  <div class="home-page">
    <!-- Banner区域 -->
    <section class="banner-section">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="banner-title">探索自然，连接心灵</h1>
          <p class="banner-subtitle">与孩子一起发现大自然的奥秘</p>
          <div class="banner-actions">
            <router-link to="/activity" class="btn-primary">
              <i class="fas fa-hiking"></i>
              开始探索
            </router-link>
          </div>
        </div>

      </div>
    </section>


    <!-- 活动推荐 -->
    <section class="activities-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">推荐活动</h2>
          <p class="section-subtitle">近期精彩亲子活动，不容错过</p>
        </div>
        <div class="activities-grid">
          <div 
            v-for="(item, idx) in activities" 
            :key="idx" 
            class="activity-card card-hover" 
            @click="goToDetail(item, idx)"
          >
            <div class="activity-image">
              <img :src="item.img" :alt="item.title" />
              <div class="activity-status">
                <span class="status-label status-open">报名中</span>
              </div>
            </div>
            <div class="activity-content">
              <h3 class="activity-title">{{ item.title }}</h3>
              <div class="activity-meta">
                <span class="activity-type">
                  <i class="fas fa-tag"></i>
                  {{ item.type }}
                </span>
                <span class="activity-time">
                  <i class="fas fa-calendar"></i>
                  {{ item.time }}
                </span>
              </div>
              <p class="activity-location">
                <i class="fas fa-map-marker-alt"></i>
                {{ item.location }}
              </p>
              <div class="activity-progress">
                <div class="progress-info">
                  <span>已报名: 12/20</span>
                  <span>60%</span>
                </div>
                <div class="progress-bar">
                  <div class="progress-fill" style="width: 60%"></div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="section-footer">
          <router-link to="/activity" class="btn-more">
            <span>查看更多活动</span>
            <i class="fas fa-arrow-right"></i>
          </router-link>
        </div>
      </div>
    </section>
    
    <!-- 推荐路线 -->
    <section class="routes-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">推荐路线</h2>
          <p class="section-subtitle">精选优质徒步路线，适合亲子出行</p>
        </div>
        <div class="routes-grid">
          <div 
            v-for="(route, idx) in recommendedRoutes" 
            :key="idx" 
            class="route-card card-hover"
            @click="goToRouteDetail(route)"
          >
            <div class="route-image">
              <img :src="route.img" :alt="route.title" />
              <div class="route-overlay">
                <span class="route-difficulty">{{ route.difficulty }}</span>
              </div>
            </div>
            <div class="route-content">
              <h3 class="route-title">{{ route.title }}</h3>
              <div class="route-meta">
                <span class="route-location">
                  <i class="fas fa-map-marker-alt"></i>
                  {{ route.location }}
                </span>
                <span class="route-duration">
                  <i class="fas fa-clock"></i>
                  {{ route.duration }}
                </span>
              </div>
              <p class="route-description">{{ route.description }}</p>
              <div class="route-tags">
                <span class="tag tag-nature">{{ route.type }}</span>
                <span class="tag tag-family">亲子友好</span>
              </div>
            </div>
          </div>
        </div>
        <div class="section-footer">
          <router-link to="/route" class="btn-more">
            <span>查看更多路线</span>
            <i class="fas fa-arrow-right"></i>
          </router-link>
        </div>
      </div>
    </section>

    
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
  data() {
    return {
      activities: [
        { 
          img: img1, 
          title: '双龙潭环线遇上彩虹重的大彩虹', 
          id: 1,
          time: '2024-07-01',
          location: '双龙潭',
          type: '环线',
          routeImg: img1
        },
        { 
          img: img2, 
          title: '哈巴黑海小环线，找到了像梦境的海子', 
          id: 2,
          time: '2024-07-10',
          location: '哈巴黑海',
          type: '环线',
          routeImg: img2
        },
        { 
          img: img3, 
          title: '梅里北坡辛苦了', 
          id: 3,
          time: '2024-06-15',
          location: '梅里北坡',
          type: '穿越',
          routeImg: img3
        }
      ],
      recommendedRoutes: [
        {
          id: 1,
          title: '双龙潭亲子徒步',
          location: '双龙潭国家森林公园',
          duration: '2-3小时',
          difficulty: '简单',
          type: '自然探索',
          description: '适合亲子出行的轻松徒步路线，沿途风景优美，有瀑布和溪流',
          img: img1
        },
        {
          id: 2,
          title: '哈巴黑海环线',
          location: '哈巴雪山',
          duration: '4-5小时',
          difficulty: '中等',
          type: '高山湖泊',
          description: '欣赏高山湖泊美景，体验高原风光，适合有一定徒步经验的家庭',
          img: img2
        }
      ]
    }
  },
  methods: {
    goToDetail(item, idx) {
      if (!item.id) {
        alert('该活动数据不完整，无法查看详情')
        return
      }
      
      // 为活动添加状态信息
      const activityWithStatus = {
        ...item,
        status: this.getActivityStatus(item),
        organizers: [{ name: '张老师', phone: '13800000001' }],
        participants: [{ name: '李明', phone: '13900000001' }, { name: '王芳', phone: '13900000002' }],
        plan: {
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
    goToRouteDetail(route) {
      // 跳转到路线详情页面
      this.$router.push({
        name: 'route-detail',
        params: { id: route.id },
        query: { route: JSON.stringify(route) }
      })
    },
    getActivityStatus(item) {
      // 根据时间判断活动状态
      const now = new Date()
      const activityDate = new Date(item.time)
      const diffDays = Math.ceil((activityDate - now) / (1000 * 60 * 60 * 24))
      
      if (diffDays > 7) {
        return '可报名'
      } else if (diffDays >= 0) {
        return '进行中'
      } else {
        return '结束'
      }
    }
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;700&display=swap');

.home-page {
  font-family: 'Noto Sans SC', sans-serif;
  background-color: #f8fafc;
  color: #333333;
}

/* Banner区域 */
.banner-section {
  background: linear-gradient(135deg, rgba(92, 95, 92, 0.569) 0%, rgba(58, 58, 58, 0.426) 100%), url('https://s.coze.cn/image/Q3NeQFex2rI/') center/cover;
  min-height: 400px;
  position: relative;
  overflow: hidden;
  margin-top: -60px; /* 与导航栏无缝连接 */
  padding-top: 60px; /* 补偿导航栏高度 */
}

.banner-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 2;
  min-height: 340px; /* 确保内容区域有足够高度 */
}

.banner-text {
  text-align: center;
  max-width: 800px;
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.banner-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  line-height: 1.2;
}

.banner-subtitle {
  font-size: 1.125rem;
  font-weight: 500;
  margin-bottom: 0.5rem;
  opacity: 0.9;
}

.banner-description {
  font-size: 0.75rem;
  margin-bottom: 2rem;
  opacity: 0.8;
  line-height: 1.6;
}

.banner-actions {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.btn-primary {
  background-color: #FF9800;
  color: white;
  padding: 12px 24px;
  border-radius: 8px;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary:hover {
  background-color: #f57c00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 152, 0, 0.2);
  color: white;
  text-decoration: none;
}

.btn-secondary {
  border: 2px solid white;
  color: white;
  padding: 12px 24px;
  border-radius: 8px;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-secondary:hover {
  background-color: white;
  color: #667eea;
  text-decoration: none;
}



/* 通用样式 */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-header {
  text-align: center;
  margin-bottom: 3rem;
}

.section-title {
  font-size: 2rem;
  font-weight: 700;
  color: #333333;
  margin-bottom: 1rem;
}

.section-subtitle {
  font-size: 1.125rem;
  color: #666666;
  max-width: 600px;
  margin: 0 auto;
}



/* 推荐路线 */
.routes-section {
  padding: 80px 0;
  background-color: #f8fafc;
}

.routes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
}

.route-card {
  background-color: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
}

.route-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.route-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.route-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 1.0s ease;
}

.route-card:hover .route-image img {
  transform: scale(1.05);
}

.route-overlay {
  position: absolute;
  top: 12px;
  right: 12px;
}

.route-difficulty {
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 0.8rem;
  font-weight: 500;
}

.route-content {
  padding: 1.5rem;
}

.route-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #333333;
  margin-bottom: 1rem;
  line-height: 1.4;
}

.route-meta {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  color: #666666;
}

.route-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.route-description {
  color: #666666;
  line-height: 1.6;
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.route-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

/* 活动推荐 */
.activities-section {
  padding: 80px 0;
  background-color: white;
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 2rem;
}

.activity-card {
  background-color: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
}

.activity-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.activity-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.activity-card:hover .activity-image img {
  transform: scale(1.05);
}

.activity-status {
  position: absolute;
  top: 12px;
  right: 12px;
}

.status-label {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-open {
  background-color: #E8F5E9;
  color: #2E7D32;
}

.activity-content {
  padding: 1.5rem;
}

.activity-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #333333;
  margin-bottom: 1rem;
  line-height: 1.4;
}

.activity-meta {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  color: #666666;
}

.activity-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.activity-location {
  color: #666666;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 4px;
}

.activity-progress {
  margin-top: 1rem;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
  font-size: 0.8rem;
  color: #666666;
}

.progress-bar {
  height: 8px;
  border-radius: 4px;
  background-color: #e0e0e0;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 4px;
  background-color: #4CAF50;
  transition: width 0.3s ease;
}

/* 标签样式 */
.tag {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.tag-nature {
  background-color: #E8F5E9;
  color: #2E7D32;
}

.tag-family {
  background-color: #E3F2FD;
  color: #1565C0;
}

/* 查看更多按钮样式 */
.section-footer {
  display: flex;
  justify-content: center;
  margin-top: 3rem;
  padding-top: 2rem;
  border-top: 1px solid #e5e7eb;
}

.btn-more {
  display: inline-flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 2rem;
  background: linear-gradient(135deg, #FF9800 0%, #f57c00 100%);
  color: white;
  text-decoration: none;
  border-radius: 50px;
  font-weight: 600;
  font-size: 0.875rem;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(255, 152, 0, 0.2);
  border: none;
  cursor: pointer;
}

.btn-more:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 152, 0, 0.3);
  background: linear-gradient(135deg, #f57c00 0%, #e65100 100%);
}

.btn-more:active {
  transform: translateY(0);
}

.btn-more i {
  font-size: 0.9rem;
  transition: transform 0.3s ease;
}

.btn-more:hover i {
  transform: translateX(4px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    text-align: center;
    padding: 60px 20px;
  }
  
  .banner-title {
    font-size: 2.5rem;
  }
  
  .banner-subtitle {
    font-size: 1.2rem;
  }
  
  .banner-actions {
    justify-content: center;
  }
  
  .section-title {
    font-size: 1.5rem;
  }
  
  .routes-grid,
  .activities-grid {
    grid-template-columns: 1fr;
  }
  
  .route-meta,
  .activity-meta {
    flex-direction: column;
    gap: 0.5rem;
  }
}

@media (max-width: 480px) {
  .banner-title {
    font-size: 2rem;
  }
  
  .banner-subtitle {
    font-size: 1rem;
  }
  
  .banner-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .btn-primary,
  .btn-secondary {
    width: 100%;
    max-width: 200px;
    justify-content: center;
  }
  
  .btn-more {
    padding: 0.875rem 1.5rem;
    font-size: 0.8rem;
  }
  
  .section-footer {
    margin-top: 2rem;
    padding-top: 1.5rem;
  }
}
</style>
