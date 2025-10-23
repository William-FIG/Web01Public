<template>
  <div class="review-page-container">
    <div class="status-box">
      <span>审核状态：</span>
      <span :class="statusClass">{{ statusText }}</span>
    </div>
    <div class="section">
      <h3>路线与策划案</h3>
      <div v-if="route">
        <RouteDetail :kmlName="route.name" :editable="false" />
        <div class="route-name">路线名称：{{ route.displayName }}</div>
      </div>
      <div v-if="plan">
        <iframe v-if="pdfUrl" :src="pdfUrl" width="100%" height="400px"></iframe>
        <div v-else class="plan-preview">
          <h4>策划案内容</h4>
          <div><strong>活动名称：</strong>{{ plan.title }}</div>
          <div><strong>时间：</strong>{{ plan.time }}</div>
          <div><strong>途中活动：</strong>{{ plan.activities }}</div>
          <div><strong>流程：</strong>{{ plan.process }}</div>
          <div><strong>注意事项：</strong>{{ plan.notes }}</div>
        </div>
      </div>
    </div>
    <div class="section">
      <button :disabled="status!=='success'" class="download-btn" @click="generatePoster">下载策划案并生成海报</button>
      <div v-if="posterUrl" class="poster-preview">
        <h4>海报预览（可编辑）</h4>
        <img :src="posterUrl" alt="海报" style="max-width: 100%;" />
      </div>
    </div>
    <div class="action-section">
      <button :disabled="!posterUrl" class="publish-btn" @click="publishActivity">下载海报并发布活动</button>
    </div>
  </div>
</template>

<script>
import RouteDetail from './RouteDetail.vue'

export default {
  components: { RouteDetail },
  data() {
    return {
      status: 'pending', // pending, success
      route: null,
      plan: null,
      pdfUrl: '',
      posterUrl: '',
      organizedActivities: []
    }
  },
  computed: {
    statusText() {
      if (this.status === 'pending') return '审核中'
      if (this.status === 'success') return '审核成功'
      return '未知状态'
    },
    statusClass() {
      return this.status === 'success' ? 'status-success' : 'status-pending'
    }
  },
  mounted() {
    // 获取参数
    const routeParam = this.$route.query.route
    const planParam = this.$route.query.plan
    if (routeParam) {
      try { this.route = JSON.parse(routeParam) } catch (e) {}
    }
    if (planParam) {
      try { this.plan = JSON.parse(planParam) } catch (e) {}
    }
    // 模拟审核通过
    setTimeout(() => { this.status = 'success' }, 2000)
    // TODO: 生成pdfUrl（后续可用后端/AI生成）
    this.loadOrganizedActivities()
  },
  methods: {
    generatePoster() {
      // TODO: 生成海报（后续接入AI）
      // 这里用占位图
      this.posterUrl = 'https://dummyimage.com/600x800/1abc9c/fff&text=活动海报'
    },
    publishActivity() {
      // 1. 组装活动对象
      const activity = {
        id: Date.now(), // 简单唯一ID
        route: this.route,
        plan: this.plan,
        posterUrl: this.posterUrl,
        time: this.plan?.time || '',
        title: this.plan?.title || (this.route?.displayName || '新活动'),
        img: this.posterUrl || '', // 用海报做封面
        location: '', // 可根据路线补充
        status: '已发布'
      }
      // 2. 存入localStorage
      let arr = JSON.parse(localStorage.getItem('organizedActivities') || '[]')
      arr.push(activity)
      localStorage.setItem('organizedActivities', JSON.stringify(arr))
      // 3. 跳转
      alert('活动已发布！')
      this.$router.push('/activity')
    },
    loadOrganizedActivities() {
      this.organizedActivities = JSON.parse(localStorage.getItem('organizedActivities') || '[]')
    }
  }
}
</script>

<style scoped>
.review-page-container {
  max-width: 900px;
  margin: 2rem auto;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  padding: 2rem;
}
.status-box {
  font-size: 1.2rem;
  margin-bottom: 1.5rem;
}
.status-pending {
  color: #f59e42;
  font-weight: bold;
}
.status-success {
  color: #16a34a;
  font-weight: bold;
}
.section {
  margin-bottom: 2rem;
}
.route-name {
  margin-top: 1rem;
  font-weight: bold;
  color: #1abc9c;
}
.plan-preview {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 8px;
  margin-top: 1rem;
}
.download-btn {
  padding: 0.7rem 2rem;
  background: #6366f1;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  cursor: pointer;
  margin-bottom: 1rem;
}
.download-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
.poster-preview {
  margin-top: 1rem;
  text-align: center;
}
.action-section {
  text-align: right;
}
.publish-btn {
  padding: 0.7rem 2rem;
  background: #1abc9c;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  cursor: pointer;
}
.publish-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style> 