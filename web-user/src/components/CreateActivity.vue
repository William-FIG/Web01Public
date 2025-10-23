<template>
  <div class="create-activity-page">
    <div class="container">
      <div class="main-content">
        <h1 class="page-title">创建新活动</h1>
        
        <!-- 状态指示器 -->
        <div class="status-indicator">
          <div 
            :class="['status-step', { active: currentStep === 'route', completed: completedSteps.includes('route') }]" 
            @click="jumpToStep('route')"
          >
            <i class="fas fa-map-marked-alt"></i>
            <span>选择路线</span>
          </div>
          <div 
            :class="['status-step', { active: currentStep === 'plan', completed: completedSteps.includes('plan') }]" 
            @click="jumpToStep('plan')"
          >
            <i class="fas fa-file-alt"></i>
            <span>策划案</span>
          </div>
          <div 
            :class="['status-step', { active: currentStep === 'poster', completed: completedSteps.includes('poster') }]" 
            @click="jumpToStep('poster')"
          >
            <i class="fas fa-image"></i>
            <span>海报</span>
          </div>
          <div 
            :class="['status-step', { active: currentStep === 'publish', completed: completedSteps.includes('publish') }]" 
            @click="jumpToStep('publish')"
          >
            <i class="fas fa-paper-plane"></i>
            <span>发布活动</span>
          </div>
        </div>

        <div class="create-activity-container">
          <!-- 路线选择模块 -->
          <div v-if="currentStep === 'route'" class="module active">
            <div class="section">
              <h3 class="section-title">
                <i class="fas fa-map-marked-alt"></i>
                选择活动路线
              </h3>
              <div class="route-selection">
                <p>请从您的路线库中选择一条路线作为活动路线：</p>
                <div class="route-grid" v-if="approvedRoutes.length > 0">
                  <div 
                    v-for="route in approvedRoutes" 
                    :key="route.id"
                    :class="['route-card', { selected: selectedRoute && selectedRoute.id === route.id }]"
                    @click="selectRoute(route)"
                  >
                    <h4>{{ route.displayName }}</h4>
                    <div class="route-meta">
                      <p><i class="fas fa-map-marker-alt"></i> 地点: {{ route.city }}</p>
                      <p><i class="fas fa-route"></i> 长度: {{ route.length }}km</p>
                      <p><i class="fas fa-clock"></i> 预计时长: {{ getEstimatedDuration(route.length) }}</p>
                      <p><i class="fas fa-child"></i> 适合年龄: {{ getAgeRange(route.tags) }}</p>
                      <p><i class="fas fa-calendar"></i> 创建时间: {{ formatDate(route.uploadTime) }}</p>
                    </div>
                  </div>
                </div>
                <div v-else class="no-routes-message">
                  <i class="fas fa-info-circle"></i>
                  <p>您还没有审核通过的路线</p>
                  <p>请先在"义工中心" → "我的路线库"中创建并提交路线审核</p>
                </div>
              </div>
              <div class="step-actions">
                <button 
                  class="btn btn-primary" 
                  @click="nextStep('plan')" 
                  :disabled="!selectedRoute"
                >
                  下一步：创建策划案 <i class="fas fa-arrow-right"></i>
                </button>
                <button 
                  class="btn btn-secondary" 
                  @click="jumpToStep('publish')" 
                  :disabled="!selectedRoute"
                >
                  <i class="fas fa-forward"></i> 跳过，直接发布活动
                </button>
              </div>
            </div>
          </div>

          <!-- 策划案模块 -->
          <div v-if="currentStep === 'plan'" class="module active">
            <div class="section">
              <h3 class="section-title">
                <i class="fas fa-file-alt"></i>
                活动策划案
              </h3>
              <div class="plan-form">
                <div class="form-group">
                  <label>活动名称</label>
                  <input v-model="activityForm.title" type="text" placeholder="请输入活动名称">
                </div>
                <div class="form-group">
                  <label>活动时间</label>
                  <input v-model="activityForm.time" type="datetime-local">
                </div>
                <div class="form-group">
                  <label>活动地点</label>
                  <input v-model="activityForm.location" type="text" readonly>
                </div>
                <div class="form-group">
                  <label>途中活动</label>
                  <textarea v-model="activityForm.activities" rows="3" placeholder="例如：徒步、摄影、野餐、自然观察等"></textarea>
                </div>
                <div class="form-group">
                  <label>活动流程</label>
                  <textarea v-model="activityForm.process" rows="3" placeholder="例如：集合→徒步→休息→返回"></textarea>
                </div>
                <div class="form-group">
                  <label>注意事项</label>
                  <textarea v-model="activityForm.notes" rows="3" placeholder="例如：请携带足够的水和食物，注意安全"></textarea>
                </div>
                <button class="btn btn-primary" @click="generatePlan">
                  <i class="fas fa-magic"></i> 生成策划案
                </button>
              </div>
              
              <div v-if="planGenerated" class="plan-preview">
                <h4>策划案预览</h4>
                <div class="plan-item">
                  <strong>活动名称：</strong><span>{{ activityForm.title }}</span>
                </div>
                <div class="plan-item">
                  <strong>活动时间：</strong><span>{{ formatDateTime(activityForm.time) }}</span>
                </div>
                <div class="plan-item">
                  <strong>活动地点：</strong><span>{{ activityForm.location }}</span>
                </div>
                <div class="plan-item">
                  <strong>途中活动：</strong><span>{{ activityForm.activities || '待填写' }}</span>
                </div>
                <div class="plan-item">
                  <strong>活动流程：</strong><span>{{ activityForm.process || '待填写' }}</span>
                </div>
                <div class="plan-item">
                  <strong>注意事项：</strong><span>{{ activityForm.notes || '待填写' }}</span>
                </div>
              </div>
              
              <div class="step-actions">
                <button class="btn btn-secondary" @click="prevStep('route')">
                  <i class="fas fa-arrow-left"></i> 上一步
                </button>
                <button 
                  class="btn btn-primary" 
                  @click="nextStep('poster')" 
                  :disabled="!planGenerated"
                >
                  下一步：生成海报 <i class="fas fa-arrow-right"></i>
                </button>
                <button class="btn btn-secondary" @click="jumpToStep('publish')">
                  <i class="fas fa-forward"></i> 跳过，直接发布活动
                </button>
              </div>
            </div>
          </div>

          <!-- 海报模块 -->
          <div v-if="currentStep === 'poster'" class="module active">
            <div class="section">
              <h3 class="section-title">
                <i class="fas fa-image"></i>
                活动海报
              </h3>
              <div class="poster-preview">
                <h2 class="poster-title">{{ activityForm.title || '活动名称' }}</h2>
                <div class="poster-info">
                  <p><strong>时间：</strong><span>{{ formatDateTime(activityForm.time) || '待填写' }}</span></p>
                  <p><strong>地点：</strong><span>{{ activityForm.location || '待填写' }}</span></p>
                  <p><strong>活动：</strong><span>{{ activityForm.activities || '待填写' }}</span></p>
                </div>
                <div class="poster-footer">
                  <p>欢迎参加我们的亲子徒步活动！</p>
                </div>
              </div>
              <button class="btn btn-success" @click="generatePoster">
                <i class="fas fa-image"></i> 生成海报
              </button>
              
              <div class="step-actions">
                <button class="btn btn-secondary" @click="prevStep('plan')">
                  <i class="fas fa-arrow-left"></i> 上一步
                </button>
                <button 
                  class="btn btn-primary" 
                  @click="nextStep('publish')" 
                  :disabled="!posterGenerated"
                >
                  下一步：发布活动 <i class="fas fa-arrow-right"></i>
                </button>
                <button class="btn btn-secondary" @click="jumpToStep('publish')">
                  <i class="fas fa-forward"></i> 跳过，直接发布活动
                </button>
              </div>
            </div>
          </div>

          <!-- 发布活动模块 -->
          <div v-if="currentStep === 'publish'" class="module active">
            <div class="section">
              <h3 class="section-title">
                <i class="fas fa-paper-plane"></i>
                发布活动
              </h3>
              <div class="success-message">
                <i class="fas fa-check-circle"></i>
                恭喜！您的活动已准备就绪，可以发布了。
              </div>
              
              <div class="info-message">
                <i class="fas fa-info-circle"></i>
                <strong>提示：</strong>您可以选择现在发布活动，后续在活动管理页面继续完善策划案和海报。选择路线后即可发布活动！
              </div>
              
              <div class="form-group">
                <label>活动简介</label>
                <textarea v-model="activityForm.description" rows="4" placeholder="请简要描述您的活动，吸引更多家庭参与..."></textarea>
              </div>
              
              <div class="form-group">
                <label>最大参与人数</label>
                <input v-model="activityForm.maxParticipants" type="number" placeholder="例如：30" min="1">
              </div>
              
              <div class="form-group">
                <label>活动费用（元/人）</label>
                <input v-model="activityForm.fee" type="number" placeholder="例如：50" min="0">
              </div>
              
              <!-- 组织者信息 -->
              <div class="section">
                <h3 class="section-title">
                  <i class="fas fa-user"></i>
                  组织者信息
                </h3>
                <div class="form-group">
                  <label>组织者名称</label>
                  <input v-model="activityForm.organizerName" type="text" placeholder="例如：自然探索团队" required>
                </div>
                <div class="form-group">
                  <label>联系电话</label>
                  <input v-model="activityForm.organizerPhone" type="tel" placeholder="例如：13800138000" required>
                </div>
                <div class="form-group">
                  <label>微信号</label>
                  <input v-model="activityForm.organizerWechat" type="text" placeholder="例如：nature_explorer" required>
                </div>
                <div class="form-group">
                  <label>组织者头像</label>
                  <div class="image-upload">
                    <img :src="activityForm.organizerAvatar" alt="组织者头像" class="avatar-preview" />
                    <input type="file" @change="handleOrganizerAvatarUpload" accept="image/*">
                  </div>
                  <small>支持 JPG、PNG 格式，建议尺寸 200x200 像素</small>
                </div>
              </div>
              
              <!-- 活动图片 -->
              <div class="section">
                <h3 class="section-title">
                  <i class="fas fa-image"></i>
                  活动封面图片
                </h3>
                <div class="form-group">
                  <label>活动封面图片</label>
                  <div class="image-upload">
                    <img :src="activityForm.coverImage" alt="活动封面" class="cover-preview" />
                    <input type="file" @change="handleCoverImageUpload" accept="image/*">
                  </div>
                  <small>支持 JPG、PNG 格式，建议尺寸 800x600 像素</small>
                </div>
              </div>
              
              <button class="btn btn-success" @click="publishActivity" :disabled="!canPublish">
                <i class="fas fa-paper-plane"></i> 确认发布活动
              </button>
              
              <div class="step-actions">
                <button class="btn btn-secondary" @click="prevStep('poster')">
                  <i class="fas fa-arrow-left"></i> 上一步
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'CreateActivity',
  data() {
    return {
      currentStep: 'route',
      completedSteps: [],
      selectedRoute: null,
      approvedRoutes: [],
      planGenerated: false,
      posterGenerated: false,
      activityForm: {
        title: '',
        time: '',
        location: '',
        activities: '',
        process: '',
        notes: '',
        description: '',
        maxParticipants: '',
        fee: '',
        organizerName: '',
        organizerPhone: '',
        organizerWechat: '',
        organizerAvatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=64&h=64&fit=crop&crop=face',
        coverImage: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400&h=300&fit=crop'
      }
    }
  },
  computed: {
    canPublish() {
      return this.selectedRoute && 
             this.activityForm.description && 
             this.activityForm.maxParticipants && 
             this.activityForm.organizerName && 
             this.activityForm.organizerPhone && 
             this.activityForm.organizerWechat
    }
  },
  mounted() {
    this.loadApprovedRoutes()
    this.setDefaultTime()
  },
  methods: {
    async loadApprovedRoutes() {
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
          // 过滤出审核通过的路线
          this.approvedRoutes = (data.data || []).filter(route => route.reviewStatus === 'approved')
        } catch (error) {
          console.error('获取路线失败:', error)
          this.approvedRoutes = []
        }
      }
    },
    
    selectRoute(route) {
      this.selectedRoute = {
        id: route.id,
        name: route.displayName,
        location: route.city,
        duration: route.length,
        age: this.getAgeRange(route.tags)
      }
      this.activityForm.location = route.city
    },
    
    nextStep(step) {
      if (step === 'plan' && !this.selectedRoute) {
        alert('请先选择一条路线')
        return
      }
      
      this.currentStep = step
      if (!this.completedSteps.includes(step)) {
        this.completedSteps.push(step)
      }
    },
    
    prevStep(step) {
      this.currentStep = step
    },
    
    jumpToStep(step) {
      if ((step === 'plan' || step === 'poster' || step === 'publish') && !this.selectedRoute) {
        alert('请先选择一条路线')
        return
      }
      
      this.currentStep = step
      if (!this.completedSteps.includes(step)) {
        this.completedSteps.push(step)
      }
    },
    
    generatePlan() {
      if (!this.activityForm.title || !this.activityForm.time) {
        alert('请填写活动名称和时间')
        return
      }
      
      this.planGenerated = true
      alert('策划案生成成功！')
    },
    
    generatePoster() {
      this.posterGenerated = true
      alert('海报生成成功！')
    },
    
    async publishActivity() {
      try {
        if (!this.canPublish) {
          alert('请填写完整的活动信息')
          return
        }
        
        const activityData = {
          title: this.activityForm.title || this.selectedRoute.name + '活动',
          time: this.activityForm.time || new Date().toISOString().slice(0, 16),
          location: this.selectedRoute.location,
          description: this.activityForm.description,
          maxParticipants: parseInt(this.activityForm.maxParticipants),
          fee: parseInt(this.activityForm.fee) || 0,
          organizerName: this.activityForm.organizerName,
          organizerPhone: this.activityForm.organizerPhone,
          organizerWechat: this.activityForm.organizerWechat,
          organizerAvatar: this.activityForm.organizerAvatar,
          coverImage: this.activityForm.coverImage,
          routeId: this.selectedRoute.id,
          routeName: this.selectedRoute.name,
          activities: this.activityForm.activities,
          process: this.activityForm.process,
          notes: this.activityForm.notes,
          hasPlan: this.planGenerated,
          hasPoster: this.posterGenerated
        }
        
        const token = localStorage.getItem('token')
        const res = await fetch('/api/activity/create', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + token
          },
          body: JSON.stringify(activityData)
        })
        
        const data = await res.json()
        if (data.code === 0) {
          alert('活动发布成功！正在等待审核...')
          this.$router.push('/volunteer-center')
        } else {
          alert('发布失败：' + data.msg)
        }
      } catch (error) {
        console.error('发布活动失败:', error)
        alert('发布失败，请重试')
      }
    },
    
    handleOrganizerAvatarUpload(event) {
      const file = event.target.files[0]
      if (file) {
        this.uploadImage(file, 'organizerAvatar')
      }
    },
    
    handleCoverImageUpload(event) {
      const file = event.target.files[0]
      if (file) {
        this.uploadImage(file, 'coverImage')
      }
    },
    
    async uploadImage(file, type) {
      try {
        const formData = new FormData()
        formData.append('file', file)
        
        const token = localStorage.getItem('token')
        const res = await fetch('/api/upload/image', {
          method: 'POST',
          headers: {
            'Authorization': 'Bearer ' + token
          },
          body: formData
        })
        
        const data = await res.json()
        if (data.code === 0) {
          this.activityForm[type] = data.data.url
        } else {
          alert('图片上传失败：' + data.msg)
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        alert('图片上传失败，请重试')
      }
    },
    
    getEstimatedDuration(length) {
      const len = parseInt(length) || 5
      if (len <= 3) return '1-2小时'
      if (len <= 5) return '2-3小时'
      if (len <= 8) return '3-4小时'
      return '4-5小时'
    },
    
    getAgeRange(tags) {
      if (tags && tags.includes('亲子友好')) return '4-12岁'
      return '6-15岁'
    },
    
    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN')
    },
    
    formatDateTime(dateTimeString) {
      if (!dateTimeString) return ''
      const date = new Date(dateTimeString)
      return date.toLocaleString('zh-CN')
    },
    
    setDefaultTime() {
      const tomorrow = new Date()
      tomorrow.setDate(tomorrow.getDate() + 1)
      tomorrow.setHours(10, 0, 0, 0)
      this.activityForm.time = tomorrow.toISOString().slice(0, 16)
    }
  }
}
</script>

<style scoped>
.create-activity-page {
  background-color: #f8fafc;
  min-height: 100vh;
  padding: 2rem 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  text-align: center;
  font-size: 2.5rem;
  color: #4CAF50;
  margin-bottom: 3rem;
  font-weight: bold;
}

.status-indicator {
  display: flex;
  justify-content: space-between;
  margin-bottom: 2rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 12px;
}

.status-step {
  display: flex;
  align-items: center;
  color: #666;
  cursor: pointer;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.status-step.active {
  color: #4CAF50;
  font-weight: bold;
  background: rgba(76, 175, 80, 0.1);
}

.status-step.completed {
  color: #28a745;
}

.status-step i {
  margin-right: 0.5rem;
}

.status-step:hover {
  opacity: 0.8;
  transform: translateY(-1px);
}

.create-activity-container {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  padding: 2rem;
  margin-bottom: 2rem;
}

.section {
  margin-bottom: 3rem;
  border-bottom: 1px solid #eee;
  padding-bottom: 2rem;
}

.section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.section-title {
  font-size: 1.5rem;
  color: #2c3e50;
  margin-bottom: 1.5rem;
  border-bottom: 3px solid #4CAF50;
  padding-bottom: 0.5rem;
  display: flex;
  align-items: center;
}

.section-title i {
  margin-right: 10px;
  color: #4CAF50;
}

.route-selection {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1rem;
}

.route-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}

.route-card {
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  padding: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.route-card:hover {
  border-color: #4CAF50;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.route-card.selected {
  border-color: #4CAF50;
  background: #f1f8e9;
}

.route-card h4 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.route-meta {
  color: #666;
  font-size: 0.9rem;
}

.route-meta p {
  margin-bottom: 0.25rem;
}

.no-routes-message {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.no-routes-message i {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #ddd;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  font-weight: bold;
  color: #555;
  margin-bottom: 0.5rem;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.2s;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
  outline: none;
  border-color: #4CAF50;
  box-shadow: 0 0 0 3px rgba(76, 175, 80, 0.1);
}

.btn {
  padding: 0.8rem 2rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary {
  background: #4CAF50;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #45a049;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.btn-secondary {
  background: #6c757d;
  color: white;
}

.btn-secondary:hover:not(:disabled) {
  background: #5a6268;
}

.btn-success {
  background: #28a745;
  color: white;
}

.btn-success:hover:not(:disabled) {
  background: #218838;
}

.step-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
  flex-wrap: wrap;
}

.plan-preview {
  background: white;
  border: 2px solid #4CAF50;
  border-radius: 12px;
  padding: 2rem;
  margin-top: 1rem;
}

.plan-item {
  margin-bottom: 1rem;
  padding: 0.5rem 0;
  border-bottom: 1px solid #f0f0f0;
}

.plan-item:last-child {
  border-bottom: none;
}

.plan-item strong {
  color: #4CAF50;
}

.poster-preview {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 2rem;
  text-align: center;
  color: white;
  margin-bottom: 1rem;
}

.poster-title {
  font-size: 2rem;
  margin-bottom: 1rem;
  font-weight: bold;
}

.poster-info {
  margin-bottom: 1rem;
}

.poster-info p {
  margin-bottom: 0.5rem;
}

.poster-footer {
  font-style: italic;
  opacity: 0.9;
}

.success-message {
  background: #d4edda;
  color: #155724;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  border: 1px solid #c3e6cb;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.info-message {
  background: #e3f2fd;
  color: #1565c0;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  border: 1px solid #bbdefb;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.image-upload {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.avatar-preview {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e0e0e0;
}

.cover-preview {
  width: 200px;
  height: 150px;
  border-radius: 8px;
  object-fit: cover;
  border: 2px solid #e0e0e0;
}

.image-upload input[type="file"] {
  flex: 1;
  padding: 0.75rem 1rem;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 0.9375rem;
  color: #333;
  cursor: pointer;
  background: #f9f9f9;
}

.image-upload input[type="file"]::-webkit-file-upload-button {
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

.image-upload input[type="file"]::-webkit-file-upload-button:hover {
  background: #3d8b40;
}

small {
  color: #666;
  margin-top: 0.5rem;
  display: block;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    padding: 10px;
  }
  
  .page-title {
    font-size: 2rem;
  }
  
  .route-grid {
    grid-template-columns: 1fr;
  }
  
  .status-indicator {
    flex-direction: column;
    gap: 1rem;
  }
  
  .step-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
    justify-content: center;
  }
  
  .image-upload {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style> 