<template>
  <div class="course-container">
    <div class="course-header">
      <h1 class="course-title">学习课程</h1>
      <p class="course-subtitle">亲子徒步技能培训与知识学习</p>
    </div>

    <!-- PDF文档显示区域 -->
    <div class="pdf-section">
      <div class="section-title">
        <h2>课程文档</h2>
        <button class="upload-btn" @click="uploadPdf">上传PDF</button>
      </div>
      <div class="pdf-container">
        <div v-if="pdfUrl" class="pdf-viewer">
          <iframe :src="pdfUrl" class="pdf-iframe"></iframe>
        </div>
        <div v-else class="pdf-placeholder">
          <div class="placeholder-icon">📄</div>
          <p>暂无PDF文档</p>
          <p class="placeholder-desc">点击上方按钮上传课程PDF文档</p>
        </div>
      </div>
    </div>

    <!-- 视频上传区域 -->
    <div class="video-section">
      <div class="section-title">
        <h2>课程视频</h2>
        <button class="upload-btn" @click="uploadVideo">上传视频</button>
      </div>
      <div class="video-grid">
        <div 
          v-for="(video, index) in courseVideos" 
          :key="index" 
          class="video-card"
          @click="selectVideo(index)"
        >
          <div class="video-preview">
            <video 
              v-if="video.url" 
              :src="video.url" 
              class="video-player"
              controls
            ></video>
            <div v-else class="video-placeholder">
              <div class="placeholder-icon">🎥</div>
              <p>{{ video.title }}</p>
              <p class="placeholder-desc">{{ video.description }}</p>
            </div>
          </div>
          <div class="video-info">
            <h3 class="video-title">{{ video.title }}</h3>
            <p class="video-desc">{{ video.description }}</p>
            <div class="video-status" :class="video.status">
              {{ getStatusText(video.status) }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 上传进度模态框 -->
    <div v-if="showUploadModal" class="modal-overlay" @click="closeUploadModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ uploadModalTitle }}</h3>
          <button class="close-btn" @click="closeUploadModal">×</button>
        </div>
        <div class="modal-body">
          <div class="upload-progress">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
            </div>
            <div class="progress-text">{{ uploadProgress }}%</div>
          </div>
          <div class="upload-info">
            <p>{{ uploadFileName }}</p>
            <p>{{ uploadStatus }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 文件选择器 -->
    <input 
      ref="fileInput" 
      type="file" 
      :accept="fileAccept" 
      @change="handleFileUpload" 
      style="display: none;"
    />
  </div>
</template>

<script>
export default {
  data() {
    return {
      pdfUrl: '',
      courseVideos: [
        {
          title: '徒步基础知识',
          description: '学习徒步的基本技能和安全知识',
          url: '',
          status: 'pending' // pending, uploading, uploaded, error
        },
        {
          title: '亲子互动技巧',
          description: '如何在徒步中增进亲子关系',
          url: '',
          status: 'pending'
        },
        {
          title: '户外安全指南',
          description: '户外活动的安全注意事项和应急处理',
          url: '',
          status: 'pending'
        }
      ],
      showUploadModal: false,
      uploadModalTitle: '',
      uploadProgress: 0,
      uploadFileName: '',
      uploadStatus: '',
      fileAccept: '',
      currentUploadType: '', // 'pdf' or 'video'
      currentVideoIndex: -1
    }
  },
  methods: {
    uploadPdf() {
      this.fileAccept = '.pdf'
      this.currentUploadType = 'pdf'
      this.$refs.fileInput.click()
    },
    uploadVideo() {
      this.fileAccept = 'video/*'
      this.currentUploadType = 'video'
      this.$refs.fileInput.click()
    },
    selectVideo(index) {
      this.currentVideoIndex = index
      this.fileAccept = 'video/*'
      this.currentUploadType = 'video'
      this.$refs.fileInput.click()
    },
    handleFileUpload(event) {
      const file = event.target.files[0]
      if (!file) return

      if (this.currentUploadType === 'pdf') {
        this.uploadPdfFile(file)
      } else if (this.currentUploadType === 'video') {
        this.uploadVideoFile(file)
      }

      // 清空文件选择器
      event.target.value = ''
    },
    uploadPdfFile(file) {
      this.uploadModalTitle = '上传PDF文档'
      this.uploadFileName = file.name
      this.uploadStatus = '准备上传...'
      this.showUploadModal = true
      this.uploadProgress = 0

      // 模拟上传进度
      const interval = setInterval(() => {
        this.uploadProgress += Math.random() * 20
        if (this.uploadProgress >= 100) {
          this.uploadProgress = 100
          this.uploadStatus = '上传完成！'
          clearInterval(interval)
          
          // 模拟创建URL
          setTimeout(() => {
            this.pdfUrl = URL.createObjectURL(file)
            this.closeUploadModal()
          }, 1000)
        } else {
          this.uploadStatus = '正在上传...'
        }
      }, 200)
    },
    uploadVideoFile(file) {
      const videoIndex = this.currentVideoIndex >= 0 ? this.currentVideoIndex : 0
      const video = this.courseVideos[videoIndex]
      
      this.uploadModalTitle = `上传视频：${video.title}`
      this.uploadFileName = file.name
      this.uploadStatus = '准备上传...'
      this.showUploadModal = true
      this.uploadProgress = 0
      video.status = 'uploading'

      // 模拟上传进度
      const interval = setInterval(() => {
        this.uploadProgress += Math.random() * 15
        if (this.uploadProgress >= 100) {
          this.uploadProgress = 100
          this.uploadStatus = '上传完成！'
          clearInterval(interval)
          
          // 模拟创建URL
          setTimeout(() => {
            video.url = URL.createObjectURL(file)
            video.status = 'uploaded'
            this.closeUploadModal()
          }, 1000)
        } else {
          this.uploadStatus = '正在上传...'
        }
      }, 300)
    },
    closeUploadModal() {
      this.showUploadModal = false
      this.uploadProgress = 0
      this.uploadFileName = ''
      this.uploadStatus = ''
      this.currentVideoIndex = -1
    },
    getStatusText(status) {
      const statusMap = {
        'pending': '待上传',
        'uploading': '上传中',
        'uploaded': '已上传',
        'error': '上传失败'
      }
      return statusMap[status] || '未知状态'
    }
  }
}
</script>

<style scoped>
.course-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  background: #fff;
  min-height: 100vh;
}

.course-header {
  text-align: center;
  margin-bottom: 3rem;
  padding: 2rem;
  background: linear-gradient(135deg, #e0f7fa 0%, #f5f5f5 100%);
  border-radius: 16px;
}

.course-title {
  font-size: 2.5rem;
  color: #1abc9c;
  margin-bottom: 1rem;
}

.course-subtitle {
  font-size: 1.2rem;
  color: #666;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-title h2 {
  font-size: 1.5rem;
  color: #2c3e50;
  margin: 0;
}

.upload-btn {
  background: #1abc9c;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.5rem 1rem;
  font-size: 0.9rem;
  cursor: pointer;
  transition: background 0.2s;
}

.upload-btn:hover {
  background: #16a085;
}

.pdf-section {
  margin-bottom: 3rem;
}

.pdf-container {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(60,120,180,0.04);
}

.pdf-viewer {
  width: 100%;
  height: 600px;
}

.pdf-iframe {
  width: 100%;
  height: 100%;
  border: none;
  border-radius: 8px;
}

.pdf-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  background: #fff;
  border-radius: 8px;
  border: 2px dashed #ddd;
}

.placeholder-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.placeholder-desc {
  color: #888;
  font-size: 0.9rem;
  margin-top: 0.5rem;
}

.video-section {
  margin-bottom: 3rem;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 2rem;
}

.video-card {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(60,120,180,0.04);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.video-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 24px rgba(60,120,180,0.12);
}

.video-preview {
  margin-bottom: 1rem;
}

.video-player {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 8px;
}

.video-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  background: #fff;
  border-radius: 8px;
  border: 2px dashed #ddd;
}

.video-info {
  text-align: center;
}

.video-title {
  font-size: 1.1rem;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.video-desc {
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 1rem;
}

.video-status {
  display: inline-block;
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.video-status.pending {
  background: #e2e3e5;
  color: #383d41;
}

.video-status.uploading {
  background: #fff3cd;
  color: #856404;
}

.video-status.uploaded {
  background: #d4edda;
  color: #155724;
}

.video-status.error {
  background: #f8d7da;
  color: #721c24;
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
  max-width: 500px;
  width: 90%;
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

.upload-progress {
  margin-bottom: 1.5rem;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 0.5rem;
}

.progress-fill {
  height: 100%;
  background: #1abc9c;
  transition: width 0.3s ease;
}

.progress-text {
  text-align: center;
  font-weight: bold;
  color: #1abc9c;
}

.upload-info {
  text-align: center;
}

.upload-info p {
  margin: 0.5rem 0;
  color: #666;
}

@media (max-width: 768px) {
  .course-container {
    padding: 1rem;
  }
  
  .course-title {
    font-size: 2rem;
  }
  
  .video-grid {
    grid-template-columns: 1fr;
  }
  
  .section-title {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }
}
</style>
