// 环境配置
class EnvironmentConfig {
  constructor() {
    this.hostname = window.location.hostname
    this.port = window.location.port
    this.protocol = window.location.protocol
    this.isLocalhost = this.hostname === 'localhost' || this.hostname === '127.0.0.1'
    this.isProduction = !this.isLocalhost
  }

  // 获取后端API基础URL
  getApiBaseURL() {
    if (this.isLocalhost) {
      return 'http://localhost:8080'
    }
    // 生产环境使用相对路径，让代理处理
    return ''
  }

  // 获取阿里云剪辑服务URL
  getClipServiceURL() {
    if (this.isLocalhost) {
      return 'http://localhost:9029'
    }
    // 生产环境使用相对路径
    return '/clip'
  }

  // 获取上传文件URL
  getUploadURL() {
    if (this.isLocalhost) {
      return 'http://localhost:8080'
    }
    // 生产环境使用相对路径
    return ''
  }

  // 获取环境信息
  getEnvironmentInfo() {
    return {
      hostname: this.hostname,
      port: this.port,
      protocol: this.protocol,
      isLocalhost: this.isLocalhost,
      isProduction: this.isProduction,
      apiBaseURL: this.getApiBaseURL(),
      clipServiceURL: this.getClipServiceURL(),
      uploadURL: this.getUploadURL()
    }
  }

  // 打印环境信息（调试用）
  logEnvironmentInfo() {
    console.log('🌍 环境配置信息:', this.getEnvironmentInfo())
  }
}

// 创建全局环境配置实例
const envConfig = new EnvironmentConfig()

// 开发环境下打印环境信息
if (envConfig.isLocalhost) {
  envConfig.logEnvironmentInfo()
}

export default envConfig
