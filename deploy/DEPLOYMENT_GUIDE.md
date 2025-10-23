# 部署指南

## 问题解决步骤

### 1. 重新构建前端
```bash
cd web-user
npm run build
```

### 2. 重新构建后端
```bash
cd server
mvn clean package
```

### 3. 在服务器上设置目录
```bash
# 运行设置脚本
chmod +x deploy/setup-uploads-dir.sh
./deploy/setup-uploads-dir.sh
```

### 4. 重启Nginx
```bash
sudo systemctl reload nginx
# 或者
sudo nginx -s reload
```

### 5. 重启后端服务
```bash
# 停止旧服务
sudo systemctl stop web01

# 启动新服务
sudo systemctl start web01

# 检查状态
sudo systemctl status web01
```

## 文件路径说明

### 前端文件
- 构建后的前端文件在 `web-user/dist/` 目录
- 需要复制到服务器的 `/var/dist/` 目录

### 后端文件
- JAR文件在 `server/target/web-server-1.0.0.jar`
- 需要复制到服务器的 `/opt/web01/` 目录

### 上传文件路径
- 生产环境：`/opt/web01/uploads/`
- 开发环境：`D:/Planning/Summer_Intern/web01/server/uploads/`

## 配置文件

### 后端配置
- 开发环境：`application.yml`
- 生产环境：`application-prod.yml`

### Nginx配置
- 文件：`deploy/nginx-web01.conf`
- 需要复制到：`/etc/nginx/sites-available/`

## 常见问题

### 1. 404错误 - KML文件无法访问
**原因**：Nginx配置的uploads路径不正确
**解决**：确保Nginx配置中的路径与后端配置一致

### 2. 登录失败 - 网络错误
**原因**：前端API地址配置错误
**解决**：修改 `env.js` 配置，生产环境使用相对路径

### 3. 权限问题
**原因**：uploads目录权限不正确
**解决**：运行 `setup-uploads-dir.sh` 脚本

## 验证步骤

1. 检查Nginx状态：`sudo systemctl status nginx`
2. 检查后端服务：`sudo systemctl status web01`
3. 检查目录权限：`ls -la /opt/web01/uploads/`
4. 测试API：`curl http://localhost:8080/api/auth/test`
5. 测试文件访问：`curl http://8.148.213.205/uploads/`
