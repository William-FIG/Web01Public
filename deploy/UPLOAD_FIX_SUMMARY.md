# 文件上传413错误修复总结

## 问题描述
用户在上传视频文件时遇到413错误（Request Entity Too Large），错误日志显示：
```
client intended to send too large body: 22752273 bytes
client intended to send too large body: 66534591 bytes
```

## 根本原因分析
1. **Nginx代理缓冲问题**：默认的代理缓冲设置导致大文件上传失败
2. **超时时间不足**：上传大文件需要更长的超时时间
3. **临时目录配置**：缺少专门的临时目录配置

## 修复方案

### 1. Nginx配置优化
主要修改了 `/etc/nginx/conf.d/my.conf`：

#### 全局设置
```nginx
# 全局文件上传限制
client_max_body_size 2G;
client_body_timeout 600s;
client_header_timeout 600s;

# 指定临时目录
client_body_temp_path /opt/web01/nginx_temp;
client_body_buffer_size 16k;
```

#### API代理优化
```nginx
location /api/ {
    proxy_pass http://localhost:8080;
    
    # 增加超时时间
    proxy_connect_timeout 600s;
    proxy_read_timeout 600s;
    proxy_send_timeout 600s;
    
    # 文件上传大小限制
    client_max_body_size 2G;
    
    # 禁用代理缓冲 - 关键优化
    proxy_request_buffering off;
    proxy_buffering off;
    
    # 客户端请求缓冲设置
    client_body_buffer_size 16k;
    client_body_timeout 600s;
}
```

### 2. 目录结构优化
创建了专门的临时目录：
- `/opt/web01/nginx_temp` - Nginx临时目录
- `/opt/web01/tmp` - Spring Boot临时目录
- `/opt/web01/logs` - 应用日志目录

### 3. 权限设置
```bash
chmod 755 /opt/web01/nginx_temp
chmod 777 /opt/web01/tmp
chmod -R 755 /opt/web01/uploads
```

## 关键优化点

### 1. 禁用代理缓冲
```nginx
proxy_request_buffering off;
proxy_buffering off;
```
这是解决413错误的关键配置，允许大文件直接流式传输到后端。

### 2. 增加超时时间
```nginx
proxy_connect_timeout 600s;
proxy_read_timeout 600s;
proxy_send_timeout 600s;
client_body_timeout 600s;
```

### 3. 指定临时目录
```nginx
client_body_temp_path /opt/web01/nginx_temp;
```

## 部署步骤

### 方法1：使用部署脚本
```bash
chmod +x /opt/web01/deploy/deploy-upload-fix.sh
/opt/web01/deploy/deploy-upload-fix.sh
```

### 方法2：手动部署
1. 备份当前配置
2. 复制新的Nginx配置
3. 创建必要目录
4. 测试配置
5. 重启服务

## 验证方法

### 1. 检查配置
```bash
nginx -t
```

### 2. 检查服务状态
```bash
systemctl status nginx
ps aux | grep web-server
```

### 3. 测试上传
```bash
curl -X POST http://localhost:8080/api/aliyun-video/upload-vod \
  -H "Content-Type: multipart/form-data" \
  -F "file=@/dev/null" \
  -w "HTTP状态码: %{http_code}\n"
```

## 注意事项

1. **磁盘空间**：确保有足够的磁盘空间存储上传文件
2. **内存使用**：禁用缓冲后，内存使用可能增加
3. **网络稳定性**：大文件上传需要稳定的网络连接
4. **监控日志**：定期检查Nginx和应用日志

## 故障排除

如果仍有问题，请检查：
1. Nginx错误日志：`tail -f /var/log/nginx/error.log`
2. 应用日志：`tail -f /opt/web01/logs/app.log`
3. 磁盘空间：`df -h`
4. 服务状态：`systemctl status nginx`

## 相关文件
- `deploy/nginx-web01.conf` - 优化的Nginx配置
- `deploy/deploy-upload-fix.sh` - 部署脚本
- `deploy/fix-upload-limits.sh` - 修复脚本
- `server/src/main/resources/application-prod.yml` - Spring Boot配置
