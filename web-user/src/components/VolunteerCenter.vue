<template>
  <div class="volunteer-center">
    <!-- 顶部信息栏 -->
    <div class="info-section">
      <div class="avatar-section">
        <img :src="userAvatar" alt="用户头像" class="avatar" />
        <div class="avatar-upload-hint">点击更换头像</div>
      </div>
      
      <div class="user-info">
        <h2 class="user-name">{{ userName }}</h2>
        <div class="user-badge">
          <span class="badge">认证义工</span>
        </div>
        <p class="user-phone">手机号: {{ userPhone }} <span class="verified"><i class="fas fa-check-circle"></i> 已验证</span></p>
        <div class="user-stats">
          <div class="stat-item">
            <i class="fas fa-calendar-alt"></i> 注册时间: {{ registerDate }}
          </div>
          <div class="stat-item">
            <i class="fas fa-hiking"></i> 组织过{{ activityCount }}次活动
          </div>
          <div class="stat-item">
            <i class="fas fa-star"></i> 义工评分: {{ rating }}/5.0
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
        <!-- 义工认证 -->
        <div v-if="activeTab === 'certification'" class="tab-content">
          <h2 class="section-title">义工认证</h2>
          
          <!-- 认证状态卡片 -->
          <div class="certification-status-card">
            <div class="status-header">
              <div class="status-icon">
                <i class="fas fa-id-card"></i>
              </div>
              <h3 class="status-title">认证状态</h3>
            </div>
            
            <div class="status-content">
              <div class="status-badge">
                <i class="fas fa-check-circle"></i>
                <span>已通过义工认证</span>
              </div>
              <p class="status-time">认证时间: 2024-04-10</p>
            </div>
          </div>
          
          <!-- 认证信息展示 -->
          <div class="certification-info-grid">
            <div class="info-card">
              <h4 class="info-title">认证信息</h4>
              <div class="info-content">
                <div class="info-item">
                  <span class="info-label">姓名</span>
                  <span class="info-value">李义工</span>
                </div>
                <div class="info-item">
                  <span class="info-label">身份证号</span>
                  <span class="info-value">410***************</span>
                </div>
                <div class="info-item">
                  <span class="info-label">手机号</span>
                  <span class="info-value">138****5678</span>
                </div>
                <div class="info-item">
                  <span class="info-label">义工经历</span>
                  <span class="info-value">有2年亲子活动组织经验，熟悉户外安全知识</span>
                </div>
              </div>
            </div>
            
            <div class="info-card">
              <h4 class="info-title">身份证明</h4>
              <div class="id-photo">
                <img :src="userAvatar" alt="身份证照片" class="id-image" />
                <p class="id-caption">身份证正面照片</p>
              </div>
            </div>
          </div>
          
          <!-- 更新认证信息 -->
          <div class="update-certification-section">
            <div class="update-header">
              <div class="update-icon">
                <i class="fas fa-pencil-alt"></i>
              </div>
              <h3 class="update-title">更新认证信息</h3>
              <button class="update-btn" @click="showUpdateModal = true">
                <i class="fas fa-edit"></i> 更新认证信息
              </button>
            </div>
            
            <div class="update-content">
              <div class="current-info">
                <h4 class="current-title">当前认证信息</h4>
                <div class="current-details">
                  <div class="detail-item">
                    <span class="detail-label">姓名</span>
                    <span class="detail-value">李义工</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">身份证号</span>
                    <span class="detail-value">410***************</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">手机号</span>
                    <span class="detail-value">138****5678</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">义工经历</span>
                    <span class="detail-value">有2年亲子活动组织经验，熟悉户外安全知识</span>
                  </div>
                </div>
              </div>
              
              <div class="certification-status">
                <h4 class="status-title">认证状态</h4>
                <div class="status-details">
                  <div class="status-item">
                    <i class="fas fa-check-circle"></i>
                    <span>认证状态：已通过</span>
                  </div>
                  <div class="status-item">
                    <i class="fas fa-calendar"></i>
                    <span>认证时间：2024-04-10</span>
                  </div>
                  <div class="status-item">
                    <i class="fas fa-clock"></i>
                    <span>下次更新：2025-04-10</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 更新认证信息弹窗 -->
          <div v-if="showUpdateModal" class="modal-overlay" @click="showUpdateModal = false">
            <div class="modal-content" @click.stop>
              <div class="modal-header">
                <h3>更新认证信息</h3>
                <button @click="showUpdateModal = false" class="close-btn">×</button>
              </div>
              <div class="modal-body">
                <form @submit.prevent="updateCertification">
                  <div class="form-group">
                    <label>姓名</label>
                    <input v-model="updateForm.name" type="text" required />
                  </div>
                  <div class="form-group">
                    <label>身份证号</label>
                    <input v-model="updateForm.idCard" type="text" required />
                  </div>
                  <div class="form-group">
                    <label>手机号</label>
                    <input v-model="updateForm.phone" type="tel" required />
                  </div>
                  <div class="form-group">
                    <label>义工经历</label>
                    <textarea v-model="updateForm.experience" rows="3" required></textarea>
                  </div>
                  <div class="form-group">
                    <label>上传身份证照片</label>
                    <input type="file" accept="image/*" @change="handleIdCardUpload" />
                  </div>
                  <div class="form-actions">
                    <button type="button" @click="showUpdateModal = false" class="cancel-btn">取消</button>
                    <button type="submit" class="submit-btn">提交更新</button>
                  </div>
                </form>
              </div>
            </div>
          </div>
        </div>

        <!-- 学习课程 -->
        <div v-if="activeTab === 'learning'" class="tab-content">
          <h2 class="section-title">学习课程</h2>
          <div class="course-grid">
            <div class="course-card" v-for="course in courses" :key="course.id" @click="goToCourse(course)">
              <img :src="course.image" :alt="course.title" class="course-image" />
              <div class="course-info">
                <h4 class="course-title">{{ course.title }}</h4>
                <p class="course-desc">{{ course.description }}</p>
                <div class="course-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: course.progress + '%' }"></div>
                  </div>
                  <span class="progress-text">{{ course.progress }}%</span>
                </div>
                <button class="course-btn">{{ course.progress === 100 ? '查看证书' : '继续学习' }}</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 我的路线库 -->
        <div v-if="activeTab === 'route'" class="tab-content">
          <h2 class="section-title">我的路线库</h2>
          
          <!-- 上传新路线区域 -->
          <div class="route-upload-section">
            <div class="upload-header">
              <div class="upload-icon">
                <i class="fas fa-plus"></i>
              </div>
              <h3 class="upload-title">上传新路线</h3>
            </div>
            <button class="upload-btn" @click="goToRouteUpload">
              <i class="fas fa-plus"></i> 新建路线
            </button>
          </div>
          
          <!-- 路线创建引导 -->
          <div class="route-guide">
            <div class="guide-content">
              <div class="guide-icon">
                <i class="fas fa-route"></i>
              </div>
              <h4 class="guide-title">创建您的第一条路线</h4>
              <p class="guide-desc">分享您发现的优质亲子徒步路线，帮助更多家庭探索自然</p>
              <div class="guide-features">
                <div class="feature-item">
                  <i class="fas fa-check-circle"></i>
                  <span>简单易用的路线编辑器</span>
                </div>
                <div class="feature-item">
                  <i class="fas fa-check-circle"></i>
                  <span>支持图片和视频上传</span>
                </div>
                <div class="feature-item">
                  <i class="fas fa-check-circle"></i>
                  <span>快速审核发布</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 我的路线列表 -->
          <div class="my-routes-section">
            <div class="routes-header">
              <div class="routes-icon">
                <i class="fas fa-route"></i>
              </div>
              <h3 class="routes-title">我的路线库</h3>
            </div>
            
            <div class="routes-table">
              <table class="routes-table-content">
                <thead>
                  <tr>
                    <th>路线名称</th>
                    <th>长度</th>
                    <th>订阅次数</th>
                    <th>创建时间</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="route in myRoutes" :key="route.id" @click="route.reviewStatus === 'approved' ? viewRoute(route.id) : null">
                    <td>
                      <div class="route-info">
                        <img :src="getRouteImage(route)" :alt="route.name" class="route-thumb" />
                        <div class="route-details">
                          <div class="route-name">{{ route.displayName || route.name }}</div>
                          <div class="route-city">{{ route.city }}</div>
                          <div class="route-meta">
                            <span v-if="route.difficulty">难度: {{ getDifficultyText(route.difficulty) }}</span>
                            <span v-if="route.suitableMonths"> | 适合: {{ getSeasonText(route.suitableMonths) }}</span>
                          </div>
                        </div>
                      </div>
                    </td>
                    <td>{{ route.length }}</td>
                    <td>{{ route.subscriptions || 0 }}</td>
                    <td>{{ formatDate(route.createTime) }}</td>
                    <td>
                      <span :class="['status-badge', getStatusClass(route.reviewStatus)]">
                        {{ getStatusText(route.reviewStatus) }}
                      </span>
                    </td>
                    <td @click.stop>
                      <div class="route-actions">
                        <span v-if="route.reviewStatus === 'reviewing'">
                          <button class="action-btn approve" @click="approveRoute(route.id)">审核通过</button>
                          <button class="action-btn edit" @click="editRoute(route.id)">编辑</button>
                          <button class="action-btn delete" @click="deleteRoute(route.id)">删除</button>
                        </span>
                        <span v-else-if="route.reviewStatus === 'approved'">
                          <button class="action-btn view" @click="viewRoute(route.id)">查看</button>
                          <button class="action-btn delete" @click="deleteRoute(route.id)">删除</button>
                        </span>
                        <span v-else>
                          <button class="action-btn edit" @click="editRoute(route.id)">编辑</button>
                          <button class="action-btn delete" @click="deleteRoute(route.id)">删除</button>
                        </span>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <div v-if="myRoutes.length === 0" class="no-routes">
                <div class="no-routes-content">
                  <i class="fas fa-route"></i>
                  <p>暂无路线</p>
                  <p class="no-routes-desc">开始创建您的第一条路线吧</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 活动管理 -->
        <div v-if="activeTab === 'activity'" class="tab-content">
          <h2 class="section-title">活动管理</h2>
          
          <!-- 创建新活动区域 -->
          <div class="activity-create-section">
            <div class="create-header">
              <div class="create-icon">
                <i class="fas fa-calendar-plus"></i>
              </div>
              <div class="create-info">
                <h3 class="create-title">创建新活动</h3>
                <p class="create-desc">组织精彩的亲子徒步活动，让更多家庭参与其中</p>
              </div>
              <button class="create-btn" @click="goToCreateActivity">
                <i class="fas fa-plus"></i> 新建活动
              </button>
            </div>
            
            <!-- 活动创建引导 -->
            <div class="create-guide">
              <div class="guide-grid">
                <div class="guide-item">
                  <div class="guide-icon">
                    <i class="fas fa-edit"></i>
                  </div>
                  <h4 class="guide-title">简单易用的活动编辑器</h4>
                  <p class="guide-desc">快速设置活动信息，上传图片和视频</p>
                </div>
                <div class="guide-item">
                  <div class="guide-icon">
                    <i class="fas fa-file-alt"></i>
                  </div>
                  <h4 class="guide-title">支持策划案和海报生成</h4>
                  <p class="guide-desc">自动生成活动策划案和宣传海报</p>
                </div>
                <div class="guide-item">
                  <div class="guide-icon">
                    <i class="fas fa-rocket"></i>
                  </div>
                  <h4 class="guide-title">快速审核发布</h4>
                  <p class="guide-desc">提交后快速审核，及时发布活动</p>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 我的活动列表 -->
          <div class="my-activities-section">
            <div class="activities-header">
              <div class="activities-icon">
                <i class="fas fa-calendar-check"></i>
              </div>
              <h3 class="activities-title">我的活动</h3>
            </div>
            
            <div class="activities-table">
              <table class="activities-table-content">
                <thead>
                  <tr>
                    <th>活动信息</th>
                    <th>时间地点</th>
                    <th>报名情况</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="activity in myActivities" :key="activity.id" @click="goToActivityDetail(activity.id)">
                    <td>
                      <div class="activity-info">
                        <img :src="getActivityImage(activity)" :alt="activity.title" class="activity-thumb" />
                        <div class="activity-details">
                          <div class="activity-name">{{ activity.title }}</div>
                          <div class="activity-location">{{ activity.location }}</div>
                          <div class="activity-meta">
                            <span v-if="activity.organizerName">组织者: {{ activity.organizerName }}</span>
                          </div>
                        </div>
                      </div>
                    </td>
                    <td>
                      <div class="activity-time">
                        <div>{{ formatDateTime(activity.activityTime) }}</div>
                        <div class="activity-location-small">{{ activity.location }}</div>
                      </div>
                    </td>
                    <td>{{ activity.currentParticipants || 0 }}/{{ activity.maxParticipants }}</td>
                    <td>
                      <span :class="['status-badge', getActivityStatusClass(activity.activityStatus)]">
                        {{ getActivityStatusText(activity.activityStatus) }}
                      </span>
                    </td>
                    <td @click.stop>
                      <div class="activity-actions">
                        <span v-if="activity.activityStatus === 'pending'">
                          <button class="action-btn approve" @click="approveActivity(activity.id)">审核通过</button>
                          <button class="action-btn edit" @click="editActivity(activity.id)">编辑</button>
                          <button class="action-btn delete" @click="deleteActivity(activity.id)">删除</button>
                        </span>
                        <span v-else-if="activity.activityStatus === 'approved'">
                          <button class="action-btn manage" @click="manageActivity(activity.id)">管理</button>
                          <button class="action-btn delete" @click="deleteActivity(activity.id)">删除</button>
                        </span>
                        <span v-else-if="activity.activityStatus === 'ended'">
                          <button class="action-btn review" @click="goToActivityDetail(activity.id)">回顾</button>
                          <button class="action-btn delete" @click="deleteActivity(activity.id)">删除</button>
                        </span>
                        <span v-else>
                          <button class="action-btn edit" @click="editActivity(activity.id)">编辑</button>
                          <button class="action-btn delete" @click="deleteActivity(activity.id)">删除</button>
                        </span>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <div v-if="myActivities.length === 0" class="no-activities">
                <div class="no-activities-content">
                  <i class="fas fa-calendar-check"></i>
                  <p>暂无活动</p>
                  <p class="no-activities-desc">开始创建您的第一个活动吧</p>
                </div>
              </div>
            </div>
          </div>
        </div>

                 <!-- 一键生成视频 -->
         <div v-if="activeTab === 'video'" class="tab-content">
           <h2 class="section-title">视频管理</h2>
           
           <!-- 视频功能区域 -->
           <div class="video-functions-grid">
             <!-- AI视频合成 -->
             <div class="video-function-card">
               <div class="function-icon">
                 <i class="fas fa-magic"></i>
               </div>
               <h3 class="function-title">AI视频合成</h3>
               <p class="function-desc">使用AI技术自动合成精彩视频</p>
               <button class="function-btn primary" @click="goToVideoCreate">
                 <i class="fas fa-magic"></i> 开始生成
               </button>
             </div>
             
             <!-- 上传用户视频 -->
             <div class="video-function-card">
               <div class="function-icon">
                 <i class="fas fa-upload"></i>
               </div>
               <h3 class="function-title">上传用户视频</h3>
               <p class="function-desc">上传您的原始视频文件</p>
               <button class="function-btn" @click="goToVodUpload">
                 <i class="fas fa-upload"></i> 上传视频
               </button>
             </div>
             
             <!-- 上传预览视频 -->
             <div class="video-function-card">
               <div class="function-icon">
                 <i class="fas fa-eye"></i>
               </div>
               <h3 class="function-title">上传预览视频</h3>
               <p class="function-desc">上传视频模板的预览文件</p>
               <button class="function-btn" @click="goToPreviewVideoUpload">
                 <i class="fas fa-eye"></i> 上传预览
               </button>
             </div>
             
             <!-- 上传素材视频 -->
             <div class="video-function-card">
               <div class="function-icon">
                 <i class="fas fa-film"></i>
               </div>
               <h3 class="function-title">上传素材视频</h3>
               <p class="function-desc">上传用于合成的素材文件</p>
               <button class="function-btn" @click="goToMaterialVideoUpload">
                 <i class="fas fa-film"></i> 上传素材
               </button>
             </div>
             
             <!-- 视频管理 -->
             <div class="video-function-card">
               <div class="function-icon">
                 <i class="fas fa-cogs"></i>
               </div>
               <h3 class="function-title">视频管理</h3>
               <p class="function-desc">管理所有上传和合成的视频</p>
               <button class="function-btn" @click="goToVideoManagement">
                 <i class="fas fa-cogs"></i> 管理视频
               </button>
             </div>
           </div>
         </div>
      </div>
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
  name: 'VolunteerCenter',
  data() {
    return {
      activeTab: 'certification',
      userAvatar: img1,
      userName: '李义工',
      userPhone: '138****5678',
      registerDate: '2024-03-15',
      activityCount: 12,
      rating: 4.8,
      navItems: [
        { id: 'certification', title: '义工认证', icon: 'fas fa-id-card' },
        { id: 'learning', title: '学习中心', icon: 'fas fa-graduation-cap' },
        { id: 'route', title: '我的路线库', icon: 'fas fa-route' },
        { id: 'activity', title: '活动管理', icon: 'fas fa-calendar-check' },
        { id: 'video', title: '视频管理', icon: 'fas fa-video' }
      ],
      courses: [
        {
          id: 1,
          title: '亲子徒步活动组织技巧',
          description: '学习如何设计适合不同年龄段孩子的徒步活动',
          image: img1,
          progress: 75
        },
        {
          id: 2,
          title: '户外安全风险防范',
          description: '掌握户外活动中的安全防范措施和应急处理',
          image: img2,
          progress: 100
        },
        {
          id: 3,
          title: '自然教育游戏设计',
          description: '10个简单易行的自然教育游戏设计方法',
          image: img3,
          progress: 30
        }
      ],
      routeTemplates: [
        {
          id: 1,
          title: '亲子徒步基础模板',
          description: '包含基础路线设置、安全预案和物料清单',
          image: img4
        },
        {
          id: 2,
          title: '自然教育主题路线',
          description: '包含植物认知、互动游戏等环节设置',
          image: img5
        },
        {
          id: 3,
          title: '户外亲子运动路线',
          description: '包含多个亲子游戏环节和评分系统',
          image: img6
        }
      ],
      activityTemplates: [
        {
          id: 1,
          title: '亲子徒步基础模板',
          description: '包含基础活动设置、安全预案和物料清单',
          image: img1
        },
        {
          id: 2,
          title: '自然教育主题活动',
          description: '包含植物认知、互动游戏等环节设置',
          image: img2
        },
        {
          id: 3,
          title: '户外亲子运动会',
          description: '包含多个亲子游戏环节和评分系统',
          image: img3
        }
      ],

      showUpdateModal: false,
      updateForm: {
        name: '李义工',
        idCard: '410***************',
        phone: '138****5678',
        experience: '有2年亲子活动组织经验，熟悉户外安全知识'
      },
      myRoutes: [], // 我的路线数据
      myActivities: [] // 我的活动数据
    }
  },
  mounted() {
    // 如果当前在路线管理页面，加载路线数据
    if (this.activeTab === 'route') {
      this.loadMyRoutes()
    }
    // 如果当前在活动管理页面，加载活动数据
    if (this.activeTab === 'activity') {
      this.loadMyActivities()
    }
  },
  watch: {
    activeTab(newTab) {
      if (newTab === 'route') {
        this.loadMyRoutes()
      }
      if (newTab === 'activity') {
        this.loadMyActivities()
      }
    }
  },
  methods: {
    switchTab(tabId) {
      this.activeTab = tabId
    },
    goToCourse(course) {
      this.$router.push('/course')
    },
    goToRouteUpload() {
      this.$router.push('/route-upload')
    },
    goToCreateActivity() {
      this.$router.push('/create-activity')
    },
         goToVideoCreate() {
       this.$router.push('/video-create')
     },
     goToVodUpload() {
       this.$router.push('/vod-upload')
     },
     goToPreviewVideoUpload() {
       this.$router.push('/preview-video-upload')
     },
     goToMaterialVideoUpload() {
       this.$router.push('/material-video-upload')
     },
     goToVideoManagement() {
       this.$router.push('/video-management')
     },
    goToCertificationApply() {
      this.$router.push('/certification-apply')
    },
    updateCertification() {
      console.log('Updating certification with:', this.updateForm);
      // In a real application, you would send this data to your backend
      // For demonstration, we'll just close the modal and show a success message
      this.showUpdateModal = false;
      alert('认证信息更新成功！');
    },
    handleIdCardUpload(event) {
      const file = event.target.files[0];
      if (file) {
        // In a real application, you would upload the file to your backend
        // For demonstration, we'll just log the file name
        console.log('Selected file:', file.name);
        // You can also preview the image here if needed
        // this.updateForm.idCardPhoto = URL.createObjectURL(file);
      }
    },
    
    // 路线相关方法
    async loadMyRoutes() {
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
          this.myRoutes = data.data || []
        } catch (error) {
          console.error('获取我的路线失败:', error)
          this.myRoutes = []
        }
      }
    },
    
    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN')
    },
    
    getRouteImage(route) {
      if (route.thumbnailUrl) return route.thumbnailUrl
      // 默认图片
      return img1
    },
    
    getDifficultyText(difficulty) {
      const difficultyMap = {
        'easy': '简单',
        'medium': '中等',
        'hard': '困难'
      }
      return difficultyMap[difficulty] || difficulty
    },
    
    getSeasonText(season) {
      const seasonMap = {
        'spring': '春季',
        'summer': '夏季',
        'autumn': '秋季',
        'winter': '冬季',
        'spring-autumn': '春秋季',
        'all-year': '全年'
      }
      return seasonMap[season] || season
    },
    
    getStatusText(status) {
      const statusMap = {
        'draft': '草稿',
        'reviewing': '审核中',
        'approved': '审核通过',
        'rejected': '审核拒绝',
        'public': '公开'
      }
      return statusMap[status] || status
    },
    
    getStatusClass(status) {
      const classMap = {
        'draft': 'status-draft',
        'reviewing': 'status-reviewing',
        'approved': 'status-approved',
        'rejected': 'status-rejected',
        'public': 'status-public'
      }
      return classMap[status] || 'status-draft'
    },
    
    goToRouteDetail(routeId) {
      this.$router.push(`/route-detail/${routeId}`)
    },
    
    editRoute(routeId) {
      this.$router.push(`/route-upload?edit=${routeId}`)
    },
    
    viewRoute(routeId) {
      // 获取路线信息，然后跳转到路线详情页
      const route = this.myRoutes.find(r => r.id === routeId)
      if (route) {
        let kmlFileName = route.name
        if (route.xmlPath && route.xmlPath.trim() !== '') {
          const pathParts = route.xmlPath.split('/')
          kmlFileName = pathParts[pathParts.length - 1]
        }
        this.$router.push({ 
          name: 'route-detail', 
          params: { kmlName: kmlFileName, id: routeId } 
        })
      }
    },
    
    async approveRoute(routeId) {
      if (confirm('确定要审核通过此路线吗？')) {
        try {
          const token = localStorage.getItem('token')
          const res = await fetch(`/api/route/approve/${routeId}`, {
            method: 'POST',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          if (data.code === 0) {
            alert('路线审核通过成功！')
            this.loadMyRoutes()
          } else {
            alert('审核失败：' + data.msg)
          }
        } catch (error) {
          console.error('审核路线失败:', error)
          alert('审核失败，请重试')
        }
      }
    },
    
    async deleteRoute(routeId) {
      if (confirm('确定要删除这条路线吗？')) {
        try {
          const token = localStorage.getItem('token')
          const res = await fetch(`/api/route/delete/${routeId}`, {
            method: 'DELETE',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          if (data.code === 0) {
            alert('路线删除成功！')
            this.loadMyRoutes()
          } else {
            alert('删除失败：' + data.msg)
          }
        } catch (error) {
          console.error('删除路线失败:', error)
          alert('删除失败，请重试')
        }
      }
    },
    
    // 活动相关方法
    async loadMyActivities() {
      const userStr = localStorage.getItem('user')
      const token = localStorage.getItem('token')
      if (userStr && token) {
        try {
          const res = await fetch('/api/activity/organized', {
            method: 'GET',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          this.myActivities = data.data || []
        } catch (error) {
          console.error('获取我的活动失败:', error)
          this.myActivities = []
        }
      }
    },
    
    getActivityImage(activity) {
      if (activity.coverImage) return activity.coverImage
      // 默认图片
      return img1
    },
    
    getActivityStatusText(status) {
      const statusMap = {
        'draft': '草稿',
        'pending': '待审核',
        'reviewing': '审核中',
        'approved': '已发布',
        'published': '已发布',
        'ended': '已结束',
        'cancelled': '已取消'
      }
      return statusMap[status] || status
    },
    
    getActivityStatusClass(status) {
      const classMap = {
        'draft': 'status-draft',
        'pending': 'status-reviewing',
        'reviewing': 'status-reviewing',
        'approved': 'status-approved',
        'published': 'status-approved',
        'ended': 'status-ended',
        'cancelled': 'status-cancelled'
      }
      return classMap[status] || 'status-draft'
    },
    
    formatDateTime(dateTimeString) {
      if (!dateTimeString) return ''
      const date = new Date(dateTimeString)
      return date.toLocaleString('zh-CN')
    },
    
    goToActivityDetail(activityId) {
      this.$router.push(`/activity-detail/${activityId}`)
    },
    
    editActivity(activityId) {
      this.$router.push(`/create-activity?edit=${activityId}`)
    },
    
    async approveActivity(activityId) {
      if (confirm('确定要审核通过此活动吗？')) {
        try {
          const token = localStorage.getItem('token')
          const res = await fetch(`/api/activity/approve/${activityId}`, {
            method: 'POST',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          if (data.code === 0) {
            alert('活动审核通过成功！')
            this.loadMyActivities()
          } else {
            alert('审核失败：' + data.msg)
          }
        } catch (error) {
          console.error('审核活动失败:', error)
          alert('审核失败，请重试')
        }
      }
    },
    
    manageActivity(activityId) {
      this.$router.push(`/activity-detail/${activityId}?mode=manage`)
    },
    
    async deleteActivity(activityId) {
      if (confirm('确定要删除这个活动吗？')) {
        try {
          const token = localStorage.getItem('token')
          const res = await fetch(`/api/activity/${activityId}`, {
            method: 'DELETE',
            headers: { 
              'Authorization': 'Bearer ' + token 
            }
          })
          const data = await res.json()
          if (data.code === 0) {
            alert('活动删除成功！')
            this.loadMyActivities()
          } else {
            alert('删除失败：' + data.msg)
          }
        } catch (error) {
          console.error('删除活动失败:', error)
          alert('删除失败，请重试')
        }
      }
    }
  }
}
</script>

<style scoped>
.volunteer-center {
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

.section-title {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 2rem;
}

/* 课程网格 */
.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.course-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.15);
}

.course-image {
  width: 100%;
  height: 160px;
  object-fit: cover;
}

.course-info {
  padding: 1.5rem;
}

.course-title {
  font-size: 1.125rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 0.5rem;
}

.course-desc {
  color: #666;
  font-size: 0.875rem;
  margin-bottom: 1rem;
  line-height: 1.4;
}

.course-progress {
  margin-bottom: 1rem;
}

.progress-bar {
  height: 6px;
  background: #e0e0e0;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 0.5rem;
}

.progress-fill {
  height: 100%;
  background: #4CAF50;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 0.875rem;
  color: #666;
}

.course-btn {
  width: 100%;
  background: #4CAF50;
  color: white;
  border: none;
  padding: 0.75rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.3s ease;
}

.course-btn:hover {
  background: #3d8b40;
}

/* 路线/活动/视频部分 */
.route-section,
.activity-section,
.video-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: #f8f9fa;
  border-radius: 12px;
}

.route-header,
.activity-header,
.video-header {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.route-icon,
.activity-icon,
.video-icon {
  width: 48px;
  height: 48px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.25rem;
}

.route-title,
.activity-title,
.video-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
}

.create-btn {
  background: #4CAF50;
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
  gap: 0.5rem;
}

.create-btn:hover {
  background: #3d8b40;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}



/* 义工认证部分 */
.certification-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  text-align: center;
}

.certification-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.certification-icon {
  width: 60px;
  height: 60px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.75rem;
}

.certification-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
}

.certification-desc {
  color: #666;
  font-size: 1rem;
  margin-bottom: 1.5rem;
  line-height: 1.6;
}

.certification-btn {
  background: #4CAF50;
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
  gap: 0.5rem;
}

.certification-btn:hover {
  background: #3d8b40;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.requirements-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.requirements-list li {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  color: #333;
  font-size: 1rem;
}

.requirements-list li i {
  color: #4CAF50;
  font-size: 1rem;
}

/* 认证状态卡片 */
.certification-status-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  text-align: center;
}

.status-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.status-icon {
  width: 60px;
  height: 60px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.75rem;
}

.status-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
}

.status-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: #e8f5e9;
  color: #2e7d32;
  padding: 0.5rem 1rem;
  border-radius: 9999px;
  font-size: 0.875rem;
  font-weight: 500;
}

.status-time {
  font-size: 0.875rem;
  color: #666;
}

/* 认证信息展示 */
.certification-info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.info-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.info-title {
  font-size: 1.125rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 1rem;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.9375rem;
  color: #333;
}

.info-label {
  font-weight: 500;
  color: #555;
}

.info-value {
  font-weight: 400;
  color: #333;
  flex-grow: 1;
  text-align: right;
}

.id-photo {
  text-align: center;
  margin-top: 1rem;
}

.id-image {
  width: 150px;
  height: 100px;
  object-fit: contain;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 0.5rem;
}

.id-caption {
  font-size: 0.875rem;
  color: #666;
}

/* 更新认证信息 */
.update-certification-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
}

.update-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1.5rem;
}

.update-icon {
  width: 48px;
  height: 48px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.25rem;
}

.update-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
}

.update-btn {
  background: #4CAF50;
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
  gap: 0.5rem;
}

.update-btn:hover {
  background: #3d8b40;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

  .update-content {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 1.5rem;
  }

  .current-info {
    background: #f5f5f5;
    border-radius: 12px;
    padding: 1.5rem;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

.current-title {
  font-size: 1.125rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 1rem;
}

.current-details {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.9375rem;
  color: #333;
}

.detail-label {
  font-weight: 500;
  color: #555;
}

.detail-value {
  font-weight: 400;
  color: #333;
  flex-grow: 1;
  text-align: right;
}

  .certification-status {
    background: #f5f5f5;
    border-radius: 12px;
    padding: 1.5rem;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

.status-title {
  font-size: 1.125rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 1rem;
}

.status-details {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 0.9375rem;
  color: #333;
}

.status-item i {
  color: #4CAF50;
  font-size: 1rem;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  width: 90%;
  max-width: 600px;
  max-height: 90%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #eee;
  background: #f8f9fa;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 2rem;
  color: #666;
  cursor: pointer;
  padding: 0.5rem;
  line-height: 1;
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
  flex-grow: 1;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  font-size: 0.9375rem;
  font-weight: 500;
  color: #333;
  margin-bottom: 0.5rem;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem 1rem;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s ease;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: #4CAF50;
  outline: none;
}

.form-group input[type="file"] {
  padding: 0.75rem 1rem;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 0.9375rem;
  color: #333;
  cursor: pointer;
  background: #f9f9f9;
}

.form-group input[type="file"]::-webkit-file-upload-button {
  background: #4CAF50;
  color: white;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  border: none;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.3s ease;
}

.form-group input[type="file"]::-webkit-file-upload-button:hover {
  background: #3d8b40;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1.5rem;
}

.cancel-btn,
.submit-btn {
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-btn {
  background: #e0e0e0;
  color: #333;
  border: none;
}

.cancel-btn:hover {
  background: #d0d0d0;
}

.submit-btn {
  background: #4CAF50;
  color: white;
  border: none;
}

.submit-btn:hover {
  background: #3d8b40;
}

/* 路线库样式 */
.route-upload-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
  margin-bottom: 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.upload-header {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.upload-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #e8f5e8;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.25rem;
}

.upload-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.upload-btn {
  background: #4CAF50;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 0.75rem 1.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.3s ease;
}

.upload-btn:hover {
  background: #3d8b40;
}

.route-guide {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  text-align: center;
}

.guide-content {
  max-width: 600px;
  margin: 0 auto;
}

.guide-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #e8f5e8;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.5rem;
  margin: 0 auto 1rem;
}

.guide-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 0.5rem;
}

.guide-desc {
  color: #666;
  margin-bottom: 1.5rem;
}

.guide-features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #666;
  font-size: 0.875rem;
}

.feature-item i {
  color: #4CAF50;
}

.my-routes-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
}

.routes-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.routes-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #e8f5e8;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4CAF50;
  font-size: 1.25rem;
}

.routes-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.routes-table {
  overflow-x: auto;
}

.routes-table-content {
  width: 100%;
  border-collapse: collapse;
}

.routes-table-content th {
  background: #f8f9fa;
  padding: 1rem;
  text-align: left;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #eee;
}

.routes-table-content td {
  padding: 1rem;
  border-bottom: 1px solid #eee;
  vertical-align: middle;
}

.routes-table-content tr:hover {
  background: #f8f9fa;
  cursor: pointer;
}

.route-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.route-thumb {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
}

.route-details {
  flex: 1;
}

.route-name {
  font-weight: 600;
  color: #333;
  margin-bottom: 0.25rem;
}

.route-city {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 0.25rem;
}

.route-meta {
  font-size: 0.75rem;
  color: #999;
}

.status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 500;
}

.status-draft {
  background: #f3f4f6;
  color: #6b7280;
}

.status-reviewing {
  background: #fef3c7;
  color: #d97706;
}

.status-approved {
  background: #d1fae5;
  color: #059669;
}

.status-rejected {
  background: #fee2e2;
  color: #dc2626;
}

.status-public {
  background: #dbeafe;
  color: #2563eb;
}

.route-actions {
  display: flex;
  gap: 0.5rem;
}

.action-btn {
  padding: 0.25rem 0.75rem;
  border: none;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn.approve {
  background: #10b981;
  color: white;
}

.action-btn.approve:hover {
  background: #059669;
}

.action-btn.edit {
  background: #3b82f6;
  color: white;
}

.action-btn.edit:hover {
  background: #2563eb;
}

.action-btn.view {
  background: #10b981;
  color: white;
}

.action-btn.view:hover {
  background: #059669;
}

.action-btn.delete {
  background: #ef4444;
  color: white;
}

.action-btn.delete:hover {
  background: #dc2626;
}

.no-routes {
  text-align: center;
  padding: 3rem;
  color: #666;
}

.no-routes-content {
  max-width: 300px;
  margin: 0 auto;
}

.no-routes-content i {
  font-size: 3rem;
  color: #ddd;
  margin-bottom: 1rem;
}

.no-routes-desc {
  font-size: 0.875rem;
  color: #999;
  margin-top: 0.5rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .volunteer-center {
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
  
  .course-grid,
  .template-grid {
    grid-template-columns: 1fr;
  }
  
  .route-section,
  .activity-section,
  .video-section {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .update-certification-section {
    flex-direction: column;
    gap: 1rem;
  }

  .update-content {
    grid-template-columns: 1fr;
    gap: 1rem;
  }

  .current-info,
  .certification-status {
    width: 100%;
  }
  
  .route-upload-section {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }
  
  .routes-table {
    font-size: 0.875rem;
  }
  
  .routes-table-content th,
  .routes-table-content td {
    padding: 0.75rem 0.5rem;
  }
  
  .route-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .route-actions {
    flex-direction: column;
    gap: 0.25rem;
  }
  
  .action-btn {
    width: 100%;
    text-align: center;
  }
  
  /* 活动管理样式 */
  .activity-create-section {
    padding: 1.5rem;
  }

  .create-header {
    flex-direction: column;
    gap: 1.5rem;
    text-align: center;
  }

  .create-info {
    margin-left: 0;
  }

  .guide-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }

  .guide-item {
    padding: 1.25rem;
  }
  
  .my-activities-section {
    padding: 1rem;
  }
  
  .activities-table {
    font-size: 0.875rem;
  }
  
  .activities-table-content th,
  .activities-table-content td {
    padding: 0.75rem 0.5rem;
  }
  
  .activity-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .activity-actions {
    flex-direction: column;
    gap: 0.25rem;
  }
  
  .activity-actions .action-btn {
    width: 100%;
    text-align: center;
  }
}

  /* 活动管理样式 */
  .activity-create-section {
    background: white;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 2rem;
    margin-bottom: 2rem;
  }

  .create-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 2rem;
    padding-bottom: 1.5rem;
    border-bottom: 1px solid #f0f0f0;
  }

  .create-icon {
    width: 56px;
    height: 56px;
    border-radius: 50%;
    background: linear-gradient(135deg, #4CAF50, #45a049);
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 1.5rem;
    box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
  }

  .create-info {
    flex: 1;
    margin-left: 1.5rem;
  }

  .create-title {
    font-size: 1.5rem;
    font-weight: 600;
    color: #333;
    margin: 0 0 0.5rem 0;
  }

  .create-desc {
    color: #666;
    font-size: 0.9375rem;
    margin: 0;
    line-height: 1.5;
  }

  .create-btn {
    background: linear-gradient(135deg, #4CAF50, #45a049);
    color: white;
    border: none;
    border-radius: 8px;
    padding: 0.875rem 1.75rem;
    font-size: 0.9375rem;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
    display: flex;
    align-items: center;
    gap: 0.5rem;
    box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
  }

  .create-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(76, 175, 80, 0.3);
  }

  .create-guide {
    background: #f8f9fa;
    border-radius: 12px;
    padding: 2rem;
  }

  .guide-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
    gap: 1.5rem;
  }

  .guide-item {
    background: white;
    border-radius: 12px;
    padding: 1.5rem;
    text-align: center;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.3s ease;
  }

  .guide-item:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  }

  .guide-item .guide-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: #e8f5e9;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #4CAF50;
    font-size: 1.25rem;
    margin: 0 auto 1rem;
  }

  .guide-item .guide-title {
    font-size: 1.125rem;
    font-weight: 600;
    color: #333;
    margin: 0 0 0.75rem 0;
  }

  .guide-item .guide-desc {
    color: #666;
    font-size: 0.875rem;
    margin: 0;
    line-height: 1.5;
  }

  .activities-header {
    display: flex;
    align-items: center;
    gap: 1rem;
    margin-bottom: 1.5rem;
  }
  
  .activities-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: #e8f5e8;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #4CAF50;
    font-size: 1.25rem;
  }
  
  .activities-title {
    font-size: 1.25rem;
    font-weight: 600;
    color: #333;
    margin: 0;
  }
  
  .activities-table {
    overflow-x: auto;
  }
  
  .activities-table-content {
    width: 100%;
    border-collapse: collapse;
  }
  
  .activities-table-content th {
    background: #f8f9fa;
    padding: 1rem;
    text-align: left;
    font-weight: 600;
    color: #333;
    border-bottom: 1px solid #eee;
  }
  
  .activities-table-content td {
    padding: 1rem;
    border-bottom: 1px solid #eee;
    vertical-align: middle;
  }
  
  .activities-table-content tr:hover {
    background: #f8f9fa;
    cursor: pointer;
  }
  
  .activity-info {
    display: flex;
    align-items: center;
    gap: 1rem;
  }
  
  .activity-thumb {
    width: 48px;
    height: 48px;
    border-radius: 8px;
    object-fit: cover;
  }
  
  .activity-details {
    flex: 1;
  }
  
  .activity-name {
    font-weight: 600;
    color: #333;
    margin-bottom: 0.25rem;
  }
  
  .activity-location {
    font-size: 0.875rem;
    color: #666;
    margin-bottom: 0.25rem;
  }
  
  .activity-meta {
    font-size: 0.75rem;
    color: #999;
  }
  
  .activity-time {
    font-size: 0.875rem;
    color: #333;
  }
  
  .activity-location-small {
    font-size: 0.75rem;
    color: #666;
    margin-top: 0.25rem;
  }
  
  .activity-actions {
    display: flex;
    gap: 0.5rem;
  }
  
  .action-btn.manage {
    background: #3b82f6;
    color: white;
  }
  
  .action-btn.manage:hover {
    background: #2563eb;
  }
  
  .action-btn.review {
    background: #10b981;
    color: white;
  }
  
  .action-btn.review:hover {
    background: #059669;
  }
  
  .status-ended {
    background: #f3f4f6;
    color: #6b7280;
  }
  
  .status-cancelled {
    background: #fef2f2;
    color: #dc2626;
  }
  
  .no-activities {
    text-align: center;
    padding: 3rem;
    color: #666;
  }
  
  .no-activities-content {
    max-width: 300px;
    margin: 0 auto;
  }
  
  .no-activities-content i {
    font-size: 3rem;
    color: #ddd;
    margin-bottom: 1rem;
  }
  
     .no-activities-desc {
     font-size: 0.875rem;
     color: #999;
     margin-top: 0.5rem;
   }

   /* 视频功能区域样式 */
   .video-functions-grid {
     display: grid;
     grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
     gap: 1.5rem;
     margin-bottom: 2rem;
   }

   .video-function-card {
     background: white;
     border-radius: 12px;
     padding: 2rem;
     text-align: center;
     box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
     transition: all 0.3s ease;
     border: 1px solid #f0f0f0;
   }

   .video-function-card:hover {
     transform: translateY(-4px);
     box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
   }

   .function-icon {
     width: 64px;
     height: 64px;
     border-radius: 50%;
     background: linear-gradient(135deg, #4CAF50, #45a049);
     display: flex;
     align-items: center;
     justify-content: center;
     color: white;
     font-size: 1.75rem;
     margin: 0 auto 1.5rem;
     box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
   }

   .function-title {
     font-size: 1.25rem;
     font-weight: 600;
     color: #333;
     margin: 0 0 0.75rem 0;
   }

   .function-desc {
     color: #666;
     font-size: 0.9375rem;
     margin: 0 0 1.5rem 0;
     line-height: 1.5;
   }

   .function-btn {
     width: 100%;
     background: #f8f9fa;
     color: #333;
     border: 2px solid #e9ecef;
     border-radius: 8px;
     padding: 0.875rem 1.5rem;
     font-size: 0.9375rem;
     font-weight: 500;
     cursor: pointer;
     transition: all 0.3s ease;
     display: flex;
     align-items: center;
     justify-content: center;
     gap: 0.5rem;
   }

   .function-btn:hover {
     background: #e9ecef;
     border-color: #4CAF50;
     color: #4CAF50;
     transform: translateY(-2px);
   }

   .function-btn.primary {
     background: linear-gradient(135deg, #4CAF50, #45a049);
     color: white;
     border-color: #4CAF50;
     box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
   }

   .function-btn.primary:hover {
     background: linear-gradient(135deg, #45a049, #3d8b40);
     transform: translateY(-2px);
     box-shadow: 0 6px 16px rgba(76, 175, 80, 0.3);
   }

   /* 响应式设计 */
   @media (max-width: 768px) {
     .video-functions-grid {
       grid-template-columns: 1fr;
       gap: 1rem;
     }

     .video-function-card {
       padding: 1.5rem;
     }

     .function-icon {
       width: 56px;
       height: 56px;
       font-size: 1.5rem;
       margin-bottom: 1rem;
     }

     .function-title {
       font-size: 1.125rem;
     }

     .function-desc {
       font-size: 0.875rem;
       margin-bottom: 1rem;
     }
   }

 </style>
