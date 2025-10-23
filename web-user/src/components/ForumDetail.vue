<template>
  <div class="forum-detail-container">
    <h2 class="title">帖子详情</h2>
    <div class="detail-box">
      <div class="detail-title">{{ post.title }}</div>
      <div class="detail-info">作者: {{ post.author }} | 时间: {{ post.time }}</div>
      <div class="detail-content">{{ post.content }}</div>
    </div>
    <div class="chat-section">
      <h3>实时聊天</h3>
      <div class="connection-status">
        <span :class="['status-indicator', connectionStatus]">
          {{ getStatusText() }}
        </span>
      </div>
      <div class="chat-box">
        <div v-for="(msg, idx) in messages" :key="idx" class="chat-msg">
          <span class="chat-user">{{ msg.user }}:</span> <span>{{ msg.text }}</span>
        </div>
      </div>
      <div class="chat-input">
        <input v-model="chatText" @keyup.enter="sendMsg" placeholder="输入消息..." />
        <button @click="sendMsg">发送</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      post: { title: '', author: '', time: '', content: '' },
      messages: [],
      chatText: '',
      ws: null,
      connectionStatus: 'disconnected' // 'connecting', 'connected', 'disconnected'
    }
  },
  mounted() {
    // 根据活动ID获取论坛数据
    const activityId = this.$route.params.id
    this.loadForumData(activityId)
    // WebSocket连接
    this.connectWebSocket()
  },
  beforeUnmount() {
    if (this.ws) this.ws.close()
  },
  methods: {
    loadForumData(activityId) {
      // 根据活动ID加载论坛数据
      const forumData = {
        1: { title: '双龙潭环线活动评价', author: '张老师', time: '2024-07-01', content: '欢迎大家分享双龙潭环线徒步的经验和感受！' },
        2: { title: '哈巴黑海小环线活动评价', author: '王老师', time: '2024-07-10', content: '欢迎大家分享哈巴黑海小环线徒步的经验和感受！' },
        3: { title: '梅里北坡徒步活动评价', author: '李老师', time: '2024-06-15', content: '欢迎大家分享梅里北坡徒步的经验和感受！' }
      }
      
      this.post = forumData[activityId] || { 
        title: '活动评价分享', 
        author: '组织者', 
        time: new Date().toLocaleDateString(), 
        content: '欢迎大家分享这次活动的经验和感受！' 
      }
    },
    connectWebSocket() {
      const forumId = this.$route.params.id || 1
      const wsProtocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
      const wsUrl = `${wsProtocol}://localhost:8080/ws/chat/${forumId}`
      
      console.log('尝试连接WebSocket:', wsUrl)
      
      try {
        this.ws = new WebSocket(wsUrl)
        
        this.ws.onopen = () => {
          console.log('WebSocket连接成功')
          this.connectionStatus = 'connected'
        }
        
        this.ws.onmessage = (e) => {
          try {
            const data = JSON.parse(e.data)
            this.messages.push(data)
          } catch (error) {
            console.error('解析WebSocket消息失败:', error)
          }
        }
        
        this.ws.onerror = (error) => {
          console.error('WebSocket连接错误:', error)
          this.connectionStatus = 'disconnected'
          // 可以在这里添加重连逻辑
        }
        
        this.ws.onclose = (event) => {
          console.log('WebSocket连接关闭:', event.code, event.reason)
          this.connectionStatus = 'disconnected'
        }
      } catch (error) {
        console.error('创建WebSocket连接失败:', error)
        this.connectionStatus = 'disconnected'
      }
    },
    sendMsg() {
      if (this.chatText && this.ws && this.ws.readyState === 1) {
        const user = JSON.parse(localStorage.getItem('user') || '{}')
        this.ws.send(JSON.stringify({ user: user.username || '游客', text: this.chatText }))
        this.chatText = ''
      } else {
        console.warn('WebSocket未连接或消息为空')
      }
    },
    getStatusText() {
      switch (this.connectionStatus) {
        case 'connecting':
          return '连接中...'
        case 'connected':
          return '已连接'
        case 'disconnected':
          return '未连接'
        default:
          return '未知状态'
      }
    }
  }
}
</script>

<style scoped>
.forum-detail-container {
  max-width: 700px;
  margin: 60px auto;
  padding: 2rem;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.title {
  font-size: 1.5rem;
  color: #6366f1;
  margin-bottom: 1.5rem;
  text-align: center;
}
.detail-box {
  background: #f8fafc;
  border-radius: 8px;
  padding: 1.5rem 2rem;
  box-shadow: 0 1px 4px rgba(60,120,180,0.04);
  margin-bottom: 2rem;
}
.detail-title {
  font-size: 1.2rem;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 0.8rem;
}
.detail-info {
  color: #888;
  font-size: 0.98rem;
  margin-bottom: 0.5rem;
}
.detail-content {
  color: #555;
  font-size: 1rem;
}
.chat-section {
  margin-top: 2rem;
}
.chat-box {
  background: #f1f5ff;
  border-radius: 8px;
  min-height: 120px;
  max-height: 220px;
  overflow-y: auto;
  padding: 1rem;
  margin-bottom: 1rem;
}
.chat-msg {
  margin-bottom: 0.5rem;
  color: #333;
}
.chat-user {
  color: #6366f1;
  font-weight: bold;
}
.chat-input {
  display: flex;
  gap: 1rem;
}
.chat-input input {
  flex: 1;
  padding: 0.5rem;
  border-radius: 6px;
  border: 1px solid #ddd;
}
.chat-input button {
  background: #6366f1;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 0.5rem 1.2rem;
  cursor: pointer;
}
.connection-status {
  font-size: 0.9rem;
  color: #888;
  margin-bottom: 1rem;
  text-align: center;
}
.status-indicator {
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-weight: bold;
}
.status-indicator.connecting {
  background-color: #fff3cd;
  color: #856404;
}
.status-indicator.connected {
  background-color: #d4edda;
  color: #155724;
}
.status-indicator.disconnected {
  background-color: #f8d7da;
  color: #721c24;
}
</style>
