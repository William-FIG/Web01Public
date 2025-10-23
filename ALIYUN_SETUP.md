# 阿里云VOD和ICE配置指南

## 概述

本项目使用阿里云VOD（视频点播）和ICE（智能媒体服务）进行视频合成。要使用真实的阿里云服务，需要完成以下配置。

## 1. 阿里云账号准备

### 1.1 创建阿里云账号
- 访问 [阿里云官网](https://www.aliyun.com/)
- 注册并登录阿里云账号

### 1.2 开通VOD服务
- 进入 [阿里云VOD控制台](https://vod.console.aliyun.com/)
- 开通VOD服务
- 获取AppId（在控制台可以看到）

### 1.3 开通ICE服务
- 进入 [阿里云ICE控制台](https://ice.console.aliyun.com/)
- 开通智能媒体服务

### 1.4 创建AccessKey
- 进入 [RAM访问控制](https://ram.console.aliyun.com/)
- 创建RAM用户或使用主账号的AccessKey
- 获取AccessKeyId和AccessKeySecret

## 2. 环境变量配置

在项目根目录创建 `.env` 文件（或设置系统环境变量）：

```bash
# 阿里云AccessKey
ALIYUN_ACCESS_KEY_ID=your_access_key_id
ALIYUN_ACCESS_KEY_SECRET=your_access_key_secret

# VOD AppId
ALIYUN_VOD_APP_ID=your_vod_app_id

# 回调URL（生产环境需要公网可访问的URL）
ALIYUN_CALLBACK_BASE_URL=https://your-domain.com
```

## 3. 配置文件说明

### 3.1 application.yml 配置

```yaml
aliyun:
  # 阿里云AccessKey配置
  accessKeyId: ${ALIYUN_ACCESS_KEY_ID:your_access_key_id}
  accessKeySecret: ${ALIYUN_ACCESS_KEY_SECRET:your_access_key_secret}
  
  # VOD配置
  vod:
    regionId: cn-shanghai
    endpoint: vod.cn-shanghai.aliyuncs.com
    appId: ${ALIYUN_VOD_APP_ID:your_vod_app_id}
    
  # ICE智能媒体服务配置
  ice:
    regionId: cn-shanghai
    endpoint: ice.cn-shanghai.aliyuncs.com
    
  # 回调URL配置
  callback:
    baseUrl: ${ALIYUN_CALLBACK_BASE_URL:http://localhost:8080}
    vodCallbackUrl: ${ALIYUN_CALLBACK_BASE_URL:http://localhost:8080}/common/video/callback/videoCallback
    iceCallbackUrl: ${ALIYUN_CALLBACK_BASE_URL:http://localhost:8080}/common/video/callback/iceVideoCallback
```

## 4. 回调URL配置

### 4.1 本地开发
- 使用 `http://localhost:8080` 进行本地测试
- 注意：本地环境无法接收阿里云回调，需要使用模拟模式

### 4.2 生产环境
- 需要公网可访问的URL
- 配置HTTPS（推荐）
- 示例：`https://your-domain.com`

## 5. 权限配置

### 5.1 VOD权限
确保AccessKey具有以下VOD权限：
- `vod:CreateUploadVideo`
- `vod:GetVideoInfo`
- `vod:GetMezzanineInfo`
- `vod:DeleteVideo`

### 5.2 ICE权限
确保AccessKey具有以下ICE权限：
- `ice:SubmitMediaProducingJob`
- `ice:GetMediaInfo`
- `ice:DeleteMediaInfos`

## 6. 测试配置

### 6.1 验证AccessKey
```bash
# 测试AccessKey是否有效
curl -H "Authorization: Bearer your_access_key_id" \
     https://vod.cn-shanghai.aliyuncs.com/
```

### 6.2 验证回调URL
```bash
# 测试回调URL是否可访问
curl http://localhost:8080/common/video/callback/videoCallback
```

## 7. 开发模式 vs 生产模式

### 7.1 开发模式（当前）
- 使用模拟回调处理
- 不需要真实的阿里云配置
- 适合本地开发和测试

### 7.2 生产模式
- 需要完整的阿里云配置
- 使用真实的回调处理
- 需要公网可访问的回调URL

## 8. 常见问题

### 8.1 AccessKey无效
- 检查AccessKeyId和AccessKeySecret是否正确
- 确认AccessKey是否已激活
- 检查AccessKey权限是否足够

### 8.2 回调失败
- 检查回调URL是否可访问
- 确认网络连接正常
- 检查防火墙设置

### 8.3 视频合成失败
- 检查ICE服务是否正常
- 确认视频文件格式支持
- 检查合成参数是否正确

## 9. 官方文档

- [阿里云VOD文档](https://help.aliyun.com/product/29932.html)
- [阿里云ICE文档](https://help.aliyun.com/product/154003.html)
- [阿里云SDK文档](https://help.aliyun.com/document_detail/53090.html)

## 10. 联系支持

如果遇到问题，可以：
- 查看阿里云控制台日志
- 联系阿里云技术支持
- 查看项目日志文件 