 // 模板服务
class TemplateService {
    constructor() {
      this.baseURL = '/api'
      this.token = localStorage.getItem('token') || ''
    }
  
    // 设置认证token
    setToken(token) {
      this.token = token
    }
  
    // 通用请求方法
    async request(url, options = {}) {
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
          throw new Error(data.msg || `HTTP ${response.status}`)
        }
        
        return data
      } catch (error) {
        console.error(`API请求失败: ${url}`, error)
        throw error
      }
    }
  
    // 获取模板列表 (APP端)
    async getTemplateList(page = 1, pageSize = 100, params = {}) {
      return this.request(`/app/video-template/list/${page}/${pageSize}`, {
        method: 'POST',
        body: JSON.stringify({
          templateType: '',
          needRecommend: false,
          coordinate: '',
          ...params
        })
      })
    }
  
    // 获取模板详情 (APP端)
    async getTemplateDetail(id, coordinate = '') {
      return this.request('/app/video-template/detail', {
        method: 'POST',
        body: JSON.stringify({ id, coordinate })
      })
    }
  
    // 获取推荐模板列表 (APP端)
    async getRecommendTemplates(params = {}) {
      return this.request('/app/video-template/recommend', {
        method: 'POST',
        body: JSON.stringify(params)
      })
    }
  
    // 获取极速模式结果 (APP端)
    async getSuperSpeedResult(params = {}) {
      return this.request('/app/video-template/super-speed', {
        method: 'POST',
        body: JSON.stringify(params)
      })
    }
  
    // 创建模板 (管理端)
    async createTemplate(templateData) {
      return this.request('/admin/video-template/create', {
        method: 'POST',
        body: JSON.stringify(templateData)
      })
    }
  
    // 更新模板 (管理端)
    async updateTemplate(templateData) {
      return this.request('/admin/video-template/update', {
        method: 'POST',
        body: JSON.stringify(templateData)
      })
    }
  
    // 删除模板 (管理端)
    async deleteTemplate(id) {
      return this.request(`/admin/video-template/delete/${id}`, {
        method: 'POST'
      })
    }
  
    // 强制删除模板 (管理端)
    async forceDeleteTemplate(id) {
      return this.request(`/admin/video-template/forceDelete/${id}`, {
        method: 'POST'
      })
    }
  
    // 获取模板列表 (管理端)
    async getAdminTemplateList(page = 1, pageSize = 100, params = {}) {
      return this.request(`/admin/video-template/list/${page}/${pageSize}`, {
        method: 'POST',
        body: JSON.stringify(params)
      })
    }
  
    // 查询单个模板 (管理端)
    async getTemplateById(templateData) {
      return this.request('/admin/video-template/queryOne', {
        method: 'POST',
        body: JSON.stringify(templateData)
      })
    }
  
    // 检查模板名称是否重复 (管理端)
    async checkTemplateNames(searchNames) {
      return this.request('/admin/video-template/searchNames', {
        method: 'POST',
        body: JSON.stringify({ searchNames })
      })
    }
  
    // 批量创建模板 (管理端)
    async batchCreateTemplates(templates) {
      return this.request('/admin/video-template/batchCreate', {
        method: 'POST',
        body: JSON.stringify(templates)
      })
    }
  
    // 模板类型管理
    async getTemplateTypes(page = 1, pageSize = 100, params = {}) {
      return this.request(`/admin/template-type/list/${page}/${pageSize}`, {
        method: 'POST',
        body: JSON.stringify(params)
      })
    }
  
    async createTemplateType(templateType) {
      return this.request('/admin/template-type/create', {
        method: 'POST',
        body: JSON.stringify(templateType)
      })
    }
  
    async updateTemplateType(templateType) {
      return this.request('/admin/template-type/update', {
        method: 'POST',
        body: JSON.stringify(templateType)
      })
    }
  
    async deleteTemplateType(id) {
      return this.request(`/admin/template-type/delete/${id}`, {
        method: 'POST'
      })
    }
  
    // 模板类型标签管理
    async setTemplateTypeTags(params) {
      return this.request('/admin/template-type/setTags', {
        method: 'POST',
        body: JSON.stringify(params)
      })
    }
  
    async removeTemplateTypeTags(params) {
      return this.request('/admin/template-type/removeTags', {
        method: 'POST',
        body: JSON.stringify(params)
      })
    }
  }
  
  // 创建单例实例
  const templateService = new TemplateService()
  
  export default templateService