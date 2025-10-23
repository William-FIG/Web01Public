<template>
  <div class="vod-upload">
    <h2>🎬 阿里云VOD视频上传</h2>
    
    <!-- 连接测试 -->
    <div class="section">
      <h3>连接测试</h3>
      <button @click="testConnection" :disabled="testing">
        {{ testing ? '测试中...' : '测试阿里云VOD连接' }}
      </button>
      <div v-if="connectionResult" class="result">
        {{ connectionResult }}
      </div>
    </div>

    <!-- 获取上传凭证 -->
    <div class="section">
      <h3>获取上传凭证</h3>
      <button @click="getUploadAuth" :disabled="gettingAuth">
        {{ gettingAuth ? '获取中...' : '获取上传凭证' }}
      </button>
      <div v-if="uploadAuth" class="auth-result">
        <h4>上传凭证信息：</h4>
        <p><strong>VideoId:</strong> {{ uploadAuth.videoId }}</p>
        <p><strong>UploadAddress:</strong> {{ uploadAuth.uploadAddress }}</p>
        <p><strong>UploadAuth:</strong> {{ uploadAuth.uploadAuth }}</p>
        <p><strong>RequestId:</strong> {{ uploadAuth.requestId }}</p>
      </div>
    </div>

    <!-- 文件上传 -->
    <div class="section">
      <h3>文件上传</h3>
      <div class="upload-area" @click="triggerFileInput">
        <input ref="fileInput" type="file" accept="video/*" @change="onFileChange" style="display: none;" />
        <div class="upload-icon">📁</div>
        <p>点击选择视频文件上传</p>
        <p class="upload-hint">支持mp4, avi, mov等视频格式</p>
      </div>
      <div v-if="uploadProgress > 0 && uploadProgress < 100" class="progress">
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
        </div>
        <span>{{ uploadProgress }}%</span>
      </div>
    </div>

    <!-- 上传结果 -->
    <div v-if="uploadResults.length > 0" class="section">
      <h3>上传结果</h3>
      <div class="results">
        <div v-for="(result, index) in uploadResults" :key="index" class="result-item" :class="{ success: result.success, error: !result.success }">
          <div class="result-header">
            <span class="filename">{{ result.fileName }}</span>
            <span class="status">{{ result.success ? '✅ 成功' : '❌ 失败' }}</span>
          </div>
          <div v-if="result.success" class="result-details">
            <p><strong>VideoId:</strong> {{ result.videoId }}</p>
            <p><strong>RequestId:</strong> {{ result.requestId }}</p>
            <p v-if="result.url"><strong>OSS URL:</strong> <a :href="result.url" target="_blank">{{ result.url }}</a></p>
            <p class="processing-note">⚠️ 注意：视频上传成功，但需要等待阿里云VOD处理完成后才能播放。处理时间通常为1-5分钟。</p>

          </div>
          <div v-else class="result-details">
            <p><strong>错误:</strong> {{ result.error }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const fileInput = ref(null)
const testing = ref(false)
const gettingAuth = ref(false)
const connectionResult = ref('')
const uploadAuth = ref(null)
const uploadProgress = ref(0)
const uploadResults = ref([])

// 测试连接
const testConnection = async () => {
  testing.value = true
  
  // 检查token是否存在
  const token = localStorage.getItem('token')
  if (!token) {
    connectionResult.value = '请先登录，token不存在'
    testing.value = false
    return
  }
  
  try {
    const response = await axios.post('/api/app/common/video/createUploadAuth', {
      fileType: 0,
      uploadType: '1', // 用户视频
      userData: '{}'
    }, {
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    connectionResult.value = '连接正常，可以获取上传凭证'
  } catch (error) {
    if (error.response?.status === 403) {
      connectionResult.value = '请先登录，token无效或已过期'
    } else {
      connectionResult.value = '连接失败: ' + error.response?.data?.msg || error.message
    }
  } finally {
    testing.value = false
  }
}

// 获取上传凭证
const getUploadAuth = async () => {
  gettingAuth.value = true
  try {
    const response = await axios.post('/api/app/common/video/createUploadAuth', {
      fileType: 0, // 视频
      uploadType: '1', // 用户视频
      userData: '{}'
    }, {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    
    if (response.data.code === 1) {  // 修改为1，匹配后端ResponseCode.SUCCESS
      uploadAuth.value = response.data.data
      connectionResult.value = '获取上传凭证成功'
    } else {
      connectionResult.value = '获取上传凭证失败: ' + response.data.msg
    }
  } catch (error) {
    connectionResult.value = '获取上传凭证失败: ' + error.response?.data?.msg || error.message
  } finally {
    gettingAuth.value = false
  }
}

// 触发文件选择
const triggerFileInput = () => {
  if (!uploadAuth.value) {
    alert('请先获取上传凭证')
    return
  }
  fileInput.value.click()
}

// 文件选择处理
const onFileChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    uploadFile(file)
  }
}

// 上传文件
const uploadFile = async (file) => {
  if (!uploadAuth.value) {
    alert('请先获取上传凭证')
    return
  }

  uploadProgress.value = 0
  
  try {
    // 创建FormData
    const formData = new FormData()
    formData.append('file', file)
    
    // 添加上传凭证信息
    formData.append('videoId', uploadAuth.value.videoId)
    formData.append('uploadAddress', uploadAuth.value.uploadAddress)
    formData.append('uploadAuth', uploadAuth.value.uploadAuth)
    
    // 使用后端代理上传到阿里云VOD
    const response = await axios.post('/api/aliyun-video/upload-vod', formData, {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`,
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: (progressEvent) => {
        uploadProgress.value = Math.round((progressEvent.loaded * 100) / progressEvent.total)
      }
    })
    
    if (response.data.code === 0) {
      // 上传成功后，注册视频到数据库
      try {
        console.log('开始注册视频到数据库，videoId:', response.data.data.videoId)
        
        // 注册用户视频到数据库
        const registerData = {
          videoId: response.data.data.videoId,
          videoName: file.name,
          fileType: 0, // 视频
          durationMs: 0 // 默认时长，后续可以通过阿里云VOD获取
        }
        
        const registerResponse = await axios.post('/api/aliyun-video/register-video', registerData, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`,
            'Content-Type': 'application/json'
          }
        })
        
        if (registerResponse.data.code === 0) {
          console.log('注册视频到数据库成功:', registerResponse.data.data)
          uploadResults.value = [{
            fileName: file.name,
            success: true,
            videoId: response.data.data.videoId,
            requestId: uploadAuth.value.requestId,
            url: registerResponse.data.data.videoUrl
          }]
        } else {
          console.error('注册视频到数据库失败:', registerResponse.data.msg)
          uploadResults.value = [{
            fileName: file.name,
            success: false,
            error: registerResponse.data.msg || '注册视频失败'
          }]
        }
      } catch (registerError) {
        console.error('注册视频到数据库失败:', registerError)
        uploadResults.value = [{
          fileName: file.name,
          success: false,
          error: '注册视频失败: ' + (registerError.response?.data?.msg || registerError.message)
        }]
      }
      uploadProgress.value = 100
    } else {
      uploadResults.value = [{
        fileName: file.name,
        success: false,
        error: response.data.msg || '上传失败'
      }]
    }
  } catch (error) {
    uploadResults.value = [{
      fileName: file.name,
      success: false,
      error: error.response?.data?.msg || error.message
    }]
  }
}

onMounted(() => {
  testConnection()
})
</script>

<style scoped>
.vod-upload {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.section {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  background: #f9f9f9;
}



.upload-area {
  border: 2px dashed #ccc;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-area:hover {
  border-color: #007bff;
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.upload-hint {
  color: #666;
  font-size: 14px;
}

.progress {
  margin-top: 10px;
}

.progress-bar {
  width: 100%;
  height: 20px;
  background: #e0e0e0;
  border-radius: 10px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #007bff;
  transition: width 0.3s;
}

.results {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.result-item {
  padding: 15px;
  border-radius: 8px;
  border: 1px solid #ddd;
}

.result-item.success {
  background: #d4edda;
  border-color: #c3e6cb;
}

.result-item.error {
  background: #f8d7da;
  border-color: #f5c6cb;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.filename {
  font-weight: bold;
}

.status {
  font-weight: bold;
}

.result-details p {
  margin: 5px 0;
  font-size: 14px;
}

.result, .auth-result {
  margin-top: 10px;
  padding: 10px;
  background: #e7f3ff;
  border-radius: 4px;
  color: #0056b3;
}

.auth-result h4 {
  margin-top: 0;
  color: #333;
}

button {
  padding: 10px 20px;
  border: none;
  background: #007bff;
  color: white;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
}

button:hover {
  background: #0056b3;
}

button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.processing-note {
  background: #fff3cd;
  border: 1px solid #ffeaa7;
  border-radius: 4px;
  padding: 10px;
  margin-top: 10px;
  color: #856404;
  font-size: 14px;
}


</style> 