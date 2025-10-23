<template>
  <div class="video-management">
    <div class="nav-tabs">
      <button 
        v-for="tab in tabs" 
        :key="tab.key"
        :class="['tab-btn', { active: activeTab === tab.key }]"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="tab-content">
      <!-- 用户视频 -->
      <div v-if="activeTab === 'user'" class="video-grid">
        <div v-for="video in userVideos" :key="video.id" class="video-card">
          <div class="video-container">
            <VideoPlayer
              :video-id="video.videoId"
              :initial-url="video.url"
              :poster="video.cover"
              :auto-retry="true"
              :max-retries="3"
              @url-refreshed="updateVideoUrl"
              @error="handleVideoError"
            />
          </div>
          <div class="video-info">
            <p><strong>ID:</strong> {{ video.id }}</p>
            <p><strong>名称:</strong> {{ video.title }}</p>
            <p><strong>视频ID:</strong> {{ video.videoId }}</p>
            <p><strong>时长:</strong> {{ formatDuration(video.duration) }}</p>
            <p><strong>创建时间:</strong> {{ formatDate(video.createTime) }}</p>
            <button @click="deleteUserVideo(video.id)" class="delete-btn">删除</button>
          </div>
        </div>
      </div>

      <!-- 预览视频 -->
      <div v-if="activeTab === 'preview'" class="video-grid">
        <div v-for="video in previewVideos" :key="video.id" class="video-card">
          <div class="video-container">
            <VideoPlayer
              :video-id="video.videoId"
              :initial-url="video.videoUrl"
              :poster="video.videoCover"
              :auto-retry="true"
              :max-retries="3"
              @url-refreshed="updatePreviewVideoUrl"
              @error="handleVideoError"
            />
          </div>
          <div class="video-info">
            <p><strong>ID:</strong> {{ video.id }}</p>
            <p><strong>名称:</strong> {{ video.previewName }}</p>
            <p><strong>模板ID:</strong> {{ video.videoTemplateId || '无' }}</p>
            <p><strong>视频ID:</strong> {{ video.videoId }}</p>
            <p><strong>方向:</strong> {{ video.verticalType === 1 ? '竖屏' : '横屏' }}</p>
            <p><strong>时长:</strong> {{ formatDuration(video.durationMs) }}</p>
            <p><strong>创建时间:</strong> {{ formatDate(video.createTime) }}</p>
            <button @click="deletePreviewVideo(video.id)" class="delete-btn">删除</button>
          </div>
        </div>
      </div>

      <!-- 素材视频 -->
      <div v-if="activeTab === 'material'" class="video-grid">
        <div v-for="video in materialVideos" :key="video.id" class="video-card">
          <div class="video-container">
            <VideoPlayer
              :video-id="video.videoId"
              :initial-url="video.videoUrl"
              :poster="video.videoCover"
              :auto-retry="true"
              :max-retries="3"
              @url-refreshed="updateMaterialVideoUrl"
              @error="handleVideoError"
            />
          </div>
          <div class="video-info">
            <p><strong>ID:</strong> {{ video.id }}</p>
            <p><strong>名称:</strong> {{ video.materialName }}</p>
            <p><strong>类型:</strong> {{ video.materialType === 1 ? '音频' : '视频' }}</p>
            <p><strong>视频ID:</strong> {{ video.videoId }}</p>
            <p><strong>方向:</strong> {{ video.verticalType === 1 ? '竖屏' : '横屏' }}</p>
            <p><strong>时长:</strong> {{ formatDuration(video.durationMs) }}</p>
            <p><strong>创建时间:</strong> {{ formatDate(video.createTime) }}</p>
            <button @click="deleteMaterialVideo(video.id)" class="delete-btn">删除</button>
          </div>
        </div>
      </div>

      <!-- 合成视频 -->
      <div v-if="activeTab === 'synthesized'" class="video-grid">
        <div class="auto-refresh-status" v-if="isAutoRefreshing">
          <span class="status-indicator">🔄</span>
          <span>自动刷新中 (每10秒)</span>
        </div>
        <div v-for="mergeVideo in synthesizedVideos" :key="mergeVideo.id" class="video-card">
          <div v-if="mergeVideo.mergeVideoInfoList && mergeVideo.mergeVideoInfoList.length > 0" 
               v-for="videoInfo in mergeVideo.mergeVideoInfoList" 
               :key="videoInfo.id" 
               class="merge-video-item">
            <div class="video-container">
              <VideoPlayer
                :video-id="videoInfo.mediaId || videoInfo.iceMediaId"
                :initial-url="videoInfo.videoUrl"
                :poster="videoInfo.videoCover"
                :auto-retry="true"
                :max-retries="3"
                @url-refreshed="updateSynthesizedVideoUrl"
                @error="handleVideoError"
              />
            </div>
            <div class="video-info">
              <p><strong>合成ID:</strong> {{ mergeVideo.id }}</p>
              <p><strong>名称:</strong> {{ mergeVideo.mergeName || '合成视频' }}</p>
              <p><strong>模板:</strong> {{ mergeVideo.templateName || '未知' }}</p>
              <p><strong>视频ID:</strong> {{ videoInfo.mediaId || videoInfo.iceMediaId }}</p>
              <p><strong>状态:</strong> {{ videoInfo.mergeStatus === 1 ? '合成成功' : '合成中...' }}</p>
              <p><strong>时长:</strong> {{ formatDuration(videoInfo.videoMs) }}</p>
              <p><strong>创建时间:</strong> {{ formatDate(mergeVideo.createTime) }}</p>
              <button @click="deleteSynthesizedVideo(videoInfo.id)" class="delete-btn">删除</button>
            </div>
          </div>
          <div v-else class="no-video-info">
            <div class="loading-text">视频信息加载中...</div>
          </div>
        </div>
        <div v-if="synthesizedVideos.length === 0" class="no-result">暂无合成视频</div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import VideoPlayer from './VideoPlayer.vue'

export default {
  name: 'VideoManagement',
  components: {
    VideoPlayer
  },
  data() {
    return {
      activeTab: 'synthesized',
      tabs: [
        { key: 'user', label: '用户视频' },
        { key: 'preview', label: '预览视频' },
        { key: 'material', label: '素材视频' },
        { key: 'synthesized', label: '合成视频' }
      ],
      userVideos: [],
      previewVideos: [],
      materialVideos: [],
      synthesizedVideos: [],
      // 添加自动刷新相关变量
      autoRefreshInterval: null,
      isAutoRefreshing: false
    }
  },
  async mounted() {
    // 检查路由查询参数，设置默认标签页
    const tabParam = this.$route.query.tab
    if (tabParam && ['user', 'preview', 'material', 'synthesized'].includes(tabParam)) {
      this.activeTab = tabParam
    }
    
    await this.loadVideos()
    // 启动自动刷新合成视频列表
    this.startAutoRefresh()
  },
  
  beforeUnmount() {
    // 组件销毁时停止自动刷新
    this.stopAutoRefresh()
  },
  methods: {
    async loadVideos() {
      try {
        const token = localStorage.getItem('token')
        const headers = { 'Authorization': `Bearer ${token}` }

        // 加载用户视频
        const userResponse = await axios.get('/api/aliyun-video/my-videos', { headers })
        console.log('用户视频响应:', userResponse.data)
        if (userResponse.data.code === 0) {
          // 只显示真正的用户上传视频，过滤掉合成视频
          this.userVideos = (userResponse.data.data || []).filter(video => video.type === 'source')
          console.log('加载用户视频成功，数量:', this.userVideos.length)
        } else {
          console.log('加载用户视频失败:', userResponse.data.msg)
        }

        // 加载预览视频
        const previewResponse = await axios.get('/api/aliyun-video/preview-video/list', { headers })
        if (previewResponse.data.code === 0) {
          this.previewVideos = previewResponse.data.data.records || []
        }

        // 加载素材视频
        const materialResponse = await axios.get('/api/aliyun-video/material-video/list', { headers })
        if (materialResponse.data.code === 0) {
          this.materialVideos = materialResponse.data.data.records || []
        }

        // 加载合成视频
        const synthesizedResponse = await axios.post('/api/app/merge-video/list/1/20', {
          mergeStatus: 1, // 只查询合成成功的视频
          timeOrder: 'desc'
        }, { headers })
        
        console.log('合成视频响应:', synthesizedResponse.data)
        
        if (synthesizedResponse.data.code === 1) {
          this.synthesizedVideos = synthesizedResponse.data.data.records || []
          console.log('加载合成视频成功，数量:', this.synthesizedVideos.length)
          
          // 检查每个合成视频的信息
          for (const mergeVideo of this.synthesizedVideos) {
            console.log('合成视频:', {
              id: mergeVideo.id,
              mergeName: mergeVideo.mergeName,
              mergeStatus: mergeVideo.mergeStatus,
              videoInfoCount: mergeVideo.mergeVideoInfoList?.length || 0
            })
          }
        } else {
          console.log('合成视频列表为空或查询失败:', synthesizedResponse.data.msg)
          this.synthesizedVideos = []
        }
      } catch (error) {
        console.error('加载视频失败:', error)
      }
    },

    // 更新预览视频URL
    updatePreviewVideoUrl(newUrl, videoId) {
      const video = this.previewVideos.find(v => v.videoId === videoId)
      if (video) {
        video.videoUrl = newUrl
        console.log('预览视频URL已更新:', videoId, newUrl)
      }
    },

    // 更新素材视频URL
    updateMaterialVideoUrl(newUrl, videoId) {
      const video = this.materialVideos.find(v => v.videoId === videoId)
      if (video) {
        video.videoUrl = newUrl
        console.log('素材视频URL已更新:', videoId, newUrl)
      }
    },

    // 更新合成视频URL
    updateSynthesizedVideoUrl(newUrl, videoId) {
      const video = this.synthesizedVideos.find(v => v.videoId === videoId)
      if (video) {
        video.videoUrl = newUrl
        console.log('合成视频URL已更新:', videoId, newUrl)
      }
    },

    // 更新用户视频URL
    updateVideoUrl(newUrl, videoId) {
      const video = this.userVideos.find(v => v.videoId === videoId)
      if (video) {
        video.url = newUrl
        console.log('用户视频URL已更新:', videoId, newUrl)
      }
    },

    handleVideoError(error) {
      console.error('视频播放错误:', error)
    },

    // 启动自动刷新
    startAutoRefresh() {
      if (this.autoRefreshInterval) {
        clearInterval(this.autoRefreshInterval)
      }
      
      this.isAutoRefreshing = true
      this.autoRefreshInterval = setInterval(async () => {
        if (this.activeTab === 'synthesized') {
          console.log('自动刷新合成视频列表...')
          await this.refreshSynthesizedVideos()
        }
      }, 10000) // 每10秒刷新一次
      
      console.log('已启动合成视频自动刷新，间隔10秒')
    },

    // 停止自动刷新
    stopAutoRefresh() {
      if (this.autoRefreshInterval) {
        clearInterval(this.autoRefreshInterval)
        this.autoRefreshInterval = null
      }
      this.isAutoRefreshing = false
      console.log('已停止合成视频自动刷新')
    },

    // 刷新合成视频列表
    async refreshSynthesizedVideos() {
      try {
        const token = localStorage.getItem('token')
        const headers = { 'Authorization': `Bearer ${token}` }

        const response = await axios.post('/api/app/merge-video/list/1/20', {
          mergeStatus: 1, // 只查询合成成功的视频
          timeOrder: 'desc'
        }, { headers })
        
        if (response.data.code === 1) {
          const newSynthesizedVideos = response.data.data.records || []
          
          // 检查是否有新的合成视频
          const currentIds = this.synthesizedVideos.map(v => v.id)
          const newIds = newSynthesizedVideos.map(v => v.id)
          const hasNewVideos = newIds.some(id => !currentIds.includes(id))
          
          if (hasNewVideos) {
            console.log('发现新的合成视频，更新列表')
            this.synthesizedVideos = newSynthesizedVideos
          }
        }
      } catch (error) {
        console.error('自动刷新合成视频列表失败:', error)
      }
    },

    formatDuration(ms) {
      if (!ms) return '未知'
      const seconds = Math.floor(ms / 1000)
      const minutes = Math.floor(seconds / 60)
      const remainingSeconds = seconds % 60
      return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`
    },

    formatDate(dateString) {
      if (!dateString) return '未知'
      return new Date(dateString).toLocaleString('zh-CN')
    },

    getStatusText(status) {
      const statusMap = {
        0: '处理中',
        1: '已完成',
        2: '失败'
      }
      return statusMap[status] || '未知'
    },

    // 删除用户视频
    async deleteUserVideo(videoId) {
      if (!confirm('确定要删除此用户视频吗？')) {
        return
      }
      
      console.log('开始删除用户视频，videoId:', videoId)
      
      try {
        const token = localStorage.getItem('token')
        const response = await axios.delete('/api/aliyun-video/delete-video', {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          },
          data: { videoId: videoId } // 传递数据库记录ID，后端会处理
        })
        
        console.log('删除响应:', response.data)
        
        if (response.data.code === 0) {
          alert('用户视频删除成功！')
          console.log('删除成功，开始重新加载视频列表')
          await this.loadVideos() // 重新加载视频列表
          console.log('重新加载完成，当前用户视频数量:', this.userVideos.length)
        } else {
          alert('用户视频删除失败: ' + response.data.msg)
        }
      } catch (error) {
        console.error('删除用户视频失败:', error)
        alert('删除用户视频失败: ' + (error.response?.data?.msg || error.message))
      }
    },

    // 删除预览视频
    async deletePreviewVideo(videoId) {
      if (!confirm('确定要删除此预览视频吗？')) {
        return
      }
      
      try {
        const token = localStorage.getItem('token')
        const response = await axios.delete('/api/aliyun-video/delete-preview-video', {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          },
          data: { id: videoId }
        })
        
        if (response.data.code === 0) {
          alert('预览视频删除成功！')
          await this.loadVideos() // 重新加载视频列表
        } else {
          alert('预览视频删除失败: ' + response.data.msg)
        }
      } catch (error) {
        console.error('删除预览视频失败:', error)
        alert('删除预览视频失败: ' + (error.response?.data?.msg || error.message))
      }
    },

    // 删除素材视频
    async deleteMaterialVideo(videoId) {
      if (!confirm('确定要删除此素材视频吗？')) {
        return
      }
      
      try {
        const token = localStorage.getItem('token')
        const response = await axios.delete('/api/aliyun-video/delete-material-video', {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          },
          data: { id: videoId }
        })
        
        if (response.data.code === 0) {
          alert('素材视频删除成功！')
          await this.loadVideos() // 重新加载视频列表
        } else {
          alert('素材视频删除失败: ' + response.data.msg)
        }
      } catch (error) {
        console.error('删除素材视频失败:', error)
        alert('删除素材视频失败: ' + (error.response?.data?.msg || error.message))
      }
    },

    // 删除合成视频
    async deleteSynthesizedVideo(videoInfoId) {
      if (!confirm('确定要删除此合成视频吗？')) {
        return
      }
      
      try {
        const token = localStorage.getItem('token')
        const response = await axios.delete('/api/aliyun-video/delete-video', {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          },
          data: { videoId: videoInfoId } // 传递MergeVideoInfo的ID
        })
        
        if (response.data.code === 0) {
          alert('合成视频删除成功！')
          await this.loadVideos() // 重新加载视频列表
        } else {
          alert('合成视频删除失败: ' + response.data.msg)
        }
      } catch (error) {
        console.error('删除合成视频失败:', error)
        alert('删除合成视频失败: ' + (error.response?.data?.msg || error.message))
      }
    }
  }
}
</script>

<style scoped>
.video-management {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.nav-tabs {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 2px solid #eee;
}

.tab-btn {
  padding: 10px 20px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 16px;
  border-bottom: 2px solid transparent;
}

.tab-btn.active {
  border-bottom-color: #007bff;
  color: #007bff;
}

.tab-content {
  margin-top: 20px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.video-container {
  width: 100%;
  max-width: 300px;
  margin-bottom: 10px;
}

.video-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 15px;
  background: white;
  transition: box-shadow 0.3s ease;
}

.video-card:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.video-info {
  margin-top: 10px;
}

.video-info p {
  margin: 5px 0;
  font-size: 14px;
  color: #333;
}

.video-info strong {
  color: #555;
}

.delete-btn {
  background: #dc3545;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-top: 8px;
  transition: background-color 0.3s ease;
}

.delete-btn:hover {
  background: #c82333;
}

.delete-btn:active {
  background: #bd2130;
}

.merge-video-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #f9fafb;
}

.no-video-info {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 120px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px dashed #d1d5db;
}

.loading-text {
  color: #9ca3af;
  font-size: 14px;
}

.no-result {
  text-align: center;
  color: #9ca3af;
  font-size: 16px;
  padding: 40px;
  grid-column: 1 / -1;
}

.auto-refresh-status {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 15px;
  background: #e3f2fd;
  border: 1px solid #2196f3;
  border-radius: 6px;
  margin-bottom: 15px;
  font-size: 14px;
  color: #1976d2;
  grid-column: 1 / -1;
}

.status-indicator {
  animation: spin 2s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style> 