<template>
  <div class="audit-container">
    <div class="audit-header">
      <h2>活动审核</h2>
      <div class="audit-status">
        <div class="status-badge">审核中</div>
      </div>
    </div>

         <!-- 路线信息 -->
     <div v-if="activity" class="section">
       <h3>活动路线</h3>
       <div class="route-info-box">
         <RouteDetail :kmlName="getRouteKmlName()" :editable="false" />
       </div>
     </div>

    <!-- 策划案 -->
    <div v-if="activity?.plan" class="section">
      <h3>活动策划案</h3>
      <div class="plan-box">
        <div class="plan-item">
          <label>活动标题：</label>
          <span>{{ activity.plan.title }}</span>
        </div>
        <div class="plan-item">
          <label>活动时间：</label>
          <span>{{ activity.plan.time }}</span>
        </div>
        <div class="plan-item">
          <label>活动内容：</label>
          <span>{{ activity.plan.activities }}</span>
        </div>
        <div class="plan-item">
          <label>活动流程：</label>
          <span>{{ activity.plan.process }}</span>
        </div>
        <div class="plan-item">
          <label>注意事项：</label>
          <span>{{ activity.plan.notes }}</span>
        </div>
      </div>
    </div>

    <!-- 活动海报 -->
    <div v-if="activity?.poster" class="section">
      <h3>活动海报</h3>
      <div class="poster-box">
        <div class="poster-preview">
          <h4>{{ activity.title }} - 活动海报</h4>
          <div class="poster-content">
            <p><strong>活动时间：</strong>{{ activity.time }}</p>
            <p><strong>活动地点：</strong>{{ activity.location }}</p>
            <p><strong>活动类型：</strong>{{ activity.type }}</p>
            <p><strong>组织者：</strong>{{ activity.organizers?.[0]?.name || '未指定' }}</p>
            <p><strong>联系方式：</strong>{{ activity.organizers?.[0]?.phone || '未提供' }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 审核操作 -->
    <div class="audit-actions">
      <div class="action-buttons">
        <button class="reject-btn" @click="rejectActivity">拒绝发布</button>
        <button class="approve-btn" @click="approveActivity">通过审核</button>
      </div>
      <div v-if="auditPassed" class="publish-section">
        <button class="publish-btn" @click="publishActivity">发布活动</button>
      </div>
    </div>
  </div>
</template>

<script>
import RouteDetail from './RouteDetail.vue'

export default {
  name: 'Audit',
  components: {
    RouteDetail
  },
  data() {
    return {
      activity: null,
      auditPassed: false
    }
  },
  mounted() {
    // 从路由参数获取活动数据
    const activityParam = this.$route.query.activity
    if (activityParam) {
      try {
        this.activity = JSON.parse(activityParam)
      } catch (error) {
        console.error('解析活动数据失败:', error)
        alert('活动数据解析失败')
        this.$router.push('/activity')
      }
    } else {
      alert('未找到活动数据')
      this.$router.push('/activity')
    }
  },
  methods: {
    getRouteKmlName() {
      if (!this.activity?.route) {
        return '未选择路线'
      }
      
      // 尝试从不同字段获取 KML 文件名
      const route = this.activity.route
      
      // 如果有 kmlPath，从中提取文件名
      if (route.kmlPath) {
        const pathParts = route.kmlPath.split('/')
        return pathParts[pathParts.length - 1]
      }
      
      // 如果有 name 字段且包含 .kml 扩展名
      if (route.name && route.name.includes('.kml')) {
        return route.name
      }
      
      // 如果有 id，构造文件名
      if (route.id) {
        return `${route.id}.kml`
      }
      
      // 最后尝试使用 displayName
      if (route.displayName) {
        return `${route.displayName}.kml`
      }
      
      return '未选择路线'
    },
    rejectActivity() {
      if (confirm('确定要拒绝发布这个活动吗？')) {
        alert('活动已拒绝')
        this.$router.push('/activity')
      }
    },
    approveActivity() {
      this.auditPassed = true
      alert('审核通过！')
    },
    publishActivity() {
      // 将活动状态设置为可报名
      this.activity.status = '可报名'
      
      // 保存到已组织活动列表
      const organizedActivities = JSON.parse(localStorage.getItem('organizedActivities') || '[]')
      organizedActivities.push(this.activity)
      localStorage.setItem('organizedActivities', JSON.stringify(organizedActivities))
      
      alert('活动发布成功！')
      this.$router.push('/activity')
    }
  }
}
</script>

<style scoped>
.audit-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  background: #f8fafc;
  min-height: 100vh;
}

.audit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e1e8ed;
}

.audit-header h2 {
  color: #2c3e50;
  margin: 0;
}

.audit-status {
  display: flex;
  align-items: center;
}

.status-badge {
  background: #f39c12;
  color: white;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-weight: bold;
  font-size: 0.9rem;
}

.section {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.section h3 {
  color: #1abc9c;
  margin-bottom: 1rem;
  font-size: 1.2rem;
}

.route-info-box {
  border: 1px solid #e1e8ed;
  border-radius: 8px;
  padding: 1rem;
  background: #f8f9fa;
}

.plan-box {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.plan-item {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
}

.plan-item label {
  font-weight: bold;
  color: #2c3e50;
  min-width: 100px;
}

.plan-item span {
  color: #555;
  flex: 1;
}

.poster-box {
  border: 1px solid #e1e8ed;
  border-radius: 8px;
  padding: 1.5rem;
  background: #f8f9fa;
}

.poster-preview {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.poster-preview h4 {
  color: #1abc9c;
  margin-bottom: 1rem;
  text-align: center;
  font-size: 1.3rem;
}

.poster-content {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.poster-content p {
  margin: 0;
  color: #555;
  font-size: 1rem;
}

.audit-actions {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-top: 2rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.action-buttons {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.reject-btn, .approve-btn {
  flex: 1;
  padding: 0.8rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
}

.reject-btn {
  background: #e74c3c;
  color: white;
}

.reject-btn:hover {
  background: #c0392b;
}

.approve-btn {
  background: #27ae60;
  color: white;
}

.approve-btn:hover {
  background: #229954;
}

.publish-section {
  border-top: 1px solid #e1e8ed;
  padding-top: 1rem;
  text-align: center;
}

.publish-btn {
  background: #1abc9c;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 1rem 2rem;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
}

.publish-btn:hover {
  background: #16a085;
  transform: translateY(-2px);
}

@media (max-width: 768px) {
  .audit-container {
    padding: 1rem;
  }
  
  .audit-header {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .plan-item {
    flex-direction: column;
    gap: 0.3rem;
  }
  
  .plan-item label {
    min-width: auto;
  }
}
</style>
