<template>
  <div class="video-player">
    <video
      ref="videoElement"
      :src="currentUrl"
      :poster="poster"
      controls
      preload="metadata"
      @error="handleVideoError"
      @loadstart="handleLoadStart"
      @canplay="handleCanPlay"
      @ended="handleEnded"
      @timeupdate="handleTimeUpdate"
      class="video-element"
    >
      您的浏览器不支持视频播放
    </video>
    
    <div v-if="loading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <p>正在加载视频...</p>
    </div>
    
    <div v-if="error" class="error-overlay">
      <p>{{ error }}</p>
      <button @click="retryPlay" class="retry-btn">重试播放</button>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'VideoPlayer',
  props: {
    videoId: {
      type: String,
      required: true
    },
    initialUrl: {
      type: String,
      default: ''
    },
    poster: {
      type: String,
      default: ''
    },
    autoRetry: {
      type: Boolean,
      default: true
    },
    maxRetries: {
      type: Number,
      default: 3
    }
  },
  data() {
    return {
      currentUrl: this.initialUrl,
      loading: false,
      error: '',
      retryCount: 0,
      isRetrying: false
    }
  },
  watch: {
    initialUrl(newUrl) {
      if (newUrl && newUrl !== this.currentUrl) {
        this.currentUrl = newUrl
        this.error = ''
        this.retryCount = 0
      }
    }
  },
  methods: {
    async handleVideoError(event) {
      console.log('视频播放错误:', event)
      
      const error = event.target.error
      const isExpiredError = error && (
        error.code === 4 || // MEDIA_ELEMENT_ERROR_NETWORK
        error.code === 3 || // MEDIA_ELEMENT_ERROR_DECODE
        this.currentUrl && this.currentUrl.includes('Expires=') // 检查URL是否包含过期参数
      )
      
      if (isExpiredError && this.autoRetry && this.retryCount < this.maxRetries) {
        console.log('检测到视频链接可能已过期，尝试重新获取播放URL')
        await this.refreshVideoUrl()
      } else {
        this.error = '视频播放失败，请检查网络连接或稍后重试'
        this.$emit('error', event)
      }
    },
    
    async refreshVideoUrl() {
      if (this.isRetrying) return
      
      this.isRetrying = true
      this.loading = true
      this.error = ''
      this.retryCount++
      
      try {
        console.log(`第${this.retryCount}次尝试刷新视频URL`)
        
        const token = localStorage.getItem('token')
        
        // 首先尝试获取播放凭证（有效期更长）
        const playAuthResponse = await axios.post('/api/aliyun-video/play-auth', {
          videoId: this.videoId
        }, {
          headers: { 'Authorization': `Bearer ${token}` }
        })
        
        // if (playAuthResponse.data.code === 0 && playAuthResponse.data.data.playAuth) {
        //   console.log('获取到新的播放凭证')
        //   const playAuth = playAuthResponse.data.data.playAuth
        //   this.currentUrl = `https://player.alicdn.com/player.html?vid=${this.videoId}&playauth=${playAuth}`
        //   this.$emit('url-refreshed', this.currentUrl, this.videoId)
        //   return
        // }
        
        // 如果播放凭证获取失败，尝试获取播放信息
        const playInfoResponse = await axios.post('/api/aliyun-video/play-info', {
          videoId: this.videoId
        }, {
          headers: { 'Authorization': `Bearer ${token}` }
        })
        
        if (playInfoResponse.data.code === 0 && playInfoResponse.data.data.playUrl) {
          console.log('获取到新的播放URL:', playInfoResponse.data.data.playUrl)
          this.currentUrl = playInfoResponse.data.data.playUrl
          this.$emit('url-refreshed', this.currentUrl, this.videoId)
        } else {
          throw new Error('无法获取新的播放URL')
        }
      } catch (error) {
        console.error('刷新视频URL失败:', error)
        this.error = `刷新视频链接失败 (${this.retryCount}/${this.maxRetries})`
        this.$emit('refresh-failed', error)
      } finally {
        this.isRetrying = false
        this.loading = false
      }
    },
    
    async retryPlay() {
      this.error = ''
      await this.refreshVideoUrl()
    },
    
    handleLoadStart() {
      this.loading = true
      this.error = ''
      this.$emit('loadstart')
    },
    
    handleCanPlay() {
      this.loading = false
      this.error = ''
      this.$emit('canplay')
    },
    
    handleEnded() {
      this.$emit('ended')
    },
    
    handleTimeUpdate() {
      this.$emit('timeupdate', this.$refs.videoElement.currentTime)
    },
    
    // 公共方法：手动刷新URL
    async refreshUrl() {
      await this.refreshVideoUrl()
    },
    
    // 公共方法：获取当前播放时间
    getCurrentTime() {
      return this.$refs.videoElement ? this.$refs.videoElement.currentTime : 0
    },
    
    // 公共方法：设置播放时间
    setCurrentTime(time) {
      if (this.$refs.videoElement) {
        this.$refs.videoElement.currentTime = time
      }
    },
    
    // 公共方法：播放
    play() {
      if (this.$refs.videoElement) {
        this.$refs.videoElement.play()
      }
    },
    
    // 公共方法：暂停
    pause() {
      if (this.$refs.videoElement) {
        this.$refs.videoElement.pause()
      }
    }
  }
}
</script>

<style scoped>
.video-player {
  position: relative;
  width: 100%;
  max-width: 100%;
}

.video-element {
  width: 100%;
  height: auto;
  max-height: 100vh;
  border-radius: 8px;
}

.loading-overlay,
.error-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
  border-radius: 8px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(255, 255, 255, 0.3);
  border-top: 4px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.retry-btn {
  background: #007bff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
}

.retry-btn:hover {
  background: #0056b3;
}

.error-overlay p {
  margin: 0 0 10px 0;
  text-align: center;
}
</style> 