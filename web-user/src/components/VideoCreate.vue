<template>
  <div class="video-create-page">
    <div class="container">
      <div class="form-section">
        <div class="logo">
          <div class="logo-icon">
            <i class="fas fa-leaf"></i>
          </div>
          <div class="logo-text">自然连心</div>
        </div>
        
        <h1 class="form-title">🎬 智能视频合成</h1>
        <p class="form-subtitle">上传您的活动素材，选择模板，一键生成精彩视频</p>
      
              <!-- 步骤指示器 -->
        <div class="section">
          <h3><i class="fas fa-list-ol"></i>合成步骤</h3>
          <div class="step-indicator">
            <div class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
              <span class="step-number">1</span>
              <span class="step-text">上传素材</span>
            </div>
            <div class="step-line"></div>
            <div class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
              <span class="step-number">2</span>
              <span class="step-text">选择模板</span>
            </div>
            <div class="step-line"></div>
            <div class="step" :class="{ active: currentStep >= 3, completed: currentStep > 3 }">
              <span class="step-number">3</span>
              <span class="step-text">合成视频</span>
            </div>
            <div class="step-line"></div>
            <div class="step" :class="{ active: currentStep >= 4, completed: currentStep > 4 }">
              <span class="step-number">4</span>
              <span class="step-text">完成</span>
            </div>
          </div>
        </div>

              <!-- 步骤1: 上传素材 -->
        <div v-if="currentStep === 1" class="step-content">
          <div class="section">
            <h3><i class="fas fa-cloud-upload-alt"></i>上传活动素材</h3>
        
                    <div class="upload-area" @click="goToVodUpload">
              <div class="upload-icon">📁</div>
              <div class="upload-text">点击上传活动素材</div>
              <div class="upload-hint">支持mp4, avi, mov等视频格式</div>
            </div>
        
          </div>
          
          <!-- 用户视频列表 -->
          <div class="section">
            <h3><i class="fas fa-video"></i>我的活动素材</h3>
            <div class="selection-info">已选择 {{ selectedVideos.length }} 个视频</div>
                       <div class="videos-grid" v-if="userVideos.length > 0">
              <div v-for="(item, index) in userVideos" :key="item.id" 
                   class="video-card" 
                   :class="{ selected: isVideoSelected(item.id) }"
                   @click="toggleVideoSelection(item)">
                                <div class="video-thumbnail">
                   <video controls 
                          :src="item.url || item.video_url || item.videoUrl" 
                          :alt="item.title || item.videoName || item.video_name"
                          @error="handleVideoError"
                          @loadstart="handleVideoLoadStart"
                          @canplay="handleVideoCanPlay">
                   </video>
                   <div class="video-play-btn" @click.stop="previewVideo(item)">
                     <i class="fas fa-play"></i>
                   </div>
                 </div>
                 <div class="video-info">
                   <div class="video-title">{{ item.title || item.videoName || item.video_name || '未命名视频' }}</div>
                   <div class="video-meta">
                     <p><strong>ID:</strong> {{ item.id }}</p>
                     <p><strong>上传时间:</strong> {{ formatTime(item.createTime || item.create_time) }}</p>
                   </div>
                   <div class="video-actions">
                     <button class="btn-small btn-play" @click.stop="previewVideo(item)">
                       <i class="fas fa-play"></i> 预览
                     </button>
                   </div>
                 </div>
             </div>
           </div>
                        <div v-else class="no-videos">
               <i class="fas fa-video"></i>
               <p>暂无上传的活动素材</p>
               <p class="text-sm">请先上传视频</p>
             </div>
           
                        <!-- 选择操作按钮 -->
             <div class="selection-actions" v-if="userVideos.length > 0">
               <button class="btn-primary" @click="selectAllVideos">
                 <i class="fas fa-check-double"></i> 全选
               </button>
               <button class="btn-secondary" @click="clearSelection">
                 <i class="fas fa-times"></i> 清空选择
               </button>
               <button class="btn-primary" @click="previewSelectedVideos" :disabled="selectedVideos.length === 0">
                 <i class="fas fa-eye"></i> 预览选中视频
               </button>
             </div>
         </div>
         
         <!-- 视频预览弹窗 -->
         <div v-if="showPreviewModal" class="preview-modal-overlay" @click="closePreviewModal">
           <div class="preview-modal-content" @click.stop>
             <div class="preview-modal-header">
               <h3>{{ previewModalTitle }}</h3>
               <button @click="closePreviewModal" class="close-btn">×</button>
             </div>
             <div class="preview-modal-body">
               <div v-if="previewVideos.length === 1" class="single-video-preview">
                 <video controls :src="previewVideos[0].url || previewVideos[0].video_url || previewVideos[0].videoUrl" class="preview-video"></video>
                 <div class="video-details">
                   <h4>{{ previewVideos[0].title || previewVideos[0].videoName || previewVideos[0].video_name || '未命名视频' }}</h4>
                   <p>上传时间: {{ formatTime(previewVideos[0].createTime || previewVideos[0].create_time) }}</p>
                 </div>
               </div>
               <div v-else class="multi-video-preview">
                 <div class="preview-video-list">
                   <div v-for="(video, index) in previewVideos" :key="video.id" class="preview-video-item">
                     <div class="preview-video-header">
                       <span class="video-index">{{ index + 1 }}</span>
                       <span class="video-name">{{ video.title || video.videoName || video.video_name || '未命名视频' }}</span>
                     </div>
                     <video controls :src="video.url || video.video_url || video.videoUrl" class="preview-video"></video>
                     <div class="video-details">
                       <p>上传时间: {{ formatTime(video.createTime || video.create_time) }}</p>
                     </div>
                   </div>
                 </div>
               </div>
             </div>
           </div>
         </div>
        
             <div class="step-actions">
               <button class="btn-primary" @click="nextStep" :disabled="selectedVideos.length === 0">
                 <i class="fas fa-arrow-right"></i> 下一步：选择模板
               </button>
             </div>
           </div>

        <!-- 步骤2: 配置视频合成 -->
        <div v-if="currentStep === 2" class="step-content">
          <div class="section">
            <h3><i class="fas fa-cogs"></i>配置视频合成</h3>
            <p class="section-description">请按顺序完成以下配置步骤</p>
            
            <!-- 配置步骤按钮 -->
            <div class="config-steps">
              <div class="config-step" :class="{ completed: audioSelection !== 'auto' || selectedAudio }">
                <div class="step-number">1</div>
                <div class="step-content">
                  <h4>选择背景音乐</h4>
                  <p>配置视频的背景音乐</p>
                  <button @click="showAudioModal = true" class="btn-step" :class="{ completed: audioSelection !== 'auto' || selectedAudio }">
                    <i class="fas fa-music"></i>
                    {{ audioSelection === 'auto' ? '自动选择' : '已选择音频' }}
                  </button>
                </div>
              </div>
              
              <div class="config-step" :class="{ completed: selectedTemplate }">
                <div class="step-number">2</div>
                <div class="step-content">
                  <h4>选择视频模板</h4>
                  <p>选择或创建视频合成模板</p>
                  <button @click="showTemplateModal = true" class="btn-step" :class="{ completed: selectedTemplate }">
                    <i class="fas fa-palette"></i>
                    {{ selectedTemplate ? '已选择模板' : '选择模板' }}
                  </button>
                </div>
              </div>
              
              <div class="config-step" :class="{ completed: selectedMergeMode !== null }">
                <div class="step-number">3</div>
                <div class="step-content">
                  <h4>选择合成模式</h4>
                  <p>选择视频合成模式</p>
                  <button @click="showModeModal = true" class="btn-step" :class="{ completed: selectedMergeMode !== null }">
                    <i class="fas fa-cogs"></i>
                    {{ selectedMergeMode !== null ? '已选择模式' : '选择模式' }}
                  </button>
                </div>
              </div>
            </div>
            
            <div class="step-actions">
              <button class="btn-secondary" @click="prevStep">
                <i class="fas fa-arrow-left"></i> 上一步
              </button>
              <button class="btn-primary" @click="nextStep" :disabled="!canProceedToNext">
                <i class="fas fa-arrow-right"></i> 下一步：开始合成
              </button>
            </div>
          </div>
        </div>
        
        <!-- 音频选择弹窗 -->
        <div v-if="showAudioModal" class="modal-overlay" @click="showAudioModal = false">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h3><i class="fas fa-music"></i> 选择背景音乐</h3>
              <button @click="showAudioModal = false" class="close-btn">×</button>
            </div>
            <div class="modal-body">
              <div class="audio-section">
                <h4>🎵 选择背景音乐</h4>
                <div class="audio-options">
                  <label class="audio-option">
                    <input type="radio" v-model="audioSelection" value="auto" />
                    <span>自动选择</span>
                  </label>
                  <label class="audio-option">
                    <input type="radio" v-model="audioSelection" value="manual" />
                    <span>手动选择</span>
                  </label>
                </div>
                
                <!-- 手动选择音频 -->
                <div v-if="audioSelection === 'manual'" class="audio-list">
                  <div class="audio-loading" v-if="loadingAudio">
                    <p>正在加载音频素材...</p>
                  </div>
                  <div v-else-if="audioMaterials.length > 0" class="audio-grid">
                    <div v-for="audio in audioMaterials" :key="audio.id" 
                         class="audio-item" 
                         :class="{ selected: selectedAudio?.id === audio.id }"
                         @click="selectAudio(audio)">
                      <div class="audio-preview">
                        <div class="audio-icon">🎵</div>
                        <audio controls :src="audio.videoUrl" class="audio-player"></audio>
                      </div>
                      <div class="audio-info">
                        <p class="audio-name">{{ audio.materialName || '未命名音频' }}</p>
                        <p class="audio-duration">{{ formatDuration(audio.durationMs) }}</p>
                      </div>
                    </div>
                  </div>
                  <div v-else class="no-audio">
                    <p>暂无可用的音频素材</p>
                  </div>
                </div>
              </div>
              
              <div class="modal-actions">
                <button @click="showAudioModal = false" class="btn-secondary">取消</button>
                <button @click="confirmAudioSelection" class="btn-primary">确认选择</button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 模板选择弹窗 -->
        <div v-if="showTemplateModal" class="modal-overlay" @click="showTemplateModal = false">
          <div class="modal-content large-modal" @click.stop>
            <div class="modal-header">
              <h3><i class="fas fa-palette"></i> 选择视频模板</h3>
              <button @click="showTemplateModal = false" class="close-btn">×</button>
            </div>
            <div class="modal-body">
              <!-- 模板操作按钮 -->
              <div class="template-actions">
                <button @click="showCreateTemplate = true" class="btn-primary">
                  <i class="fas fa-plus"></i> 创建新模板
                </button>
                <button @click="loadTemplates" class="btn-secondary">
                  <i class="fas fa-sync-alt"></i> 刷新模板
                </button>
              </div>
              
              <!-- 模板选择 -->
              <div class="template-section">
                <div class="template-grid">
                  <div v-for="template in videoTemplates" :key="template.id" 
                       class="template-card" 
                       :class="{ selected: selectedTemplate?.id === template.id }"
                       @click="selectTemplate(template)">
                    <div class="template-preview">
                      <img :src="template.previewUrl || '/default-template.jpg'" :alt="template.name" />
                    </div>
                    <div class="template-info">
                      <h4>{{ template.templateName || template.name }}</h4>
                      <p>{{ template.remarks || template.description }}</p>
                      <span class="template-type">{{ getTemplateTypeName(template.templateType || template.type) }}</span>
                      <span class="template-direction">{{ template.verticalType === 1 ? '竖屏' : '横屏' }}</span>
                    </div>
                    <div class="template-card-actions">
                      <button @click.stop="deleteTemplate(template)" class="delete-template-btn" title="删除模板">
                        <i class="fas fa-trash"></i>
                      </button>
                    </div>
                  </div>
                </div>
              </div>
              
              <div class="modal-actions">
                <button @click="showTemplateModal = false" class="btn-secondary">取消</button>
                <button @click="confirmTemplateSelection" class="btn-primary" :disabled="!selectedTemplate">确认选择</button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 合成模式选择弹窗 -->
        <div v-if="showModeModal" class="modal-overlay" @click="showModeModal = false">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h3><i class="fas fa-cogs"></i> 选择合成模式</h3>
              <button @click="showModeModal = false" class="close-btn">×</button>
            </div>
            <div class="modal-body">
              <div class="merge-mode-section">
                <div class="mode-options">
                  <label v-for="mode in mergeModeOptions" :key="mode.value" 
                         class="mode-option" :class="{ selected: selectedMergeMode === mode.value }">
                    <input type="radio" v-model="selectedMergeMode" :value="mode.value" />
                    <div class="mode-content">
                      <h4>{{ mode.label }}</h4>
                      <p>{{ mode.description }}</p>
                    </div>
                  </label>
                </div>
              </div>
              
              <div class="modal-actions">
                <button @click="showModeModal = false" class="btn-secondary">取消</button>
                <button @click="confirmModeSelection" class="btn-primary" :disabled="selectedMergeMode === null">确认选择</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 创建模板弹窗 -->
        <div v-if="showCreateTemplate" class="modal-overlay" @click="showCreateTemplate = false">
          <div class="modal-content large-modal" @click.stop>
            <div class="modal-header">
              <h3>创建新模板</h3>
              <button @click="showCreateTemplate = false" class="close-btn">×</button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="createTemplate">
                <!-- 基本信息 -->
                <div class="form-section">
                  <h4>基本信息</h4>
                  <div class="form-group">
                    <label>模板名称 *</label>
                    <input v-model="newTemplate.templateName" type="text" required placeholder="请输入模板名称" />
                  </div>
                  <div class="form-group">
                    <label>模板类型 *</label>
                    <select v-model="newTemplate.templateType" required>
                      <option value="">请选择模板类型</option>
                      <option value="0">景点模板</option>
                      <option value="1">品牌模板</option>
                      <option value="2">广告模板</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>视频方向 *</label>
                    <select v-model="newTemplate.verticalType" required>
                      <option value="0">横屏</option>
                      <option value="1">竖屏</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>用户视频数量 *</label>
                    <input v-model="newTemplate.userVideoCount" type="number" min="1" max="10" required placeholder="请输入用户视频数量" />
                  </div>
                  <div class="form-group">
                    <label>素材视频数量</label>
                    <input v-model="newTemplate.sysVideoCount" type="number" min="0" max="10" placeholder="请输入素材视频数量" />
                  </div>
                  <div class="form-group">
                    <label>备注</label>
                    <textarea v-model="newTemplate.remarks" placeholder="请输入模板备注"></textarea>
                  </div>
                </div>

                <!-- 时间线配置 -->
                <div class="form-section">
                  <h4>时间线配置</h4>
                  <div class="timeline-config">
                    <div class="timeline-header">
                      <span>镜头配置</span>
                      <button type="button" @click="addTimelineItem" class="add-btn">+ 添加镜头</button>
                    </div>
                    <div class="timeline-items">
                      <div v-for="(item, index) in newTemplate.timeLineItems" :key="index" class="timeline-item">
                        <div class="timeline-item-header">
                          <span>镜头 {{ index + 1 }}</span>
                          <button type="button" @click="removeTimelineItem(index)" class="remove-btn">删除</button>
                        </div>
                        <div class="timeline-item-content">
                          <div class="form-row">
                            <div class="form-group">
                              <label>镜头位置</label>
                              <input v-model="item.index" type="number" min="0" placeholder="从0开始" />
                            </div>
                            <div class="form-group">
                              <label>镜头时长(秒)</label>
                              <input v-model="item.timeLength" type="number" min="0.1" step="0.1" placeholder="如：5.0" />
                            </div>
                            <div class="form-group">
                              <label>音量(0-1)</label>
                              <input v-model="item.volume" type="number" min="0" max="1" step="0.1" placeholder="如：1.0" />
                            </div>
                          </div>
                          <div class="form-row">
                            <div class="form-group">
                              <label>视频类型</label>
                              <select v-model="item.videoType">
                                <option value="0">素材视频</option>
                                <option value="1">用户视频</option>
                              </select>
                            </div>
                            <div class="form-group">
                              <label>素材标签ID</label>
                              <input v-model="item.materialType" type="text" placeholder="素材视频时填写" />
                            </div>
                            <div class="form-group">
                              <label>提示语</label>
                              <input v-model="item.tips" type="text" placeholder="用户视频时填写" />
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 视频合成参数 -->
                <div class="form-section">
                  <h4>视频合成参数</h4>
                  <div class="form-group">
                    <label>自适应模式</label>
                    <select v-model="newTemplate.videoParams.adaptMode">
                      <option value="crop">裁剪模式</option>
                      <option value="scale">缩放模式</option>
                      <option value="pad">填充模式</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>视频质量</label>
                    <select v-model="newTemplate.videoParams.quality">
                      <option value="high">高质量</option>
                      <option value="medium">中等质量</option>
                      <option value="low">低质量</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>镜头总长(毫秒)</label>
                    <input v-model="newTemplate.timeLineMs" type="number" min="0" placeholder="如：5000" />
                  </div>
                </div>

                <!-- 滤镜和特效 -->
                <div class="form-section">
                  <h4>滤镜和特效</h4>
                  <div class="form-group">
                    <label>滤镜效果</label>
                    <select v-model="newTemplate.filterEffect">
                      <option value="">无滤镜</option>
                      <option value="m1">90s现代胶片-富贵</option>
                      <option value="m2">复古胶片</option>
                      <option value="m3">黑白经典</option>
                      <option value="m4">暖色调</option>
                      <option value="m5">冷色调</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>电影感特效</label>
                    <select v-model="newTemplate.movieEffectFlag">
                      <option :value="true">启用</option>
                      <option :value="false">禁用</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>音频标签ID</label>
                    <input v-model="newTemplate.musicTagId" type="text" placeholder="音频所属的标签ID" />
                  </div>
                </div>

                <!-- 高级设置 -->
                <div class="form-section">
                  <h4>高级设置</h4>
                  <div class="form-group">
                    <label>排序索引</label>
                    <input v-model="newTemplate.sortIndex" type="number" min="0" placeholder="数字越小越靠前" />
                  </div>
                  <div class="form-group">
                    <label>个性化设置</label>
                    <select v-model="newTemplate.advancedType">
                      <option value="1">B端</option>
                      <option value="2">C端</option>
                      <option value="3">B,C端</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>是否推荐</label>
                    <select v-model="newTemplate.recommendFlag">
                      <option :value="true">是</option>
                      <option :value="false">否</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>是否公共模板</label>
                    <select v-model="newTemplate.publicFlag">
                      <option :value="true">是</option>
                      <option :value="false">否</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>是否启用</label>
                    <select v-model="newTemplate.enableFlag">
                      <option :value="true">是</option>
                      <option :value="false">否</option>
                    </select>
                  </div>
                </div>

                <div class="form-actions">
                  <button type="button" @click="showCreateTemplate = false" class="cancel-btn">取消</button>
                  <button type="submit" class="submit-btn">创建模板</button>
                </div>
              </form>
            </div>
          </div>
        </div>

        <!-- 步骤3: 合成视频 -->
        <div v-if="currentStep === 3" class="step-content">
          <div class="section">
            <h3><i class="fas fa-video"></i>视频合成中</h3>
        
            <!-- 合成状态 -->
            <div class="merge-status">
              <div class="status-card" :class="mergeStatus">
                <div class="status-icon">
                  <span v-if="mergeStatus === 'processing'">⏳</span>
                  <span v-else-if="mergeStatus === 'success'">✅</span>
                  <span v-else-if="mergeStatus === 'failed'">❌</span>
                  <span v-else>📹</span>
                </div>
                <div class="status-info">
                  <h3>{{ getStatusText() }}</h3>
                  <p>{{ getStatusDescription() }}</p>
                  <div v-if="mergeProgress > 0" class="progress-info">
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: mergeProgress + '%' }"></div>
                    </div>
                    <span>{{ mergeProgress }}%</span>
                  </div>
                  <div v-if="mergeError" class="error-message">
                    <p class="error-text">{{ mergeError }}</p>
                    <button @click="retryMerge" class="retry-btn">重试</button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 合成结果 -->
            <div v-if="generatedVideoUrl" class="merge-result">
              <h3>🎉 合成完成！</h3>
              <div class="video-player">
                <video :src="generatedVideoUrl" controls width="100%" height="300"></video>
              </div>
              <div class="video-actions">
                <button @click="downloadVideo" class="action-btn download-btn">
                  <i class="fas fa-download"></i> 下载视频
                </button>
                <button @click="copyVideoUrl" class="action-btn copy-btn">
                  <i class="fas fa-copy"></i> 复制链接
                </button>
                <button @click="saveVideo" class="action-btn save-btn">
                  <i class="fas fa-save"></i> 保存到个人中心
                </button>
              </div>
            </div>

            <div class="step-actions">
              <button class="btn-secondary" @click="prevStep">
                <i class="fas fa-arrow-left"></i> 上一步
              </button>
              <button v-if="mergeStatus === 'success'" class="btn-primary" @click="nextStep">
                <i class="fas fa-check"></i> 完成
              </button>
            </div>
          </div>
        </div>
      

          <!-- 步骤4: 完成 -->
        <div v-if="currentStep === 4" class="step-content">
          <div class="section">
            <div class="completion-section">
              <div class="success-icon">🎉</div>
              <h2>视频合成完成！</h2>
              <p>您的视频已成功合成并保存到个人中心</p>
              
              <div class="completion-actions">
                <button @click="goToPersonalCenter" class="btn-primary">
                  <i class="fas fa-folder"></i> 查看合成视频
                </button>
                <button @click="createNewVideo" class="btn-secondary">
                  <i class="fas fa-plus"></i> 创建新视频
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="image-section">
        <div class="image-content">
          <i class="fas fa-video"></i>
          <h2>智能视频合成</h2>
          <p>上传您的活动素材<br>选择模板，一键生成精彩视频</p>
          <div class="features">
            <div class="feature-item">
              <i class="fas fa-magic"></i>
              <span>智能模板匹配</span>
            </div>
            <div class="feature-item">
              <i class="fas fa-bolt"></i>
              <span>快速合成处理</span>
            </div>
            <div class="feature-item">
              <i class="fas fa-share-alt"></i>
              <span>便捷分享下载</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import videoService from '../services/videoService.js'
import templateService from '../services/templateService.js'

const router = useRouter()
const token = localStorage.getItem('token') || ''

// 状态管理
const currentStep = ref(1)
const mediaList = ref([])
const selectedFiles = ref([])
const uploadProgress = ref(0)
const mergeStatus = ref('idle') // idle, processing, success, failed
const mergeProgress = ref(0)
const mergeError = ref('')
const mergeTaskId = ref(null)
const generatedVideoUrl = ref('')
const selectedTemplate = ref(null)
const selectedMergeMode = ref(0)



// 模板管理
const showCreateTemplate = ref(false)
const showAudioModal = ref(false)
const showTemplateModal = ref(false)
const showModeModal = ref(false)
const newTemplate = ref({
  templateName: '',
  templateType: '',
  verticalType: 0,
  userVideoCount: 1,
  sysVideoCount: 0,
  remarks: '',
  enableFlag: true,
  publicFlag: true,
  timeLineItems: [], // 新增时间线配置
  videoParams: { // 新增视频合成参数
    adaptMode: 'crop',
    quality: 'high'
  },
  timeLineMs: 0, // 新增镜头总长
  filterEffect: '', // 新增滤镜效果
  movieEffectFlag: false, // 新增电影感特效
  musicTagId: '', // 新增音频标签ID
  sortIndex: 0, // 新增排序索引
  advancedType: 1, // 新增个性化设置
  recommendFlag: true // 新增是否推荐
})

// 初始化默认时间线项
function initDefaultTimeline() {
  newTemplate.value.timeLineItems = [{
    index: 0,
    timeLength: 5.0,
    volume: 1.0,
    videoType: 0, // 素材视频
    materialType: '1',
    tips: ''
  }]
}

// 合成模式选项
const mergeModeOptions = ref([
  { value: 0, label: '单条视频模式', description: '使用单个视频素材进行合成' },
  { value: 1, label: '精选模式', description: '合成两条视频：同款+替换素材' },
  { value: 2, label: '推荐模式', description: '智能推荐模板和素材' },
  { value: 3, label: '新模式(2024-08-27)', description: '每个模板合成两个视频' }
])

// 视频模板数据
const videoTemplates = ref([])

// 用户视频数据
const userVideos = ref([])
const selectedVideos = ref([])

// 预览相关数据
const showPreviewModal = ref(false)
const previewVideos = ref([])
const previewModalTitle = ref('')

// 音频相关数据
const audioSelection = ref('auto') // auto: 自动选择, manual: 手动选择
const audioMaterials = ref([])
const selectedAudio = ref(null)
const loadingAudio = ref(false)

// 定时器
let progressTimer = null
let statusCheckTimer = null

// 文件上传相关
const fileInput = ref(null)

// 计算属性
const canProceedToNext = computed(() => {
  return selectedTemplate.value && 
         (audioSelection.value === 'auto' || selectedAudio.value) && 
         selectedMergeMode.value !== null
})

// 弹窗确认方法
function confirmAudioSelection() {
  showAudioModal.value = false
}

function confirmTemplateSelection() {
  showTemplateModal.value = false
}

function confirmModeSelection() {
  showModeModal.value = false
}

// 跳转到用户视频上传页面
function goToVodUpload() {
  router.push('/vod-upload')
}

// 获取用户视频列表
async function fetchUserVideos() {
  try {
    console.log('开始获取用户视频列表...')
    const response = await fetch('/api/aliyun-video/source-videos', {
      method: 'GET',
      headers: { 
        'Authorization': 'Bearer ' + token 
      }
    })
    const data = await response.json()
    console.log('获取用户视频列表响应:', data)
    
    if (data.code === 0 && Array.isArray(data.data)) {
      userVideos.value = data.data
      console.log('用户视频列表:', userVideos.value)
      
      // 检查每个视频的URL
      userVideos.value.forEach((video, index) => {
        console.log(`视频 ${index + 1}:`, {
          id: video.id,
          title: video.title,
          url: video.url,
          videoId: video.videoId,
          duration: video.duration
        })
        
        // 如果URL为空或无效，尝试使用其他字段
        if (!video.url || video.url === 'null' || video.url === 'undefined') {
          if (video.video_url) {
            video.url = video.video_url
            console.log(`使用video_url字段: ${video.video_url}`)
          } else if (video.videoUrl) {
            video.url = video.videoUrl
            console.log(`使用videoUrl字段: ${video.videoUrl}`)
          } else {
            console.warn(`视频 ${video.id} 没有有效的URL`)
          }
        }
      })
    } else {
      console.error('获取用户视频列表失败:', data.msg || '未知错误')
      userVideos.value = []
    }
  } catch (error) {
    console.error('获取用户视频列表失败:', error)
    userVideos.value = []
  }
}

// 格式化时间
function formatTime(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

// 视频选择相关方法
function isVideoSelected(videoId) {
  return selectedVideos.value.some(video => video.id === videoId)
}

function toggleVideoSelection(video) {
  const index = selectedVideos.value.findIndex(v => v.id === video.id)
  if (index > -1) {
    selectedVideos.value.splice(index, 1)
  } else {
    selectedVideos.value.push(video)
  }
}

function selectAllVideos() {
  selectedVideos.value = [...userVideos.value]
}

function clearSelection() {
  selectedVideos.value = []
}

// 预览相关方法
function previewVideo(video) {
  previewVideos.value = [video]
  previewModalTitle.value = '预览视频'
  showPreviewModal.value = true
}

function previewSelectedVideos() {
  if (selectedVideos.value.length === 0) {
    alert('请先选择要预览的视频')
    return
  }
  previewVideos.value = [...selectedVideos.value]
  previewModalTitle.value = `预览选中视频 (${selectedVideos.value.length}个)`
  showPreviewModal.value = true
}

function closePreviewModal() {
  showPreviewModal.value = false
  previewVideos.value = []
  previewModalTitle.value = ''
}

// 音频相关方法
async function loadAudioMaterials() {
  if (audioSelection.value === 'manual' && audioMaterials.value.length === 0) {
    loadingAudio.value = true
    try {
      const response = await fetch('/api/aliyun-video/audio-material/list?page=1&size=50', {
        method: 'GET',
        headers: { 
          'Authorization': 'Bearer ' + token 
        }
      })
      const data = await response.json()
      console.log('音频素材列表响应:', data)
      if (data.code === 0 && data.data && data.data.records) {
        audioMaterials.value = data.data.records
      } else {
        console.log('获取音频素材列表失败:', data.msg)
        audioMaterials.value = []
      }
    } catch (error) {
      console.error('获取音频素材列表失败:', error)
      audioMaterials.value = []
    } finally {
      loadingAudio.value = false
    }
  }
}

function selectAudio(audio) {
  selectedAudio.value = audio
}

function formatDuration(durationMs) {
  if (!durationMs) return '未知时长'
  const seconds = Math.floor(durationMs / 1000)
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`
}

// 视频错误处理
function handleVideoError(event) {
  console.error('视频加载错误:', event)
  console.error('视频元素:', event.target)
  console.error('视频URL:', event.target.src)
  
  // 获取更多错误信息
  const video = event.target
  const error = video.error
  if (error) {
    console.error('视频错误代码:', error.code)
    console.error('视频错误消息:', error.message)
  }
  
  // 尝试获取视频的其他信息
  const videoItem = userVideos.value.find(v => 
    v.url === video.src || 
    v.video_url === video.src || 
    v.videoUrl === video.src
  )
  
  if (videoItem) {
    console.error('视频项信息:', {
      id: videoItem.id,
      title: videoItem.title,
      url: videoItem.url,
      videoId: videoItem.videoId
    })
  }
  
  // 显示用户友好的错误信息
  const errorMessage = '视频加载失败，可能是网络问题或视频文件不可访问'
  console.error(errorMessage)
  
  // 可以在这里添加用户提示
  // alert(errorMessage)
}

function handleVideoLoadStart(event) {
  console.log('视频开始加载:', event.target.src)
}

function handleVideoCanPlay(event) {
  console.log('视频可以播放:', event.target.src)
}

function triggerFileInput() {
  fileInput.value?.click()
}

function onDrop(e) {
  e.preventDefault()
  const files = Array.from(e.dataTransfer.files)
  handleFiles(files)
}

function onFileChange(e) {
  const files = Array.from(e.target.files)
  handleFiles(files)
}

function handleFiles(files) {
  selectedFiles.value = files
  uploadFiles()
}

// 1. 获取上传凭证
async function getUploadAuth(fileType = 0) {
  try {
  const resp = await fetch('/api/aliyun-video/upload-auth', {
    method: 'POST',
    headers: { 
      'Authorization': 'Bearer ' + token, 
      'Content-Type': 'application/json' 
    },
    body: JSON.stringify({ fileType })
  })
  const data = await resp.json()
    if (data.code === 1) {
      return data.data
    } else {
      throw new Error(data.msg || '获取上传凭证失败')
    }
  } catch (error) {
    console.error('获取上传凭证失败:', error)
    throw error
  }
}

// 2. 上传文件到阿里云VOD
async function uploadFiles() {
  if (!selectedFiles.value.length) return
  
  uploadProgress.value = 0
  const totalFiles = selectedFiles.value.length
  let completedFiles = 0
  
  try {
    const results = []
    
    // 逐个上传文件
    for (const file of selectedFiles.value) {
      try {
        // 使用新的VOD上传方式
        const result = await videoService.uploadToVod(file)
        
        // 注册素材到数据库
        const registerResult = await videoService.registerVideo({
          videoId: result.videoId,
          videoUrl: result.url,
          fileType: file.type.startsWith('image') ? 1 : 0,
          durationMs: 0,
          videoName: file.name
        })
        
        results.push({
          success: true,
          id: result.videoId,
          url: result.url,
          name: file.name,
          type: file.type.startsWith('image') ? 'image' : 'video'
        })
        
        completedFiles++
        uploadProgress.value = Math.round((completedFiles / totalFiles) * 100)
        
      } catch (error) {
        console.error(`文件 ${file.name} 上传失败:`, error)
        results.push({
          success: false,
          name: file.name,
          error: error.message
        })
        
        completedFiles++
        uploadProgress.value = Math.round((completedFiles / totalFiles) * 100)
      }
    }
    
    // 处理上传结果
    const successResults = results.filter(r => r.success)
    const failedResults = results.filter(r => !r.success)
    
    // 添加到媒体列表
    mediaList.value.push(...successResults)
    
    // 显示失败的文件
    if (failedResults.length > 0) {
      alert(`以下文件上传失败:\n${failedResults.map(r => r.name).join('\n')}`)
    }
    
    selectedFiles.value = []
    
    setTimeout(() => {
      uploadProgress.value = 0
    }, 1000)
    
  } catch (error) {
    console.error('批量上传失败:', error)
    alert('上传失败: ' + error.message)
  }
}

// 移除素材
function removeMedia(index) {
  mediaList.value.splice(index, 1)
}

// 模板管理
async function loadTemplates() {
  try {
    // 设置token
    templateService.setToken(token)
    
    const result = await templateService.getTemplateList(1, 100, {
      templateType: '',
      needRecommend: false,
      coordinate: '',
      city: '北京' // 添加城市参数，这样会查询景点模板
    })
    
    console.log('模板API响应:', result)
    console.log('result.code:', result.code)
    console.log('result.data:', result.data)
    console.log('result.data?.records:', result.data?.records)
    
    if (result.code === 1) {
      if (result.data && result.data.records && result.data.records.length > 0) {
        videoTemplates.value = result.data.records
        console.log('加载模板成功:', videoTemplates.value)
      } else {
        videoTemplates.value = []
        console.log('模板列表为空 - 可能原因：1. 没有预览视频数据 2. 模板未启用 3. 模板类型不匹配')
        console.log('result.data:', result.data)
        console.log('result.data?.records:', result.data?.records)
      }
    } else {
      console.error('加载模板失败:', result.msg)
    }
  } catch (error) {
    console.error('加载模板失败:', error)
  }
}

async function createTemplate() {
  try {
    // 设置token
    templateService.setToken(token)
    
    // 处理时间线数据
    const timeLineJson = JSON.stringify(newTemplate.value.timeLineItems)
    
    // 处理视频合成参数
    const videoParamsJson = JSON.stringify(newTemplate.value.videoParams)
    
    // 构建提交的数据
    const submitData = {
      ...newTemplate.value,
      timeLine: timeLineJson,
      videoParams: videoParamsJson,
      timeLineMs: newTemplate.value.timeLineMs || 0
    }
    
    // 移除前端特有的字段
    delete submitData.timeLineItems
    
    console.log('创建模板参数:', submitData)
    const result = await templateService.createTemplate(submitData)
    console.log('创建模板响应:', result)
    
    if (result.code === 1) {
      alert('模板创建成功！')
      showCreateTemplate.value = false
      // 重置表单
      resetTemplateForm()
      // 等待一秒后重新加载模板列表，确保数据库事务完成
      setTimeout(async () => {
        await loadTemplates()
      }, 1000)
    } else {
      console.error('模板创建失败，响应码:', result.code, '消息:', result.msg)
      alert('模板创建失败: ' + result.msg)
    }
  } catch (error) {
    console.error('创建模板失败:', error)
    alert('创建模板失败: ' + error.message)
  }
}

// 删除模板
async function deleteTemplate(template) {
  if (!confirm(`确定要删除模板"${template.templateName || template.name}"吗？此操作不可恢复。`)) {
    return
  }
  
  try {
    // 设置token
    templateService.setToken(token)
    
    console.log('删除模板参数:', template.id)
    const result = await templateService.deleteTemplate(template.id)
    console.log('删除模板响应:', result)
    
    if (result.code === 1) {
      alert('模板删除成功！')
      // 如果删除的是当前选中的模板，清空选择
      if (selectedTemplate.value?.id === template.id) {
        selectedTemplate.value = null
      }
      // 重新加载模板列表
      await loadTemplates()
    } else {
      console.error('模板删除失败，响应码:', result.code, '消息:', result.msg)
      alert('模板删除失败: ' + result.msg)
    }
  } catch (error) {
    console.error('删除模板失败:', error)
    alert('删除模板失败: ' + error.message)
  }
}

// 重置模板表单
function resetTemplateForm() {
  newTemplate.value = {
    templateName: '',
    templateType: '',
    verticalType: 0,
    userVideoCount: 1,
    sysVideoCount: 0,
    remarks: '',
    enableFlag: true,
    publicFlag: true,
    timeLineItems: [],
    videoParams: {
      adaptMode: 'Contain',
      quality: 'high'
    },
    timeLineMs: 0,
    filterEffect: '',
    movieEffectFlag: false,
    musicTagId: '',
    sortIndex: 0,
    advancedType: 1,
    recommendFlag: true
  }
  initDefaultTimeline()
}

// 添加时间线项
function addTimelineItem() {
  newTemplate.value.timeLineItems.push({
    index: newTemplate.value.timeLineItems.length,
    timeLength: 1.0,
    volume: 1.0,
    videoType: 0, // 素材视频
    materialType: '',
    tips: ''
  })
}

// 移除时间线项
function removeTimelineItem(index) {
  newTemplate.value.timeLineItems.splice(index, 1)
}

// 模板选择
function selectTemplate(template) {
  selectedTemplate.value = template
}

function getTemplateTypeName(type) {
  const types = {
    0: '景点模板',
    1: '品牌模板', 
    2: '广告模板'
  }
  return types[type] || '未知类型'
}

// 步骤导航
function nextStep() {
  if (currentStep.value === 1 && selectedVideos.value.length === 0) {
    alert('请先选择活动素材')
    return
  }
  if (currentStep.value === 2 && !selectedTemplate.value) {
    alert('请选择视频模板')
    return
  }
  if (currentStep.value === 2 && audioSelection.value === 'manual' && !selectedAudio.value) {
    alert('请选择音频素材')
    return
  }
  if (currentStep.value === 3 && mergeStatus.value === 'processing') {
    alert('视频正在合成中，请稍候')
    return
  }
  
  currentStep.value++
  
  if (currentStep.value === 3) {
    // 使用带轮询的合成方法
    startMergeWithPolling()
  }
}

function prevStep() {
  if (currentStep.value > 1) {
    currentStep.value--
  }
}



// 4. 下载视频
function downloadVideo() {
  if (!generatedVideoUrl.value) return
  
  const link = document.createElement('a')
  link.href = generatedVideoUrl.value
  link.download = `generated-video-${Date.now()}.mp4`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

// 5. 复制视频链接
function copyVideoUrl() {
  if (!generatedVideoUrl.value) return
  
  navigator.clipboard.writeText(generatedVideoUrl.value).then(() => {
    alert('视频链接已复制到剪贴板')
  }).catch(() => {
    const textArea = document.createElement('textarea')
    textArea.value = generatedVideoUrl.value
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
    alert('视频链接已复制到剪贴板')
  })
}

// 6. 保存到个人中心
async function saveVideo() {
  if (!generatedVideoUrl.value) return alert('请先生成视频')
  
  try {
    const userStr = localStorage.getItem('user')
    if (!userStr) {
      alert('请先登录')
      return
    }
    
    const user = JSON.parse(userStr)
    const username = user.username || user.userName
    
    await videoService.saveVideo({
      url: generatedVideoUrl.value,
      title: `我的${selectedTemplate.value?.name || '合成'}视频`,
      username: username
    })
    
    alert('保存成功！')
  } catch (error) {
    console.error('保存视频失败:', error)
    alert('保存失败: ' + error.message)
  }
}

// 完成页面操作
function goToPersonalCenter() {
  // 跳转到视频管理页面，并默认显示合成视频标签页
  router.push({
    path: '/video-management',
    query: { tab: 'synthesized' }
  })
}

function createNewVideo() {
  // 重置所有状态
  currentStep.value = 1
  mediaList.value = []
  selectedTemplate.value = null
  selectedMergeMode.value = 0
  generatedVideoUrl.value = ''
  mergeStatus.value = 'idle'
  mergeProgress.value = 0
  mergeTaskId.value = null
  

  
  // 清除其他相关数据
  selectedVideos.value = []
  selectedAudio.value = null
  audioSelection.value = 'auto'
  audioMaterials.value = []
}

// 生命周期
onMounted(async () => {
  // 设置服务的token
  if (token) {
    videoService.setToken(token)
    templateService.setToken(token)
  }
  
  // 初始化默认时间线
  initDefaultTimeline()
  
  // 加载用户视频列表
  await fetchUserVideos()
  
  // 加载模板列表
  await loadTemplates()
})

// 监听音频选择变化
import { watch } from 'vue'
watch(audioSelection, (newValue) => {
  if (newValue === 'manual') {
    loadAudioMaterials()
  }
})

onUnmounted(() => {
  // 清理定时器
  if (progressTimer) clearInterval(progressTimer)
  if (statusCheckTimer) clearInterval(statusCheckTimer)
})



// 3. 发起合成
async function startMergeVideo() {
  if (!selectedVideos.value.length || !selectedTemplate.value) {
    alert('请先选择活动素材并选择模板')
    return
  }

  try {
    mergeStatus.value = 'processing'
    mergeProgress.value = 0
    mergeError.value = ''
    
    // 开始进度模拟
    startProgressSimulation()
    
    console.log('开始视频合成，参数:', {
      selectedVideos: selectedVideos.value,
      templateId: selectedTemplate.value.id,
      mergeMode: selectedMergeMode.value
    })
    
    // 调试：显示视频ID映射
    console.log('视频ID映射:', selectedVideos.value.map(video => ({
      dbId: video.id,
      videoId: video.videoId || video.video_id,
      title: video.title || video.videoName || video.video_name
    })))
    
    // 使用videoService的完整合成流程
    // 需要传递videoId而不是数据库ID
    const videosWithVideoId = selectedVideos.value.map(video => ({
      ...video,
      id: video.videoId || video.video_id // 使用videoId作为id
    }))
    
    // 根据音频选择模式传递音频参数
    const audioParam = audioSelection.value === 'manual' ? selectedAudio.value : null
    
    // 发起合成请求
    const result = await videoService.mergeVideo({
      mergeMode: selectedMergeMode.value,
      videoTemplateId: selectedTemplate.value.id,
      userVideoIdList: videosWithVideoId.map(video => video.id),
      userVideoVolumeList: videosWithVideoId.map(() => 1),
      selectedAudioId: audioParam ? audioParam.videoId : null
    })
    
    console.log('合成请求结果:', result)
    
    if (result.code === 1) {
      // 合成请求成功，开始轮询状态
      console.log('合成请求成功，开始轮询状态')
      pollMergeStatus() // 不传递mergeId，直接查询最新记录
    } else {
      mergeStatus.value = 'failed'
      mergeError.value = result.msg || '合成请求失败'
      console.error('合成请求失败:', result.msg)
    }
  } catch (error) {
    console.error('视频合成失败:', error)
    mergeStatus.value = 'failed'
    mergeError.value = error.message
  }
}

// 4. 轮询合成状态
async function pollMergeStatus(mergeId) {
  console.log('开始轮询合成状态，MergeId:', mergeId)
  
  const maxAttempts = 60 // 最多轮询60次（5分钟）
  let attempts = 0
  
  const pollInterval = setInterval(async () => {
    attempts++
    console.log(`第${attempts}次轮询合成状态`)
    
    try {
      // 查询最新的合成记录
      const latestResult = await videoService.getLatestMergeVideo()
      console.log('查询最新合成记录结果:', latestResult)
      
      if (latestResult.code === 1 && latestResult.data && latestResult.data.records && latestResult.data.records.length > 0) {
        const latestMerge = latestResult.data.records[0]
        console.log('最新合成记录:', latestMerge)
        
        // 检查合成状态
        if (latestMerge.mergeStatus === 1) {
          // 合成成功
          clearInterval(pollInterval)
          mergeStatus.value = 'success'
          mergeProgress.value = 100
          
          // 查找成功的视频信息
          if (latestMerge.mergeVideoInfoList && latestMerge.mergeVideoInfoList.length > 0) {
            const successVideo = latestMerge.mergeVideoInfoList.find(info => 
              info.mergeStatus === 1 && info.videoUrl
            )
            
            if (successVideo) {
              generatedVideoUrl.value = successVideo.videoUrl
              mergeTaskId.value = latestMerge.id
              
              console.log('视频合成成功:', {
                mergeId: latestMerge.id,
                videoUrl: successVideo.videoUrl,
                mergeName: latestMerge.mergeName
              })
            }
          }
          
          // 停止进度模拟
          if (progressTimer) {
            clearInterval(progressTimer)
            progressTimer = null
          }
        } else if (latestMerge.mergeStatus === 0) {
          // 合成进行中，更新进度
          updateMergeProgress(attempts, maxAttempts)
        } else {
          // 合成失败
          clearInterval(pollInterval)
          mergeStatus.value = 'failed'
          mergeError.value = '合成失败'
          console.error('视频合成失败')
        }
      } else {
        console.log('未找到合成记录，继续等待...')
        updateMergeProgress(attempts, maxAttempts)
      }
    } catch (error) {
      console.error(`第${attempts}次轮询失败:`, error)
      
      if (attempts >= maxAttempts) {
        clearInterval(pollInterval)
        mergeStatus.value = 'failed'
        mergeError.value = '轮询超时，请稍后查看结果'
        console.error('轮询超时')
      }
    }
  }, 5000) // 每5秒轮询一次
  
  // 保存定时器引用，以便清理
  statusCheckTimer = pollInterval
}

// 5. 获取合成结果
async function getMergeResult(mergeId) {
  if (!mergeId) {
    console.error('缺少合成ID，无法获取结果')
    return null
  }
  
  try {
    console.log('获取合成结果，MergeId:', mergeId)
    
    const result = await videoService.getMergeVideo(mergeId)
    console.log('合成结果:', result)
    
    if (result.success && result.data) {
      const mergeVideo = result.data
      
      // 检查是否有合成成功的视频信息
      if (mergeVideo.mergeVideoInfoList && mergeVideo.mergeVideoInfoList.length > 0) {
        const successVideo = mergeVideo.mergeVideoInfoList.find(info => 
          info.mergeStatus === 1 && info.videoUrl
        )
        
        if (successVideo) {
          return {
            success: true,
            videoUrl: successVideo.videoUrl,
            videoCover: successVideo.videoCover,
            mergeName: mergeVideo.mergeName,
            mergeId: mergeId
          }
        }
      }
    }
    
    return {
      success: false,
      message: '未找到合成成功的视频'
    }
  } catch (error) {
    console.error('获取合成结果失败:', error)
    return {
      success: false,
      message: error.message
    }
  }
}

// 6. 更新合成进度
function updateMergeProgress(currentAttempt, maxAttempts) {
  // 基于轮询次数计算进度，移除随机波动
  const progress = (currentAttempt / maxAttempts) * 90 // 最多90%，留10%给最终处理
  
  mergeProgress.value = Math.min(progress, 95) // 不超过95%
  
  console.log(`更新合成进度: ${mergeProgress.value.toFixed(1)}%`)
}

// 7. 检查合成状态
async function checkMergeStatus(mergeId) {
  if (!mergeId) return false
  
  try {
    const result = await videoService.getMergeVideo(mergeId)
    
    if (result.success && result.data) {
      const mergeVideo = result.data
      
      // 检查是否有合成成功的视频
      if (mergeVideo.mergeVideoInfoList && mergeVideo.mergeVideoInfoList.length > 0) {
        const hasSuccessVideo = mergeVideo.mergeVideoInfoList.some(info => 
          info.mergeStatus === 1
        )
        
        return hasSuccessVideo
      }
    }
    
    return false
  } catch (error) {
    console.error('检查合成状态失败:', error)
    return false
  }
}

// 8. 处理合成回调
function handleMergeCallback(callbackData) {
  console.log('收到合成回调:', callbackData)
  
  try {
    const { mergeId, status, videoUrl, error } = callbackData
    
    if (status === 'success' && videoUrl) {
      mergeStatus.value = 'success'
      mergeProgress.value = 100
      generatedVideoUrl.value = videoUrl
      mergeTaskId.value = mergeId
      
      // 停止进度模拟
      if (progressTimer) {
        clearInterval(progressTimer)
        progressTimer = null
      }
      
      console.log('通过回调收到合成成功:', {
        mergeId: mergeId,
        videoUrl: videoUrl
      })
    } else if (status === 'failed') {
      mergeStatus.value = 'failed'
      mergeError.value = error || '合成失败'
      console.error('通过回调收到合成失败:', error)
    }
  } catch (error) {
    console.error('处理合成回调失败:', error)
  }
}

// 9. 重新发起合成（带轮询）
async function startMergeWithPolling() {
  if (!selectedVideos.value.length || !selectedTemplate.value) {
    alert('请先选择活动素材并选择模板')
    return
  }

  try {
    mergeStatus.value = 'processing'
    mergeProgress.value = 0
    mergeError.value = ''
    
    // 开始进度模拟
    startProgressSimulation()
    
    console.log('开始视频合成（带轮询），参数:', {
      selectedVideos: selectedVideos.value,
      templateId: selectedTemplate.value.id,
      mergeMode: selectedMergeMode.value
    })
    
    // 使用videoService的完整合成流程
    const videosWithVideoId = selectedVideos.value.map(video => ({
      ...video,
      id: video.videoId || video.video_id
    }))
    
    const audioParam = audioSelection.value === 'manual' ? selectedAudio.value : null
    
    // 发起合成请求
    const result = await videoService.mergeVideo({
      mergeMode: selectedMergeMode.value,
      videoTemplateId: selectedTemplate.value.id,
      userVideoIdList: videosWithVideoId.map(video => video.id),
      userVideoVolumeList: videosWithVideoId.map(() => 1),
      selectedAudioId: audioParam ? audioParam.videoId : null
    })
    
    console.log('合成请求结果:', result)
    
    if (result.code === 1) {
      // 合成请求成功，开始轮询状态
      console.log('合成请求成功，开始轮询状态')
      pollMergeStatus() // 不传递mergeId，直接查询最新记录
    } else {
      mergeStatus.value = 'failed'
      mergeError.value = result.msg || '合成请求失败'
      console.error('合成请求失败:', result.msg)
    }
  } catch (error) {
    console.error('视频合成失败:', error)
    mergeStatus.value = 'failed'
    mergeError.value = error.message
  }
}

// 进度模拟
function startProgressSimulation() {
  progressTimer = setInterval(() => {
    if (mergeProgress.value < 90) {
      mergeProgress.value += Math.random() * 5
    }
  }, 1000)
}

// 状态文本
function getStatusText() {
  const statusMap = {
    idle: '准备合成',
    processing: '正在合成',
    success: '合成完成',
    failed: '合成失败'
  }
  return statusMap[mergeStatus.value] || '未知状态'
}

function getStatusDescription() {
  const descMap = {
    idle: '请点击开始合成按钮',
    processing: '正在处理您的视频素材，请稍候...',
    success: '视频合成成功！您可以下载或保存视频',
    failed: '视频合成失败，请重试'
  }
  return descMap[mergeStatus.value] || ''
}

// 重试合成
function retryMerge() {
  mergeError.value = ''
  mergeStatus.value = 'idle'
  mergeProgress.value = 0
  startMergeVideo()
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;700&display=swap');

.video-create-page {
  font-family: 'Noto Sans SC', sans-serif;
  background: url('https://images.unsplash.com/photo-1506905925346-21bda4d32df4?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=2070&q=80') no-repeat center center fixed;
  background-size: cover;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
}

.video-create-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  z-index: 1;
}

.container {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  width: 100%;
  max-width: 1000px;
  display: flex;
  min-height: 700px;
  max-height: 90vh;
  position: relative;
  z-index: 2;
}

.form-section {
  flex: 1;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  overflow-y: auto;
  max-height: 90vh;
}

.image-section {
  flex: 1;
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.image-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.9) 0%, rgba(69, 160, 73, 0.9) 100%);
}

.image-content {
  text-align: center;
  color: white;
  z-index: 1;
  position: relative;
}

.image-content i {
  font-size: 80px;
  margin-bottom: 20px;
  opacity: 0.9;
}

.image-content h2 {
  font-size: 28px;
  margin-bottom: 15px;
  font-weight: 600;
}

.image-content p {
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.6;
  margin-bottom: 30px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  opacity: 0.9;
}

.feature-item i {
  font-size: 18px;
  width: 20px;
}

.logo {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: #4CAF50;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 12px;
}

.logo-text {
  font-size: 24px;
  font-weight: 700;
  color: #4CAF50;
}

.form-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
}

.form-subtitle {
  color: #666;
  margin-bottom: 30px;
}

.section {
  margin-bottom: 25px;
  padding: 20px;
  border: 2px solid #e1e5e9;
  border-radius: 15px;
  background: #f8f9fa;
  transition: all 0.3s ease;
  position: relative;
  overflow: visible;
  scroll-margin-top: 20px;
}

.section:first-of-type {
  margin-top: 0;
}

.section:hover {
  border-color: #4CAF50;
  background: white;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.1);
}

.section h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.section h3 i {
  color: #4CAF50;
  font-size: 20px;
}

.btn-primary {
  background: #4CAF50 !important;
  color: white !important;
  border: none !important;
  padding: 12px 24px !important;
  border-radius: 10px !important;
  cursor: pointer !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  transition: all 0.3s ease !important;
  margin-right: 10px !important;
  display: inline-flex !important;
  align-items: center !important;
  gap: 8px !important;
  position: relative !important;
  z-index: 10 !important;
  visibility: visible !important;
  opacity: 1 !important;
  min-height: 44px !important;
}

.btn-primary:hover {
  background: #45a049 !important;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(76, 175, 80, 0.3);
}

.btn-primary:disabled {
  background: #94a3b8 !important;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.btn-secondary {
  background: #64748b;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-secondary:hover {
  background: #475569;
  transform: translateY(-2px);
}

/* 步骤指示器 */
.step-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1rem;
  padding: 0 1rem;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e2e8f0;
  color: #64748b;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-bottom: 0.5rem;
  transition: all 0.3s ease;
}

.step.active .step-number {
  background: #3b82f6;
  color: white;
}

.step.completed .step-number {
  background: #10b981;
  color: white;
}

.step-text {
  font-size: 0.875rem;
  color: #64748b;
  font-weight: 500;
}

.step.active .step-text {
  color: #3b82f6;
}

.step.completed .step-text {
  color: #10b981;
}

.step-line {
  width: 60px;
  height: 2px;
  background: #e2e8f0;
  margin: 0 1rem;
  margin-top: -1rem;
}

.step-content {
  min-height: 400px;
}

.section-title {
  font-size: 1.25rem;
  font-weight: bold;
  color: #2c3e50;
  margin: 2rem 0 1.5rem 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

/* 上传区域 */
.upload-area {
  border: 2px dashed #cbd5e1;
  border-radius: 15px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
}

.upload-area:hover {
  border-color: #4CAF50;
  background: #f8f9fa;
}

.upload-area.dragover {
  border-color: #4CAF50;
  background: #ecfdf5;
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 15px;
  color: #4CAF50;
}

.upload-text {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
}

.upload-hint {
  color: #666;
  font-size: 14px;
}

.upload-area {
  border: 2px dashed #cbd5e1;
  border-radius: 12px;
  padding: 3rem 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f8fafc;
}

.upload-area:hover {
  border-color: #3b82f6;
  background: #eff6ff;
}

.upload-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.upload-hint {
  color: #64748b;
  font-size: 0.875rem;
  margin-top: 0.5rem;
}

/* 用户视频列表 */
.selection-info {
  font-size: 0.875rem;
  color: #64748b;
  font-weight: normal;
  margin-bottom: 1rem;
}

.videos-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.video-card {
  background: white;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border: 2px solid #e1e5e9;
}

.video-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  border-color: #4CAF50;
}

.video-card.selected {
  border-color: #4CAF50;
  background: #ecfdf5;
}

.video-thumbnail {
  position: relative;
  width: 100%;
  height: 160px;
  overflow: hidden;
}

.video-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-thumbnail video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-play-btn {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 48px;
  height: 48px;
  background: rgba(76, 175, 80, 0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.video-play-btn:hover {
  background: rgba(76, 175, 80, 1);
  transform: translate(-50%, -50%) scale(1.1);
}

.video-info {
  padding: 15px;
}

.video-title {
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  font-size: 16px;
}

.video-meta {
  color: #666;
  font-size: 14px;
  margin-bottom: 12px;
}

.video-meta p {
  margin: 3px 0;
}

.video-actions {
  display: flex;
  gap: 8px;
}

.btn-small {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.btn-play {
  background: #4CAF50;
  color: white;
}

.btn-play:hover {
  background: #45a049;
  transform: translateY(-1px);
}

.no-videos {
  text-align: center;
  padding: 40px 20px;
  color: #666;
}

.no-videos i {
  font-size: 48px;
  color: #4CAF50;
  margin-bottom: 15px;
}

.no-videos p {
  font-size: 16px;
  margin-bottom: 5px;
}

.no-videos .text-sm {
  font-size: 14px;
}

/* 选择操作按钮 */
.selection-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 1.5rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 8px;
}

/* 音频选择样式 */
.audio-section {
  margin-bottom: 1rem;
}

.audio-section h4 {
  margin-bottom: 1rem;
  color: #333;
  font-size: 16px;
  font-weight: 600;
}

.audio-options {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.audio-option {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  padding: 0.5rem 1rem;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: white;
  transition: all 0.3s ease;
}

.audio-option:hover {
  border-color: #4CAF50;
  background: #ecfdf5;
}

.audio-option input[type="radio"] {
  margin: 0;
}

.audio-list {
  margin-top: 1rem;
}

.audio-loading {
  text-align: center;
  padding: 2rem;
  color: #64748b;
}

.audio-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 1rem;
}

.audio-item {
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.audio-item:hover {
  border-color: #4CAF50;
  transform: translateY(-2px);
}

.audio-item.selected {
  border-color: #4CAF50;
  background: #ecfdf5;
}

.audio-preview {
  text-align: center;
  margin-bottom: 0.75rem;
}

.audio-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.audio-player {
  width: 100%;
  height: 40px;
}

.audio-info {
  text-align: center;
}

.audio-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 0.25rem;
  font-size: 0.875rem;
}

.audio-duration {
  color: #64748b;
  font-size: 0.75rem;
}

.no-audio {
  text-align: center;
  padding: 2rem;
  color: #64748b;
}

/* 预览弹窗样式 */
.preview-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.preview-modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
}

.preview-modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e2e8f0;
}

.preview-modal-header h3 {
  margin: 0;
  color: #1f2937;
}

.preview-modal-body {
  padding: 1.5rem;
}

.single-video-preview {
  text-align: center;
}

.preview-video {
  width: 100%;
  max-width: 600px;
  border-radius: 8px;
  margin-bottom: 1rem;
}

.video-details {
  text-align: left;
  margin-top: 1rem;
}

.video-details h4 {
  margin: 0 0 0.5rem 0;
  color: #1f2937;
}

.video-details p {
  margin: 0;
  color: #64748b;
  font-size: 0.875rem;
}

.multi-video-preview {
  max-height: 60vh;
  overflow-y: auto;
}

.preview-video-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.preview-video-item {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  background: #f8fafc;
}

.preview-video-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.video-index {
  background: #3b82f6;
  color: white;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: bold;
}

.preview-video-item .video-name {
  font-weight: 600;
  color: #1f2937;
}

.upload-progress {
  margin-top: 1rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6);
  transition: width 0.3s ease;
}

/* 素材列表 */
.media-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.media-box {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1rem;
  position: relative;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.media-box:hover {
  border-color: #3b82f6;
  transform: translateY(-2px);
}

.media-preview {
  width: 100%;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 0.5rem;
}

.media-preview img,
.media-preview video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.media-info {
  text-align: center;
}

.media-name {
  font-weight: 500;
  color: #2c3e50;
  margin-bottom: 0.25rem;
  font-size: 0.875rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.media-type {
  color: #64748b;
  font-size: 0.75rem;
}

.remove-btn {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #ef4444;
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  font-weight: bold;
}

/* 模板选择 */
.template-section {
  margin-bottom: 2rem;
}

.template-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
}

.template-card {
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.template-card:hover {
  border-color: #3b82f6;
  transform: translateY(-2px);
}

.template-card {
  position: relative;
}

.template-card-actions {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  z-index: 10;
}

.delete-template-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(239, 68, 68, 0.9);
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  transition: all 0.3s ease;
  opacity: 0;
  transform: scale(0.8);
}

.template-card:hover .delete-template-btn {
  opacity: 1;
  transform: scale(1);
}

.delete-template-btn:hover {
  background: #ef4444;
  transform: scale(1.1);
}

.template-card.selected {
  border-color: #3b82f6;
  background: #eff6ff;
}

.template-preview {
  width: 100%;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 1rem;
}

.template-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.template-info h4 {
  margin: 0 0 0.5rem 0;
  color: #2c3e50;
}

.template-info p {
  color: #64748b;
  font-size: 0.875rem;
  margin-bottom: 0.5rem;
}

.template-type {
  background: #f1f5f9;
  color: #475569;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
}

/* 合成模式 */
.merge-mode-section {
  margin-bottom: 2rem;
}

.mode-options {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.mode-option {
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.mode-option:hover {
  border-color: #3b82f6;
}

.mode-option.selected {
  border-color: #3b82f6;
  background: #eff6ff;
}

.mode-option input[type="radio"] {
  display: none;
}

.mode-content h4 {
  margin: 0 0 0.25rem 0;
  color: #2c3e50;
  font-size: 1rem;
}

.mode-content p {
  margin: 0;
  color: #64748b;
  font-size: 0.875rem;
}

/* 合成状态 */
.merge-status {
  margin-bottom: 2rem;
}

.status-card {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 2rem;
  border-radius: 12px;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
}

.status-card.processing {
  background: #fef3c7;
  border-color: #f59e0b;
}

.status-card.success {
  background: #ecfdf5;
  border-color: #10b981;
}

.status-card.failed {
  background: #fef2f2;
  border-color: #ef4444;
}

.status-icon {
  font-size: 3rem;
}

.status-info h3 {
  margin: 0 0 0.5rem 0;
  color: #2c3e50;
}

.status-info p {
  margin: 0 0 1rem 0;
  color: #64748b;
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

/* 合成结果 */
.merge-result {
  text-align: center;
  margin-bottom: 2rem;
}

.merge-result h3 {
  color: #10b981;
  margin-bottom: 1.5rem;
}

.video-player {
  margin-bottom: 1.5rem;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
}

.video-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.action-btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.download-btn {
  background: #10b981;
  color: white;
}

.download-btn:hover {
  background: #059669;
}

.copy-btn {
  background: #3b82f6;
  color: white;
}

.copy-btn:hover {
  background: #2563eb;
}

.save-btn {
  background: #8b5cf6;
  color: white;
}

.save-btn:hover {
  background: #7c3aed;
}

/* 步骤操作 */
.step-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #e2e8f0;
}

/* 错误消息样式 */
.error-message {
  margin-top: 1rem;
  padding: 1rem;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
}

.error-text {
  color: #dc2626;
  margin: 0 0 0.5rem 0;
  font-size: 0.875rem;
}

.retry-btn {
  background: #dc2626;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
}

.retry-btn:hover {
  background: #b91c1c;
}

/* 合成模式选择样式 */
.merge-mode-section {
  margin-bottom: 2rem;
}

.mode-options {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
}

.mode-option {
  display: flex;
  align-items: center;
  padding: 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
}

.mode-option:hover {
  border-color: #3b82f6;
  background: #eff6ff;
}

.mode-option.selected {
  border-color: #3b82f6;
  background: #eff6ff;
}

.mode-option input[type="radio"] {
  margin-right: 0.75rem;
  transform: scale(1.2);
}

.mode-content h4 {
  margin: 0 0 0.25rem 0;
  color: #1f2937;
  font-size: 1rem;
}

.mode-content p {
  margin: 0;
  color: #6b7280;
  font-size: 0.875rem;
}

/* 完成页面 */
.completion-section {
  text-align: center;
  padding: 3rem 0;
}

.success-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.completion-actions {
  margin-top: 2rem;
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.primary-btn {
  background: #3b82f6;
  color: white;
}

.primary-btn:hover {
  background: #2563eb;
}

.secondary-btn {
  background: #f1f5f9;
  color: #475569;
}

.secondary-btn:hover {
  background: #e2e8f0;
}

/* 模板操作按钮 */
.template-actions {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
  justify-content: flex-end;
}

/* 模板卡片增强 */
.template-card {
  position: relative;
  overflow: hidden;
}

.template-direction {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 {
  margin: 0;
  color: #1f2937;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #6b7280;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #374151;
}

.modal-body {
  padding: 1.5rem;
}

.form-section {
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 1px solid #e2e8f0;
}

.form-section h4 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #374151;
  margin-bottom: 1.5rem;
}

.form-row {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.form-group {
  flex: 1;
  margin-bottom: 0;
}

/* 时间线配置样式 */
.timeline-config {
  background: #f8fafc;
  border-radius: 8px;
  padding: 1rem;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #e2e8f0;
}

.timeline-header span {
  font-weight: 600;
  color: #374151;
}

.add-btn {
  background: #10b981;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  transition: all 0.3s ease;
}

.add-btn:hover {
  background: #059669;
}

.timeline-items {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.timeline-item {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
}

.timeline-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #f1f5f9;
}

.timeline-item-header span {
  font-weight: 600;
  color: #374151;
}

.remove-btn {
  background: #ef4444;
  color: white;
  border: none;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.75rem;
  transition: all 0.3s ease;
}

.remove-btn:hover {
  background: #dc2626;
}

.timeline-item-content {
  background: #f8fafc;
  border-radius: 6px;
  padding: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #374151;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 0.875rem;
  transition: border-color 0.3s ease;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
}

.cancel-btn,
.submit-btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
}

.cancel-btn {
  background: #f3f4f6;
  color: #374151;
}

.cancel-btn:hover {
  background: #e5e7eb;
}

.submit-btn {
  background: #10b981;
  color: white;
}

.submit-btn:hover {
  background: #059669;
}

/* 配置步骤样式 */
.section-description {
  color: #6b7280;
  margin-bottom: 2rem;
  text-align: center;
}

.config-steps {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.config-step {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.5rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  background: white;
  transition: all 0.3s ease;
}

.config-step.completed {
  border-color: #10b981;
  background: #f0fdf4;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e5e7eb;
  color: #6b7280;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 1.125rem;
  flex-shrink: 0;
}

.config-step.completed .step-number {
  background: #10b981;
  color: white;
}

.step-content {
  flex: 1;
}

.step-content h4 {
  margin: 0 0 0.5rem 0;
  color: #1f2937;
  font-size: 1.125rem;
  font-weight: 600;
}

.step-content p {
  margin: 0 0 1rem 0;
  color: #6b7280;
  font-size: 0.875rem;
}

.btn-step {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  color: #374151;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-step:hover {
  border-color: #10b981;
  color: #10b981;
  transform: translateY(-1px);
}

.btn-step.completed {
  border-color: #10b981;
  background: #10b981;
  color: white;
}

.btn-step.completed:hover {
  background: #059669;
  border-color: #059669;
}

/* 弹窗样式增强 */
.large-modal {
  max-width: 800px;
  max-height: 90vh;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
  padding-top: 1.5rem;
  border-top: 1px solid #e5e7eb;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    flex-direction: column;
    max-width: 500px;
    max-height: 95vh;
  }
  
  .image-section {
    display: none;
  }
  
  .form-section {
    padding: 30px 20px;
    max-height: 95vh;
  }
  
  .videos-grid {
    grid-template-columns: 1fr;
  }
  
  .config-steps {
    gap: 1rem;
  }
  
  .config-step {
    padding: 1rem;
  }
  
  .step-number {
    width: 32px;
    height: 32px;
    font-size: 1rem;
  }
  
  .step-content h4 {
    font-size: 1rem;
  }
  
  .btn-step {
    padding: 0.5rem 1rem;
    font-size: 0.8rem;
  }
}

.ice-input-section {
  margin-bottom: 2rem;
}

.ice-input-group {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-top: 1rem;
}

.ice-input-group label {
  font-weight: 600;
  color: #374151;
  min-width: 120px;
}

.ice-input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 0.875rem;
  transition: border-color 0.2s;
}

.ice-input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.get-video-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all 0.3s ease;
}

.get-video-btn:hover {
  background: #2563eb;
  transform: translateY(-1px);
}

.ice-status-display {
  margin-top: 1.5rem;
}

.ice-loading,
.ice-success,
.ice-error {
  text-align: center;
  padding: 1.5rem;
  border-radius: 8px;
  margin-top: 1rem;
}

.ice-loading {
  background: #fef3c7;
  border: 1px solid #f59e0b;
  color: #92400e;
}

.ice-success {
  background: #ecfdf5;
  border: 1px solid #10b981;
  color: #065f46;
}

.ice-error {
  background: #fef2f2;
  border: 1px solid #ef4444;
  color: #991b1b;
}

.ice-video-url {
  margin: 1rem 0;
  padding: 0.75rem;
  background: #f3f4f6;
  border-radius: 6px;
  word-break: break-all;
}

.ice-url-link {
  color: #3b82f6;
  text-decoration: none;
  word-break: break-all;
}

.ice-url-link:hover {
  text-decoration: underline;
}

.ice-video-player {
  margin: 1rem 0;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.ice-video-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
  margin-top: 1rem;
}

.retry-btn {
  background: #ef4444;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s;
}

.retry-btn:hover {
  background: #dc2626;
}
</style>
