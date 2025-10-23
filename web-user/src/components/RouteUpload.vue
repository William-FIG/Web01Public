<template>
  <div class="upload-container">
    <h2 class="title">路线上传</h2>
    
    <!-- 文件上传区域 -->
    <div class="upload-section">
      <h3>上传KML文件</h3>
      <div class="file-upload">
        <input type="file" accept=".kml" @change="onFileChange" placeholder="支持.kml格式">
        <p class="file-hint">请选择KML格式的路线文件</p>
      </div>
    </div>

    <!-- 路线信息填写区域 -->
    <div class="route-info-section">
      <h3>路线信息</h3>
      
      <div class="form-grid">
        <!-- 路线名称 -->
        <div class="form-group">
          <label>路线名称 *</label>
          <input 
            v-model="routeInfo.displayName" 
            type="text" 
            placeholder="请输入路线名称"
            required
          >
        </div>

        <!-- 所在城市 -->
        <div class="form-group">
          <label>所在城市 *</label>
          <input 
            v-model="routeInfo.city" 
            type="text" 
            placeholder="请输入所在城市"
            required
          >
        </div>

        <!-- 难度等级 -->
        <div class="form-group">
          <label>难度等级 *</label>
          <select v-model="routeInfo.difficulty" required>
            <option value="">请选择难度</option>
            <option value="简单">简单</option>
            <option value="中等">中等</option>
            <option value="困难">困难</option>
          </select>
        </div>

        <!-- 路线长度 -->
        <div class="form-group">
          <label>路线长度(公里) *</label>
          <input 
            v-model="routeInfo.length" 
            type="number" 
            step="0.1"
            placeholder="请输入路线长度"
            required
          >
        </div>

        <!-- 适合月份 -->
        <div class="form-group">
          <label>适合月份 *</label>
          <div class="checkbox-group">
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.seasons" value="春季">
              <span>春季</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.seasons" value="夏季">
              <span>夏季</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.seasons" value="秋季">
              <span>秋季</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.seasons" value="冬季">
              <span>冬季</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.seasons" value="全年">
              <span>全年</span>
            </label>
          </div>
        </div>

        <!-- 路线标签 -->
        <div class="form-group">
          <label>路线标签 *</label>
          <div class="checkbox-group">
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.tags" value="亲子友好">
              <span>亲子友好</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.tags" value="自然科普">
              <span>自然科普</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.tags" value="历史文化">
              <span>历史文化</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.tags" value="风景优美">
              <span>风景优美</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.tags" value="新手推荐">
              <span>新手推荐</span>
            </label>
            <label class="checkbox-item">
              <input type="checkbox" v-model="routeInfo.tags" value="宠物友好">
              <span>宠物友好</span>
            </label>
          </div>
        </div>

        <!-- 路线描述 -->
        <div class="form-group full-width">
          <label>路线描述 *</label>
          <textarea 
            v-model="routeInfo.description" 
            rows="4"
            placeholder="请详细描述这条路线的特色、适合人群、注意事项等"
            required
          ></textarea>
        </div>

        <!-- 路线图片 -->
        <div class="form-group full-width">
          <label>路线图片</label>
          <input 
            type="file" 
            accept="image/*" 
            @change="onImageChange"
            placeholder="上传路线图片"
          >
          <p class="file-hint">支持JPG、PNG格式，建议尺寸800x600</p>
        </div>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="actions">
      <button 
        :disabled="!canSubmit" 
        @click="uploadRoute"
        class="upload-btn"
      >
        {{ uploading ? '上传中...' : '上传路线' }}
      </button>
      <button @click="resetForm" class="reset-btn">重置</button>
    </div>

    <!-- 消息提示 -->
    <div v-if="message" :class="['message', messageType]">
      {{ message }}
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      file: null,
      imageFile: null,
      message: '',
      messageType: 'success',
      uploading: false,
      routeInfo: {
        displayName: '',
        city: '',
        difficulty: '',
        length: '',
        seasons: [],
        tags: [],
        description: ''
      }
    }
  },
  computed: {
    canSubmit() {
      return this.file && 
             this.routeInfo.displayName && 
             this.routeInfo.city && 
             this.routeInfo.difficulty && 
             this.routeInfo.length && 
             this.routeInfo.seasons.length > 0 && 
             this.routeInfo.tags.length > 0 && 
             this.routeInfo.description &&
             !this.uploading
    }
  },
  methods: {
    onFileChange(e) {
      this.file = e.target.files[0];
      if (this.file && !this.routeInfo.displayName) {
        // 自动填充路线名称
        this.routeInfo.displayName = this.file.name.replace('.kml', '');
      }
    },
    onImageChange(e) {
      this.imageFile = e.target.files[0];
    },
    resetForm() {
      this.file = null;
      this.imageFile = null;
      this.routeInfo = {
        displayName: '',
        city: '',
        difficulty: '',
        length: '',
        seasons: [],
        tags: [],
        description: ''
      };
      this.message = '';
    },
    async uploadRoute() {
      if (!this.canSubmit) return;
      
      this.uploading = true;
      this.message = '';
      
      try {
        // 先上传图片（如果有）
        let thumbnailUrl = '';
        if (this.imageFile) {
          const imageFormData = new FormData();
          imageFormData.append('file', this.imageFile);
          
          const imageRes = await fetch('/api/upload/image', {
            method: 'POST',
            body: imageFormData,
            headers: {
              'Authorization': 'Bearer ' + (localStorage.getItem('token') || '')
            }
          });
          
          if (imageRes.ok) {
            const imageData = await imageRes.json();
            thumbnailUrl = imageData.data?.url || '';
          }
        }
        
        // 上传路线文件和信息
        const formData = new FormData();
        formData.append('file', this.file);
        formData.append('displayName', this.routeInfo.displayName);
        formData.append('city', this.routeInfo.city);
        formData.append('difficulty', this.routeInfo.difficulty);
        formData.append('length', this.routeInfo.length);
        formData.append('season', this.routeInfo.seasons.join(','));
        formData.append('tags', JSON.stringify(this.routeInfo.tags));
        formData.append('description', this.routeInfo.description);
        if (thumbnailUrl) {
          formData.append('thumbnailUrl', thumbnailUrl);
        }
        
        const res = await fetch('/api/route/upload', {
          method: 'POST',
          body: formData,
          headers: {
            'Authorization': 'Bearer ' + (localStorage.getItem('token') || '')
          }
        });
        
        const data = await res.json();
        
        if (data.code === 0) {
          this.message = '路线上传成功！';
          this.messageType = 'success';
          
          // 上传成功后跳转到CreateRoute页面
          setTimeout(() => {
            this.$router.push('/create-route');
          }, 1500);
        } else {
          this.message = data.msg || '上传失败';
          this.messageType = 'error';
        }
      } catch (err) {
        console.error('上传出错:', err);
        this.message = '上传出错，请重试';
        this.messageType = 'error';
      } finally {
        this.uploading = false;
      }
    }
  }
}
</script>

<style scoped>
.upload-container {
  max-width: 800px;
  margin: 2rem auto;
  padding: 2rem;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.title {
  font-size: 2rem;
  margin-bottom: 2rem;
  color: #6366f1;
  text-align: center;
}

.upload-section,
.route-info-section {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: #f8fafc;
  border-radius: 8px;
}

.upload-section h3,
.route-info-section h3 {
  color: #374151;
  margin-bottom: 1rem;
  font-size: 1.25rem;
}

.file-upload {
  text-align: center;
  padding: 2rem;
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  background: white;
}

.file-upload input[type="file"] {
  width: 100%;
  padding: 1rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
}

.file-hint {
  margin-top: 0.5rem;
  color: #6b7280;
  font-size: 0.875rem;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group.full-width {
  grid-column: 1 / -1;
}

.form-group label {
  font-weight: 500;
  color: #374151;
  margin-bottom: 0.5rem;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
  transition: border-color 0.3s ease;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.checkbox-group {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 0.75rem;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}

.checkbox-item input[type="checkbox"] {
  width: auto;
  margin: 0;
}

.checkbox-item span {
  font-size: 0.875rem;
  color: #374151;
}

.actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 2rem;
}

.upload-btn,
.reset-btn {
  padding: 0.75rem 2rem;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.upload-btn {
  background: #6366f1;
  color: white;
}

.upload-btn:hover:not(:disabled) {
  background: #5856eb;
  transform: translateY(-2px);
}

.upload-btn:disabled {
  background: #9ca3af;
  cursor: not-allowed;
  transform: none;
}

.reset-btn {
  background: #6b7280;
  color: white;
}

.reset-btn:hover {
  background: #4b5563;
}

.message {
  margin-top: 1rem;
  padding: 1rem;
  border-radius: 6px;
  text-align: center;
  font-weight: 500;
}

.message.success {
  background: #d1fae5;
  color: #065f46;
  border: 1px solid #a7f3d0;
}

.message.error {
  background: #fee2e2;
  color: #991b1b;
  border: 1px solid #fca5a5;
}

@media (max-width: 768px) {
  .upload-container {
    margin: 1rem;
    padding: 1rem;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .checkbox-group {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .actions {
    flex-direction: column;
  }
}
</style>
