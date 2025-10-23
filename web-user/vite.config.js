import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// 自动识别环境
const isProduction = process.env.NODE_ENV === 'production' || process.env.BUILD_ENV === 'production'

// https://vite.dev/config/
export default defineConfig({
  server: {
    proxy: {
      // 本地后端（如Spring Boot 8080）
      '/api': {
        target: isProduction 
          ? 'http://8.148.213.205:8080'  // 生产环境
          : 'http://localhost:8080',     // 开发环境
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '/api')
      },
      // 阿里云剪辑后端（如Spring Boot 9029）
      '/clip': {
        target: isProduction
          ? 'http://8.148.213.205:9029'  // 生产环境
          : 'http://localhost:9029',     // 开发环境
        changeOrigin: true,
        rewrite: path => path.replace(/^\/clip/, '/api') // 假设阿里云后端接口是 /api/xxx
      },
      // 静态文件代理
      '/uploads': {
        target: isProduction
          ? 'http://8.148.213.205:8080'  // 生产环境
          : 'http://localhost:8080',     // 开发环境
        changeOrigin: true
      }
    }
  },
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  // 定义环境变量
  define: {
    __APP_ENV__: JSON.stringify(process.env.NODE_ENV || 'development')
  }
})
