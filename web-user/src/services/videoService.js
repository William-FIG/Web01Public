// 视频合成服务
class VideoService {
  constructor() {
    this.baseURL = '/api'
    this.token = localStorage.getItem('token') || ''
  }

  // 设置认证token
  setToken(token) {
    this.token = token
    // 同步到localStorage
    if (token) {
      localStorage.setItem('token', token)
    } else {
      localStorage.removeItem('token')
    }
  }

  // 通用请求方法
  async request(url, options = {}) {
    // 检查token是否存在
    if (!this.token) {
      console.warn('Token不存在，尝试从localStorage获取')
      this.token = localStorage.getItem('token') || ''
    }

    const config = {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${this.token}`,
        ...options.headers
      },
      ...options
    }

    try {
      const response = await fetch(`${this.baseURL}${url}`, config)
      const data = await response.json()
      
      if (!response.ok) {
        // 检查是否是认证错误
        if (response.status === 403 || (data.msg && data.msg.includes('未登录'))) {
          console.warn('认证失败，尝试刷新token')
          
          // 尝试刷新token
          const refreshSuccess = await this.refreshToken()
          if (!refreshSuccess) {
            console.warn('Token刷新失败，清除token并跳转到登录页面')
            this.handleAuthError()
          } else {
            // 重新尝试原请求
            console.log('Token刷新成功，重新尝试请求')
            return this.request(url, options)
          }
        }
        throw new Error(data.msg || `HTTP ${response.status}`)
      }
      
      return data
    } catch (error) {
      console.error(`API请求失败: ${url}`, error)
      throw error
    }
  }

  // 处理认证错误
  handleAuthError() {
    // 清除本地存储的认证信息
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    this.token = ''
    
    // 跳转到登录页面
    if (window.location.pathname !== '/login') {
      window.location.href = '/login'
    }
  }

  // 检查token是否有效
  async checkTokenValidity() {
    try {
      // 尝试调用一个简单的API来验证token
      await this.request('/auth/check-token', { method: 'GET' })
      return true
    } catch (error) {
      console.warn('Token验证失败:', error)
      return false
    }
  }

  // 刷新token（如果需要的话）
  async refreshToken() {
    try {
      const response = await fetch(`${this.baseURL}/auth/refresh-token`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${this.token}`
        }
      })
      
      if (response.ok) {
        const data = await response.json()
        if (data.token) {
          this.setToken(data.token)
          return true
        }
      }
      return false
    } catch (error) {
      console.error('刷新token失败:', error)
      return false
    }
  }

  // 调试方法：检查当前认证状态
  debugAuthStatus() {
    console.log('=== 认证状态调试信息 ===')
    console.log('当前token:', this.token)
    console.log('localStorage token:', localStorage.getItem('token'))
    console.log('localStorage user:', localStorage.getItem('user'))
    console.log('baseURL:', this.baseURL)
    console.log('当前页面:', window.location.pathname)
    console.log('========================')
  }

  // 1. 获取上传凭证
  async getUploadAuth(fileType = 0) {
    return this.request('/aliyun-video/upload-auth', {
      method: 'POST',
      body: JSON.stringify({ fileType })
    })
  }

  // 2. 获取阿里云VOD上传凭证
  async getVodUploadAuth(fileType = 0) {
    return this.request('/aliyun-video/upload-auth', {
      method: 'POST',
      body: JSON.stringify({ fileType })
    })
  }

  // 3. 通过后端代理上传到阿里云VOD
  async uploadToVod(file) {
    try {
      // 检查文件类型
      if (file.type.startsWith('image')) {
        throw new Error('暂不支持图片文件上传到VOD，请使用视频文件')
      }
      
      if (!file.type.startsWith('video')) {
        throw new Error('不支持的文件类型，请使用视频文件')
      }
      
      // 1. 获取上传凭证
      const authResult = await this.getVodUploadAuth(0) // 0表示视频
      if (!authResult.data) {
        throw new Error('获取上传凭证失败')
      }

      const { uploadAuth, uploadAddress, videoId } = authResult.data

      console.log('获取到的上传凭证数据:', { uploadAuth, uploadAddress, videoId })

      // 2. 通过后端代理上传
      const formData = new FormData()
      formData.append('file', file)
      formData.append('uploadAuth', uploadAuth)
      formData.append('uploadAddress', uploadAddress)
      formData.append('videoId', videoId)

      const uploadResponse = await fetch(`${this.baseURL}/aliyun-video/upload-vod`, {
        method: 'POST',
        body: formData,
        headers: {
          'Authorization': `Bearer ${this.token}`
        }
      })

      if (!uploadResponse.ok) {
        const errorData = await uploadResponse.json()
        throw new Error(errorData.msg || '文件上传失败')
      }

      const uploadResult = await uploadResponse.json()

      // 3. 刷新上传凭证
      await this.refreshVodUploadAuth(videoId)

      // 4. 获取播放地址
      const playInfo = await this.getPlayInfo(videoId)
      const playUrl = playInfo.data?.playInfoList?.[0]?.playURL || uploadResult.data?.url

      return {
        success: true,
        videoId,
        fileName: file.name,
        url: playUrl
      }
    } catch (error) {
      console.error('VOD上传失败:', error)
      throw error
    }
  }

  // 4. 刷新VOD上传凭证
  async refreshVodUploadAuth(videoId) {
    return this.request('/aliyun-video/refresh-upload-auth', {
      method: 'POST',
      body: JSON.stringify({ videoId })
    })
  }

  // 5. 获取视频播放信息
  async getPlayInfo(videoId) {
    return this.request('/aliyun-video/play-info', {
      method: 'POST',
      body: JSON.stringify({ videoId })
    })
  }

  // 6. 获取视频播放凭证
  async getPlayAuth(videoId) {
    return this.request('/aliyun-video/play-auth', {
      method: 'POST',
      body: JSON.stringify({ videoId })
    })
  }

  // 6. 上传视频文件（兼容旧版本）
  async uploadVideo(file) {
    // 使用新的VOD上传方式
    return this.uploadToVod(file)
  }

  // 3. 注册视频素材
  async registerVideo(videoData) {
    return this.request('/aliyun-video/register-video', {
      method: 'POST',
      body: JSON.stringify(videoData)
    })
  }

  // 4. 发起视频合成
  async mergeVideo(mergeParams) {
    return this.request('/app/merge-video/mergeVideo', {
      method: 'POST',
      body: JSON.stringify(mergeParams)
    })
  }

  // 5. 获取合成视频列表
  async getMergeVideoList(page, pageSize, params = {}) {
    return this.request(`/app/merge-video/list/${page}/${pageSize}`, {
      method: 'POST',
      body: JSON.stringify(params)
    })
  }

  // 6. 检查是否可以合成
  async checkCanMergeVideo() {
    return this.request('/app/merge-video/checkCanMergeVideo', {
      method: 'POST'
    })
  }

  // 7. 获取合成视频详情
  async getMergeVideo(id) {
    return this.request('/app/merge-video/getMergeVideo', {
      method: 'POST',
      body: JSON.stringify({ id })
    })
  }

  // 7.1. 获取最新的合成视频记录
  async getLatestMergeVideo() {
    return this.request('/app/merge-video/list/1/1', {
      method: 'POST',
      body: JSON.stringify({
        // 不限制mergeStatus，查询所有状态的合成记录
        timeOrder: 'desc'
      })
    })
  }

  // 8. 禁用合成视频
  async disableMergeVideo(id) {
    return this.request('/app/merge-video/disableMergeVideo', {
      method: 'POST',
      body: JSON.stringify({ id })
    })
  }

  // 9. 批量禁用合成视频
  async batchDisableMergeVideo(ids) {
    return this.request('/app/merge-video/batchDisableMergeVideo', {
      method: 'POST',
      body: JSON.stringify({ ids })
    })
  }

  // 10. 更新合成视频名称
  async updateMergeVideo(id, mergeName) {
    return this.request('/app/merge-video/updateMergeVideo', {
      method: 'POST',
      body: JSON.stringify({ id, mergeName })
    })
  }

  // 11. 获取合成记录包含的景点
  async getMergeSightsList() {
    return this.request('/app/merge-video/getMergeSightsList', {
      method: 'POST'
    })
  }

  // 12. 获取城市足迹
  async getCityFootprint(params) {
    return this.request('/app/merge-video/getCityFootprint', {
      method: 'POST',
      body: JSON.stringify(params)
    })
  }

  // 13. 保存视频到个人中心
  async saveVideo(videoData) {
    return this.request('/aliyun-video/save-video', {
      method: 'POST',
      body: JSON.stringify(videoData)
    })
  }

  // 14. 获取我的视频列表
  async getMyVideos() {
    return this.request('/aliyun-video/my-videos', {
      method: 'GET'
    })
  }

  // 15. 删除视频
  async deleteVideo(videoId) {
    return this.request('/aliyun-video/delete-video', {
      method: 'DELETE',
      body: JSON.stringify({ videoId })
    })
  }

  // 16. 本地剪辑
  async localClip(clipParams) {
    return this.request('/aliyun-video/local-clip', {
      method: 'POST',
      body: JSON.stringify(clipParams)
    })
  }

  // 17. 获取视频模板列表
  async getVideoTemplates() {
    return this.request('/app/video-template/list', {
      method: 'GET'
    })
  }

  // 18. 获取视频模板详情
  async getVideoTemplate(id) {
    return this.request(`/app/video-template/${id}`, {
      method: 'GET'
    })
  }

  // 19. 轮询合成状态
  async pollMergeStatus(mergeId, maxAttempts = 60) {
    console.log('开始轮询合成状态，mergeId:', mergeId)
    
    for (let attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        console.log(`第${attempt}次轮询合成状态`)
        
        const result = await this.getMergeVideo(mergeId)
        
        if (result.code === 1 && result.data) {
          const mergeData = result.data
          console.log('获取到合成视频数据:', mergeData)
          
          // 检查合成状态
          if (mergeData.mergeStatus === 1) {
            console.log('合成成功，获取视频信息')
            
            // 查找视频信息
            let videoUrl = null
            let iceMediaId = null
            
            if (mergeData.mergeVideoInfoList && mergeData.mergeVideoInfoList.length > 0) {
              // 优先查找有水印的视频（type=1）
              const watermarkedVideo = mergeData.mergeVideoInfoList.find(info => info.type === 1)
              const normalVideo = mergeData.mergeVideoInfoList.find(info => info.type === 0)
              
              const targetVideo = watermarkedVideo || normalVideo
              
              if (targetVideo) {
                videoUrl = targetVideo.videoUrl
                iceMediaId = targetVideo.iceMediaId
                console.log('找到视频信息:', { 
                  videoUrl, 
                  iceMediaId,
                  type: targetVideo.type,
                  mergeStatus: targetVideo.mergeStatus,
                  updateTime: targetVideo.updateTime
                })
              }
            }
            
            return {
              success: true,
              videoUrl: videoUrl,
              mergeName: mergeData.mergeName,
              iceMediaId: iceMediaId
            }
          } else if (mergeData.mergeStatus === 0) {
            console.log('合成失败')
            return {
              success: false,
              message: '视频合成失败'
            }
          } else {
            console.log('合成进行中，继续等待...')
          }
        } else {
          console.log('获取合成视频信息失败:', result)
        }
      } catch (error) {
        console.error(`第${attempt}次轮询失败:`, error)
      }
      
      // 等待5秒后继续
      await new Promise(resolve => setTimeout(resolve, 5000))
    }
    
    console.log('轮询超时，合成可能仍在进行中')
    return {
      success: false,
      message: '合成超时，请稍后查看结果'
    }
  }

  // 20. 完整的视频合成流程
  async completeVideoMerge(mediaList, templateId, mergeMode = 0, selectedAudio = null) {
    try {
      console.log('开始视频合成流程:', { mediaList, templateId, mergeMode, selectedAudio })
      
      // 1. 检查合成权限
      const canMerge = await this.checkCanMergeVideo()
      console.log('合成权限检查结果:', canMerge)
      
      if (!canMerge.data) {
        throw new Error('超过每日合成次数限制')
      }

      // 2. 准备合成参数
      const mergeParams = {
        mergeMode,
        videoTemplateId: templateId,
        userVideoIdList: mediaList.map(item => item.id),
        userVideoVolumeList: mediaList.map(() => 1), // 默认音量1
        // 注意：previewVideoId 是 PreviewVideo 表的ID，不是 SourceVideo 的 videoId
        // 在单条视频模式下，可以不传递 previewVideoId
        selectedAudioId: selectedAudio ? selectedAudio.videoId : null // 添加选中的音频ID
      }

      console.log('合成参数:', mergeParams)

      // 3. 发起合成
      const mergeResult = await this.mergeVideo(mergeParams)
      console.log('合成请求结果:', mergeResult)
      
      if (!mergeResult.data) {
        throw new Error('合成请求失败: ' + (mergeResult.msg || '未知错误'))
      }
      
      // 后端返回的是任务数量，不是mergeId
      // 我们需要通过查询最新的合成记录来获取真正的mergeId
      console.log('合成请求成功，任务数量:', mergeResult.data)
      
      // 等待一段时间让后端处理完成
      await new Promise(resolve => setTimeout(resolve, 2000))
      
      // 查询最新的合成记录
      const latestMergeResult = await this.getLatestMergeVideo()
      console.log('查询最新合成记录结果:', latestMergeResult)
      
      if (!latestMergeResult.data) {
        throw new Error('无法获取合成记录')
      }
      
      const mergeId = latestMergeResult.data.id
      console.log('获取到真正的mergeId:', mergeId)

      // 4. 轮询合成状态
      console.log('开始轮询合成状态, mergeId:', mergeId)
      const finalResult = await this.pollMergeStatus(mergeId)
      console.log('合成完成, 最终结果:', finalResult)
      
      // 5. 通过ICE Job ID获取视频URL
      let videoUrl = finalResult.videoUrl
      if (finalResult.iceMediaId) {
        console.log('检测到ICE Job ID，尝试通过ICE获取视频URL:', finalResult.iceMediaId)
        try {
          const iceResult = await this.getMergeVideoUrlByJobId(finalResult.iceMediaId)
          console.log('ICE API响应结果:', iceResult)
          
          if (iceResult.code === 0 && iceResult.data) {
            const iceData = iceResult.data
            if (iceData.mediaURL) {
              videoUrl = iceData.mediaURL
              console.log('成功通过ICE获取视频URL:', videoUrl)
            } else {
              console.log('ICE响应中没有mediaURL，使用VOD URL:', videoUrl)
            }
          } else {
            console.log('ICE API调用失败，使用VOD URL:', videoUrl)
          }
        } catch (iceError) {
          console.error('ICE获取视频URL失败，使用VOD URL:', iceError)
        }
      }
      
      return {
        success: true,
        mergeId,
        videoUrl: videoUrl,
        mergeName: finalResult.mergeName,
        message: '视频合成成功'
      }
    } catch (error) {
      console.error('视频合成失败:', error)
      return {
        success: false,
        message: error.message
      }
    }
  }

  // 21. 批量上传文件到阿里云VOD
  async batchUploadFiles(files) {
    const results = []
    
    for (const file of files) {
      try {
        // 使用新的VOD上传方式
        const uploadResult = await this.uploadToVod(file)
        
        // 注册素材到数据库
        const registerResult = await this.registerVideo({
          videoId: uploadResult.videoId,
          videoUrl: uploadResult.url,
          fileType: file.type.startsWith('image') ? 1 : 0,
          durationMs: 0,
          videoName: file.name
        })
        
        results.push({
          success: true,
          id: uploadResult.videoId,
          url: uploadResult.url,
          name: file.name,
          type: file.type.startsWith('image') ? 'image' : 'video'
        })
      } catch (error) {
        results.push({
          success: false,
          name: file.name,
          error: error.message
        })
      }
    }
    
    return results
  }

  // 22. 获取合成统计信息
  async getMergeStatistics() {
    try {
      const [sightsList, cityFootprint] = await Promise.all([
        this.getMergeSightsList(),
        this.getCityFootprint({})
      ])
      
      return {
        sightsCount: sightsList.data?.length || 0,
        cityCount: cityFootprint.data?.cityCount || 0,
        totalMerges: cityFootprint.data?.totalVisits || 0
      }
    } catch (error) {
      console.error('获取统计信息失败:', error)
      return {
        sightsCount: 0,
        cityCount: 0,
        totalMerges: 0
      }
    }
  }

  // 22. 通过ICE Job ID获取合成视频URL
  async getMergeVideoUrlByJobId(jobId) {
    try {
      console.log('通过ICE Job ID获取合成视频URL，jobId:', jobId)
      
      // 这个接口不需要认证，直接使用fetch
      const response = await fetch(`${this.baseURL}/aliyun-video/get-ice-video-url`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ jobId: jobId })
      })
      
      const data = await response.json()
      
      if (!response.ok) {
        throw new Error(data.msg || `HTTP ${response.status}`)
      }
      
      console.log('ICE API响应:', data)
      return data
    } catch (error) {
      console.error('通过ICE Job ID获取合成视频URL失败:', error)
      throw error
    }
  }
}

// 创建单例实例
const videoService = new VideoService()

// 初始化时从localStorage加载token
videoService.token = localStorage.getItem('token') || ''

// 添加调试方法到全局，方便在浏览器控制台中使用
if (typeof window !== 'undefined') {
  window.videoService = videoService
  window.debugAuth = () => videoService.debugAuthStatus()
  window.checkToken = () => videoService.checkTokenValidity()
}

export default videoService 