# 文件上传大小限制修复

## 问题描述
上传视频到阿里云时出现413错误：
```
POST http://8.148.213.205/api/aliyun-video/upload-vod 413 (Request Entity Too Large)
```

## 问题原因
Nginx配置中，`client_max_body_size` 只在 `/uploads/` 路径下设置，但视频上传请求发送到 `/api/aliyun-video/upload-vod` 路径，该路径没有文件大小限制。

## 修复内容

### 1. 修复Nginx配置
为API路径添加文件上传大小限制：

**修改前：**
```nginx
location /api/ {
    proxy_pass http://localhost:8080;
    # 没有设置 client_max_body_size
}
```

**修改后：**
```nginx
location /api/ {
    proxy_pass http://localhost:8080;
    # 文件上传大小限制
    client_max_body_size 500M;
}
```

### 2. 更新后端配置
将Spring Boot的文件上传限制从200MB增加到500MB：

**修改前：**
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 200MB
      max-request-size: 200MB
```

**修改后：**
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 500MB
      max-request-size: 500MB
```

## 部署步骤

### 1. 重新构建后端
```bash
cd server
mvn clean package
```

### 2. 重启Nginx
```bash
sudo nginx -s reload
```

### 3. 重启后端服务
```bash
sudo systemctl restart web01
```

## 文件大小限制说明

### Nginx限制
- `/uploads/` 路径：200MB
- `/api/` 路径：500MB
- `/common/` 路径：500MB

### Spring Boot限制
- 单文件最大：500MB
- 请求总大小：500MB

## 验证方法

1. **测试小文件上传：**
```bash
curl -X POST http://8.148.213.205/api/upload/image \
  -F "file=@small_image.jpg" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

2. **测试大文件上传：**
```bash
curl -X POST http://8.148.213.205/api/aliyun-video/upload-vod \
  -F "file=@large_video.mp4" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

3. **检查Nginx配置：**
```bash
sudo nginx -t
```

## 注意事项

1. 确保Nginx配置语法正确
2. 重启Nginx后检查服务状态
3. 大文件上传可能需要较长时间
4. 建议在生产环境中监控磁盘空间使用情况

## 常见问题

### Q: 为什么需要同时修改Nginx和Spring Boot的配置？
A: Nginx是第一道防线，如果Nginx拒绝了大文件，请求就不会到达Spring Boot。Spring Boot的配置是第二道防线，确保应用层也能处理大文件。

### Q: 500MB的限制是否足够？
A: 对于大多数视频文件来说应该足够了。如果需要更大的限制，可以继续增加，但要注意服务器存储空间和网络带宽。
