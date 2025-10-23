# 环境配置说明

## 敏感数据已清理

本项目已清理所有敏感数据，包括：
- 数据库密码
- 阿里云AccessKey
- OSS配置信息
- 微信小程序配置

## 环境变量配置

在生产环境中，请设置以下环境变量：

### 数据库配置
```bash
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

### 阿里云配置
```bash
export ALIYUN_ACCESS_KEY_ID=your_access_key_id
export ALIYUN_ACCESS_KEY_SECRET=your_access_key_secret
export ALIYUN_VOD_APP_ID=your_vod_app_id
export ALIYUN_CALLBACK_BASE_URL=http://your-domain.com
```

### OSS配置
```bash
export OSS_BUCKET_NAME=your_bucket_name
export OSS_BUCKET_URL=https://your-bucket.oss-cn-shanghai.aliyuncs.com
export OSS_BUCKET_URL_INTERNAL=https://your-bucket.oss-cn-shanghai-internal.aliyuncs.com
export OSS_ENDPOINT=https://oss-cn-shanghai.aliyuncs.com
export OSS_ENDPOINT_INTERNAL=https://oss-cn-shanghai-internal.aliyuncs.com
export OSS_ACCESS_KEY_ID=your_oss_access_key_id
export OSS_ACCESS_KEY_SECRET=your_oss_access_key_secret
```

### STS配置
```bash
export STS_ENDPOINT=sts.cn-shanghai.aliyuncs.com
export STS_ROLE_ARN=acs:ram::your_account_id:role/your_role_name
export STS_ROLE_SESSION_NAME=developer
```

### 微信小程序配置
```bash
export WECHAT_APP_ID=your_wechat_app_id
export WECHAT_SECRET=your_wechat_secret
```

## 部署说明

1. 复制 `application-prod.yml` 到生产环境
2. 设置相应的环境变量
3. 确保数据库连接信息正确
4. 配置阿里云相关服务

## 安全建议

- 不要在代码中硬编码敏感信息
- 使用环境变量或密钥管理服务
- 定期轮换AccessKey和密码
- 限制AccessKey的权限范围
