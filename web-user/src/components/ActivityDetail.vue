<template>
  <div class="activity-detail-bg" v-if="activity">
    <div class="activity-detail-main">
      <!-- 第一栏：活动信息和路线图 -->
      <div class="row-box">
        <div class="info-box">
          <div class="section-title">活动信息</div>
          <div class="activity-info">
            <div class="info-item">
              <span class="label">地点：</span>
              <span class="value">{{ activity.location }}</span>
            </div>
            <div class="info-item">
              <span class="label">名称：</span>
              <span class="value">{{ activity.title }}</span>
            </div>
            <div class="info-item">
              <span class="label">时间：</span>
              <span class="value">{{ activity.time }}</span>
            </div>
            <div class="info-item">
              <span class="label">状态：</span>
              <span class="value status-badge" :class="getStatusClass()">{{ getStatusText() }}</span>
            </div>
          </div>
          <div class="activity-image">
            <img :src="activity.img || activity.routeImg" alt="活动图片" />
          </div>
        </div>
        <div class="route-map-box">
          <div class="section-title">路线图</div>
          <img :src="activity.routeImg" alt="路线图" class="route-img" />
        </div>
      </div>

      <!-- 第二栏：策划案预览 -->
      <div class="section-box">
        <div class="section-title">策划案预览</div>
        <div class="plan-preview-container">
          <div class="plan-preview-content">
            <div class="plan-item">
              <span class="plan-label">活动名称：</span>
              <span class="plan-value">{{ activity.plan?.title || activity.title }}</span>
            </div>
            <div class="plan-item">
              <span class="plan-label">活动时间：</span>
              <span class="plan-value">{{ activity.plan?.time || activity.time }}</span>
            </div>
            <div class="plan-item">
              <span class="plan-label">途中活动：</span>
              <span class="plan-value">{{ activity.plan?.activities || '徒步、摄影、野餐' }}</span>
            </div>
            <div class="plan-item">
              <span class="plan-label">活动流程：</span>
              <span class="plan-value">{{ activity.plan?.process || '集合→徒步→休息→返回' }}</span>
            </div>
            <div class="plan-item">
              <span class="plan-label">注意事项：</span>
              <span class="plan-value">{{ activity.plan?.notes || '请携带足够的水和食物，注意安全' }}</span>
            </div>
          </div>
          <button class="preview-btn" @click="showFullPlan">查看完整策划案</button>
        </div>
      </div>

      <!-- 第三栏：海报预览 -->
      <div class="section-box">
        <div class="section-title">活动海报</div>
        <div class="poster-preview-container">
          <div class="poster-preview">
            <img v-if="activity.posterUrl" :src="activity.posterUrl" alt="活动海报" class="poster-img" />
            <div v-else class="no-poster">暂无海报</div>
          </div>
          <button class="preview-btn" @click="showFullPoster">查看完整海报</button>
        </div>
      </div>

      <!-- 底部按钮 -->
      <div class="bottom-actions">
        <button v-if="currentStatus === '可报名' && !hasJoined" class="action-btn register-btn" @click="registerActivity">
          报名活动
        </button>
        <button v-else-if="currentStatus === '可报名' && hasJoined" class="action-btn register-btn" disabled>
          已报名
        </button>
        <button v-if="currentStatus === '结束'" class="action-btn forum-btn" @click="goToForum">
          论坛评价
        </button>
      </div>
    </div>

    <!-- 右侧边栏 -->
    <div class="activity-detail-sidebar">
      <div class="sidebar-block">
        <div class="sidebar-title">组织者联系方式</div>
        <div class="contact-list">
          <div v-for="organizer in activity.organizers" :key="organizer.phone" class="contact-item">
            <div class="contact-name">{{ organizer.name }}</div>
            <div class="contact-phone">{{ organizer.phone }}</div>
          </div>
        </div>
      </div>

      <div class="sidebar-block">
        <div class="sidebar-title">报名人数</div>
        <div class="participant-count">
          <div class="count-number">{{ activity.participants?.length || 0 }}</div>
          <div class="count-label">人已报名</div>
        </div>
        <div class="participant-list">
          <div v-for="participant in activity.participants" :key="participant.phone || participant.name" class="participant-item">
            {{ participant.name || participant.username }}
          </div>
        </div>
      </div>

      <div class="sidebar-block">
        <div class="sidebar-title">活动状态</div>
        <div class="status-info">
          <div class="status-badge" :class="getStatusClass()">{{ getStatusText() }}</div>
          <div class="status-desc">{{ getStatusDescription() }}</div>
        </div>
      </div>
    </div>

    <!-- 模态框 -->
    <div v-if="showModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ modalTitle }}</h3>
          <button class="close-btn" @click="closeModal">×</button>
        </div>
        <div class="modal-body">
          <div v-if="modalType === 'plan'" class="full-plan">
            <h4>完整策划案</h4>
            <div class="plan-content">
              <p><strong>活动名称：</strong>{{ activity.plan?.title || activity.title }}</p>
              <p><strong>活动时间：</strong>{{ activity.plan?.time || activity.time }}</p>
              <p><strong>活动地点：</strong>{{ activity.location }}</p>
              <p><strong>活动类型：</strong>{{ activity.type || '徒步' }}</p>
              <p><strong>途中活动：</strong>{{ activity.plan?.activities || '徒步、摄影、野餐' }}</p>
              <p><strong>活动流程：</strong></p>
              <ul>
                <li>08:00 - 集合签到</li>
                <li>08:30 - 开始徒步</li>
                <li>12:00 - 午餐休息</li>
                <li>14:00 - 继续徒步</li>
                <li>17:00 - 返回集合点</li>
              </ul>
              <p><strong>注意事项：</strong></p>
              <ul>
                <li>{{ activity.plan?.notes || '请携带足够的水和食物，注意安全' }}</li>
                <li>请穿着合适的运动鞋和服装</li>
                <li>请携带防晒用品和雨具</li>
                <li>请遵守团队纪律，不要单独行动</li>
              </ul>
            </div>
          </div>
          <div v-else-if="modalType === 'poster'" class="full-poster">
            <img v-if="activity.posterUrl" :src="activity.posterUrl" alt="完整海报" class="full-poster-img" />
            <div v-else class="no-poster">暂无海报</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import routeImg1 from '../assets/recommend1.jpeg'
import routeImg2 from '../assets/recommend2.jpeg'
import routeImg3 from '../assets/recommend3.jpeg'
import routeImg4 from '../assets/recommend4.jpeg'
import routeImg5 from '../assets/recommend5.jpeg'
import routeImg6 from '../assets/recommend6.jpeg'

const activityData = [
  {
    id: 1,
    title: '双龙潭环线遇上彩虹重的大彩虹',
    time: '2024-07-01',
    location: '双龙潭',
    type: '环线',
    status: '可报名',
    img: routeImg1,
    routeImg: routeImg1,
    planPdf: '',
    posterPdf: '',
    organizers: [ { name: '张老师', phone: '13800000001' } ],
    participants: [ { name: '李明', phone: '13900000001' }, { name: '王芳', phone: '13900000002' } ],
    plan: {
      title: '双龙潭环线徒步',
      time: '2024-07-01 08:00-17:00',
      activities: '徒步、摄影、野餐',
      process: '集合→徒步→休息→返回',
      notes: '请携带足够的水和食物，注意安全'
    }
  },
  {
    id: 2,
    title: '哈巴黑海小环线，找到了像梦境的海子',
    time: '2024-07-10',
    location: '哈巴黑海',
    type: '环线',
    status: '进行中',
    img: routeImg2,
    routeImg: routeImg2,
    planPdf: '',
    posterPdf: '',
    organizers: [ { name: '王老师', phone: '13800000002' } ],
    participants: [ { name: '赵强', phone: '13900000003' } ],
    plan: {
      title: '哈巴黑海小环线',
      time: '2024-07-10 08:00-17:00',
      activities: '徒步、摄影、野餐',
      process: '集合→徒步→休息→返回',
      notes: '请携带足够的水和食物，注意安全'
    }
  },
  {
    id: 3,
    title: '梅里北坡徒步',
    time: '2024-06-15',
    location: '梅里北坡',
    type: '穿越',
    status: '结束',
    img: routeImg3,
    routeImg: routeImg3,
    planPdf: '',
    posterPdf: '',
    organizers: [ { name: '李老师', phone: '13800000003' } ],
    participants: [ { name: '张三', phone: '13900000004' }, { name: '李四', phone: '13900000005' }, { name: '王五', phone: '13900000006' } ],
    plan: {
      title: '梅里北坡徒步',
      time: '2024-06-15 08:00-17:00',
      activities: '徒步、摄影、野餐',
      process: '集合→徒步→休息→返回',
      notes: '请携带足够的水和食物，注意安全'
    }
  }
]

export default {
  data() {
    return {
      activity: null,
      showModal: false,
      modalType: '',
      modalTitle: '',
      hasJoined: false
    }
  },
  computed: {
    currentStatus() {
      // 保留“审核中”显示
      if (this.activity && this.activity.status === '审核中') return '审核中'
      // 基于日期计算：活动日前=可报名；当天=进行中；活动后=结束
      const date = this.extractActivityDate()
      if (!date) return this.activity?.status || '可报名'
      const today = new Date()
      const dayStart = new Date(today.getFullYear(), today.getMonth(), today.getDate())
      const activityDay = new Date(date.getFullYear(), date.getMonth(), date.getDate())
      if (activityDay.getTime() > dayStart.getTime()) return '可报名'
      if (activityDay.getTime() === dayStart.getTime()) return '进行中'
      return '结束'
    }
  },
  mounted() {
    // 优先从 query 获取
    const activityParam = this.$route.query.activity
    if (activityParam) {
      try {
        this.activity = JSON.parse(activityParam)
      } catch (e) {}
    } else {
      // 兜底：从 localStorage 查找或使用示例数据
      const arr = JSON.parse(localStorage.getItem('organizedActivities') || '[]')
      const id = this.$route.params.id
      this.activity = arr.find(a => String(a.id) === String(id)) || 
                     activityData.find(a => String(a.id) === String(id)) || 
                     activityData[0]
    }
    if (!this.activity) {
      // 兜底示例
      const id = this.$route.params.id
      const demo = (Array.isArray(activityData) ? activityData : []).find(a => String(a.id) === String(id))
      this.activity = demo || (Array.isArray(activityData) ? activityData[0] : null)
    }
    this.checkJoined()
  },
  methods: {
    extractActivityDate() {
      try {
        const raw = this.activity?.time || this.activity?.plan?.time
        if (!raw) return null
        const match = String(raw).match(/\d{4}-\d{2}-\d{2}/)
        if (match) return new Date(match[0])
        const d = new Date(raw)
        return isNaN(d.getTime()) ? null : d
      } catch {
        return null
      }
    },
    checkJoined() {
      const arr = JSON.parse(localStorage.getItem('joinedActivities') || '[]')
      this.hasJoined = Array.isArray(arr) && this.activity ? arr.some(a => String(a.id) === String(this.activity.id)) : false
    },
    getStatusText() {
      const s = this.currentStatus
      if (s === '结束') return '已结束'
      return s || '未知状态'
    },
    getStatusClass() {
      const s = this.currentStatus
      const classMap = {
        '可报名': 'status-available',
        '进行中': 'status-ongoing',
        '结束': 'status-ended',
        '审核中': 'status-pending'
      }
      return classMap[s] || 'status-unknown'
    },
    getStatusDescription() {
      const s = this.currentStatus
      const descMap = {
        '可报名': '活动正在接受报名，欢迎参加！',
        '进行中': '活动正在进行中，请关注活动进展。',
        '结束': '活动已结束，可以查看论坛评价。',
        '审核中': '活动正在审核，暂不可报名。'
      }
      return descMap[s] || '状态未知'
    },
    showFullPlan() {
      this.modalType = 'plan'
      this.modalTitle = '完整策划案'
      this.showModal = true
    },
    showFullPoster() {
      this.modalType = 'poster'
      this.modalTitle = '完整海报'
      this.showModal = true
    },
    closeModal() {
      this.showModal = false
    },
    registerActivity() {
      if (this.hasJoined) return
      if (!this.activity) return
      const arr = JSON.parse(localStorage.getItem('joinedActivities') || '[]')
      const list = Array.isArray(arr) ? arr : []
      if (!list.some(a => String(a.id) === String(this.activity.id))) {
        const toSave = {
          id: this.activity.id,
          title: this.activity.title,
          time: this.activity.time || this.activity.plan?.time || '',
          location: this.activity.location || '',
          img: this.activity.img || this.activity.routeImg || '',
          routeImg: this.activity.routeImg || this.activity.img || ''
        }
        list.push(toSave)
        localStorage.setItem('joinedActivities', JSON.stringify(list))
      }
      // 同步参与者列表计数
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      if (!this.activity.participants) this.activity.participants = []
      if (!this.activity.participants.some(p => (p.phone && user.phone && p.phone === user.phone) || (p.name && user.username && p.name === user.username))) {
        this.activity.participants.push({ name: user.username || '我', phone: user.phone || '' })
      }
      this.hasJoined = true
      window.dispatchEvent(new Event('joined-activities-changed'))
      alert('报名成功！')
    },
    goToForum() {
      this.$router.push({
        name: 'forum-detail',
        params: { id: this.activity.id }
      })
    }
  }
}
</script>

<style scoped>
.activity-detail-bg {
  display: flex;
  background: #eaf7fa;
  min-height: 100vh;
  padding: 2rem 0;
}
.activity-detail-main {
  flex: 1;
  max-width: 900px;
  margin: 0 auto;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px 0 rgba(60,120,180,0.08);
  padding: 2rem 2.5rem;
}
.row-box {
  display: flex;
  align-items: flex-start;
  margin-bottom: 2.2rem;
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem 2rem;
  box-shadow: 0 1px 4px rgba(60,120,180,0.04);
}
.info-box {
  flex: 1;
  min-width: 180px;
}
.route-map-box {
  flex: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.route-img {
  width: 320px;
  height: 180px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(60,120,180,0.08);
}
.section-title {
  font-size: 1.1rem;
  font-weight: bold;
  color: #1abc9c;
  margin-bottom: 1rem;
}
.section-box {
  margin-bottom: 2.2rem;
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem 2rem;
  box-shadow: 0 1px 4px rgba(60,120,180,0.04);
}
.activity-info {
  margin-bottom: 1rem;
}
.info-item {
  display: flex;
  margin-bottom: 0.5rem;
}
.label {
  font-weight: bold;
  color: #666;
  min-width: 60px;
}
.value {
  color: #333;
}
.activity-image {
  margin-top: 1rem;
}
.activity-image img {
  width: 120px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}
.status-badge {
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 0.9rem;
  font-weight: bold;
}
.status-available {
  background-color: #d4edda;
  color: #155724;
}
.status-ongoing {
  background-color: #fff3cd;
  color: #856404;
}
.status-ended {
  background-color: #f8d7da;
  color: #721c24;
}
.status-pending {
  background-color: #e2e3e5;
  color: #555;
}
.status-unknown {
  background-color: #e2e3e5;
  color: #383d41;
}
.plan-preview-container, .poster-preview-container {
  position: relative;
}
.plan-preview-content {
  background: #fff;
  border-radius: 8px;
  padding: 1rem;
  margin-bottom: 1rem;
}
.plan-item {
  display: flex;
  margin-bottom: 0.8rem;
}
.plan-label {
  font-weight: bold;
  color: #666;
  min-width: 80px;
}
.plan-value {
  color: #333;
  flex: 1;
}
.poster-preview {
  text-align: center;
  margin-bottom: 1rem;
}
.poster-img {
  max-width: 300px;
  max-height: 200px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(60,120,180,0.08);
}
.no-poster {
  color: #aaa;
  padding: 2rem;
  background: #f5f5f5;
  border-radius: 8px;
}
.preview-btn {
  background: #1abc9c;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 0.5rem 1rem;
  cursor: pointer;
  font-size: 0.9rem;
}
.preview-btn:hover {
  background: #16a085;
}
.bottom-actions {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #eee;
}
.action-btn {
  padding: 0.8rem 2rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
}
.register-btn {
  background: #1abc9c;
  color: #fff;
}
.register-btn:hover {
  background: #16a085;
}
.forum-btn {
  background: #6366f1;
  color: #fff;
}
.forum-btn:hover {
  background: #5856eb;
}
.activity-detail-sidebar {
  width: 260px;
  margin-left: 2rem;
  background: #f6fcff;
  border-radius: 16px;
  box-shadow: 0 2px 8px 0 rgba(60,120,180,0.08);
  padding: 2rem 1.2rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
  height: fit-content;
}
.sidebar-block {
  margin-bottom: 1.5rem;
}
.sidebar-title {
  font-size: 1rem;
  font-weight: bold;
  color: #1abc9c;
  margin-bottom: 0.8rem;
}
.contact-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}
.contact-item {
  background: #fff;
  border-radius: 8px;
  padding: 0.8rem;
  box-shadow: 0 1px 4px rgba(60,120,180,0.04);
}
.contact-name {
  font-weight: bold;
  color: #333;
  margin-bottom: 0.3rem;
}
.contact-phone {
  color: #666;
  font-size: 0.9rem;
}
.participant-count {
  text-align: center;
  margin-bottom: 1rem;
}
.count-number {
  font-size: 2rem;
  font-weight: bold;
  color: #1abc9c;
}
.count-label {
  color: #666;
  font-size: 0.9rem;
}
.participant-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}
.participant-item {
  background: #fff;
  border-radius: 6px;
  padding: 0.3rem 0.6rem;
  font-size: 0.8rem;
  color: #333;
  box-shadow: 0 1px 2px rgba(60,120,180,0.04);
}
.status-info {
  text-align: center;
}
.status-desc {
  margin-top: 0.5rem;
  color: #666;
  font-size: 0.9rem;
}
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
  background: #fff;
  border-radius: 12px;
  max-width: 600px;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  border-bottom: 1px solid #eee;
}
.modal-header h3 {
  margin: 0;
  color: #333;
}
.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
}
.close-btn:hover {
  color: #333;
}
.modal-body {
  padding: 2rem;
}
.full-plan h4 {
  color: #1abc9c;
  margin-bottom: 1rem;
}
.plan-content p {
  margin-bottom: 0.8rem;
}
.plan-content ul {
  margin-left: 1.5rem;
  margin-bottom: 1rem;
}
.plan-content li {
  margin-bottom: 0.3rem;
}
.full-poster-img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
}
.action-btn[disabled] {
  opacity: 0.6;
  cursor: not-allowed;
}
@media (max-width: 1100px) {
  .activity-detail-bg { flex-direction: column; }
  .activity-detail-sidebar { width: 100%; margin-left: 0; margin-top: 2rem; }
  .row-box { flex-direction: column; }
  .route-map-box { margin-top: 1rem; }
}
</style>
