<template>
  <div class="upload-image-container">
    <h2 class="title">图片上传</h2>
    <input type="file" accept="image/*" multiple @change="onFileChange">
    <button :disabled="!files.length" @click="uploadImages">上传</button>
    <div v-if="message" class="message">{{ message }}</div>
    <div class="preview-list">
      <img v-for="(img, idx) in previewUrls" :key="idx" :src="img" class="preview-img" />
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      files: [],
      previewUrls: [],
      message: ''
    }
  },
  methods: {
    onFileChange(e) {
      this.files = Array.from(e.target.files);
      this.previewUrls = this.files.map(file => URL.createObjectURL(file));
    },
    async uploadImages() {
      if (!this.files.length) return;
      const formData = new FormData();
      this.files.forEach(f => formData.append('files', f));
      try {
        const res = await fetch('/api/upload/images', {
          method: 'POST',
          body: formData,
          headers: {
            'Authorization': localStorage.getItem('token') || ''
          }
        });
        const data = await res.json();
        if (data.code === 0) {
          this.message = '上传成功！';
        } else {
          this.message = data.msg || '上传失败';
        }
      } catch (err) {
        this.message = '上传出错';
      }
    }
  }
}
</script>

<style scoped>
.upload-image-container {
  max-width: 400px;
  margin: 60px auto;
  padding: 2rem;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  text-align: center;
}
.title {
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  color: #6366f1;
}
button {
  margin-top: 1rem;
  padding: 0.5rem 1.5rem;
  background: #6366f1;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
button:disabled {
  background: #ccc;
  cursor: not-allowed;
}
.message {
  margin-top: 1rem;
  color: #16a34a;
}
.preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  margin-top: 1rem;
  justify-content: center;
}
.preview-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(60,120,180,0.08);
}
</style>
