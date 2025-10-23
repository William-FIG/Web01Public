<template>
  <div class="material-video-upload">
    <h3>上传素材视频</h3>
    
    <div class="upload-form">
      <div class="form-group">
        <label>素材名称:</label>
        <input v-model="materialName" type="text" placeholder="请输入素材名称" required />
      </div>
      
      <div class="form-group">
        <label>素材类型:</label>
        <select v-model="materialType" required>
          <option value="0">视频</option>
          <option value="1">音频</option>
        </select>
      </div>
      
      <div class="form-group">
        <label>视频方向:</label>
        <select v-model="verticalType">
          <option value="0">横屏</option>
          <option value="1">竖屏</option>
        </select>
      </div>
      
      <div class="form-group">
        <label>标签ID:</label>
        <input v-model="tagIds" type="text" placeholder="请输入标签ID，多个用逗号分隔" />
      </div>
      
      <div class="form-group">
        <label>景点ID:</label>
        <input v-model="sightsId" type="number" placeholder="请输入景点ID" />
      </div>
      
      <div class="form-group">
        <label>品牌ID:</label>
        <input v-model="brandId" type="number" placeholder="请输入品牌ID" />
      </div>
      
      <div class="form-group">
        <label>备注:</label>
        <textarea v-model="remarks" placeholder="请输入备注信息"></textarea>
      </div>
      
      <div class="form-group">
        <label>选择文件:</label>
        <input type="file" @change="handleFileSelect" :accept="materialType == 0 ? 'video/*' : 'audio/*'" required />
      </div>
      
      <div class="form-group">
        <button @click="getUploadAuth" :disabled="gettingAuth" class="auth-btn">
          {{ gettingAuth ? '获取凭证中...' : '获取上传凭证' }}
        </button>
      </div>
      
      <button @click="uploadVideo" :disabled="uploading || !uploadAuth" class="upload-btn">
        {{ uploading ? '上传中...' : '上传素材' }}
      </button>
    </div>
    
    <div v-if="uploadProgress > 0" class="progress">
      <div class="progress-bar" :style="{ width: uploadProgress + '%' }"></div>
      <span>{{ uploadProgress }}%</span>
    </div>
    
    <div v-if="uploadResult" class="result">
      <h4>上传结果:</h4>
      <p><strong>ID:</strong> {{ uploadResult.id }}</p>
      <p><strong>视频ID:</strong> {{ uploadResult.videoId }}</p>
      <p><strong>视频URL:</strong> {{ uploadResult.videoUrl }}</p>
      <p><strong>素材名称:</strong> {{ uploadResult.materialName }}</p>

    </div>
    
    <div v-if="error" class="error">
      {{ error }}
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'MaterialVideoUpload',
  data() {
    return {
      materialName: '',
      materialType: 0,
      verticalType: 0,
      tagIds: '',
      sightsId: '',
      brandId: '',
      remarks: '',
      selectedFile: null,
      uploading: false,
      gettingAuth: false,
      uploadProgress: 0,
      uploadResult: null,
      error: '',
      uploadAuth: null
    }
  },
  methods: {
    handleFileSelect(event) {
      this.selectedFile = event.target.files[0]
    },
    
    async getUploadAuth() {
      if (!this.selectedFile) {
        this.error = '请先选择文件'
        return
      }
      
      this.gettingAuth = true
      this.error = ''
      
      try {
        const response = await axios.post('/api/aliyun-video/upload-auth', {
          fileType: parseInt(this.materialType)
        }, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          }
        })
        
        if (response.data.code === 0) {
          this.uploadAuth = response.data.data
          console.log('获取上传凭证成功:', this.uploadAuth)
        } else {
          this.error = response.data.msg || '获取上传凭证失败'
        }
      } catch (error) {
        console.error('获取上传凭证失败:', error)
        this.error = '获取上传凭证失败: ' + (error.response?.data?.msg || error.message)
      } finally {
        this.gettingAuth = false
      }
    },
    
    async uploadVideo() {
      if (!this.selectedFile) {
        this.error = '请选择文件'
        return
      }
      
      if (!this.materialName) {
        this.error = '请输入素材名称'
        return
      }
      
      if (!this.uploadAuth) {
        this.error = '请先获取上传凭证'
        return
      }
      
      this.uploading = true
      this.uploadProgress = 0
      this.error = ''
      this.uploadResult = null
      
      try {
        // 第一步：上传文件到VOD
        const formData = new FormData()
        formData.append('file', this.selectedFile)
        formData.append('videoId', this.uploadAuth.videoId)
        formData.append('uploadAddress', this.uploadAuth.uploadAddress)
        formData.append('uploadAuth', this.uploadAuth.uploadAuth)
        
        const uploadResponse = await axios.post('/api/aliyun-video/upload-vod', formData, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`,
            'Content-Type': 'multipart/form-data'
          },
          onUploadProgress: (progressEvent) => {
            this.uploadProgress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
          }
        })
        
        if (uploadResponse.data.code === 0) {
          // 第二步：注册素材到数据库
          const registerFormData = new FormData()
          registerFormData.append('file', this.selectedFile)
          registerFormData.append('materialName', this.materialName)
          registerFormData.append('materialType', this.materialType)
          registerFormData.append('verticalType', this.verticalType)
          registerFormData.append('tagIds', this.tagIds)
          registerFormData.append('sightsId', this.sightsId)
          registerFormData.append('brandId', this.brandId)
          registerFormData.append('remarks', this.remarks)
          registerFormData.append('videoId', uploadResponse.data.data.videoId)
          
          const registerResponse = await axios.post('/api/aliyun-video/register-material-video', registerFormData, {
            headers: {
              'Authorization': `Bearer ${localStorage.getItem('token')}`,
              'Content-Type': 'multipart/form-data'
            }
          })
          
          if (registerResponse.data.code === 0) {
            this.uploadResult = registerResponse.data.data
            this.uploadProgress = 100
            console.log('素材上传成功:', this.uploadResult)
          } else {
            this.error = registerResponse.data.msg || '注册素材失败'
          }
        } else {
          this.error = uploadResponse.data.msg || '上传失败'
        }
      } catch (error) {
        console.error('上传失败:', error)
        this.error = '上传失败: ' + (error.response?.data?.msg || error.message)
      } finally {
        this.uploading = false
      }
    }
  }
}
</script>

<style scoped>
.material-video-upload {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.upload-form {
  background: #f5f5f5;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-group textarea {
  height: 80px;
  resize: vertical;
}

.auth-btn {
  background: #007bff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  margin-bottom: 15px;
}

.auth-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.upload-btn {
  background: #28a745;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.upload-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.progress {
  margin: 20px 0;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar {
  height: 20px;
  background: #28a745;
  transition: width 0.3s ease;
}

.progress span {
  display: block;
  text-align: center;
  padding: 5px;
  font-weight: bold;
}

.result {
  background: #d4edda;
  border: 1px solid #c3e6cb;
  border-radius: 4px;
  padding: 15px;
  margin: 20px 0;
}

.result h4 {
  margin-top: 0;
  color: #155724;
}

.result p {
  margin: 5px 0;
}

.error {
  background: #f8d7da;
  border: 1px solid #f5c6cb;
  border-radius: 4px;
  padding: 15px;
  margin: 20px 0;
  color: #721c24;
}


</style> 