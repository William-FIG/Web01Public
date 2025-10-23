# 阿里云服务器部署指南

## 1. 服务器环境准备

### 1.1 系统要求
- 操作系统：CentOS 7+ 或 Ubuntu 18.04+
- 内存：至少 2GB
- 存储：至少 20GB
- 网络：公网IP

### 1.2 安装必要软件
```bash
# 更新系统
sudo yum update -y  # CentOS
# 或
sudo apt update && sudo apt upgrade -y  # Ubuntu

# 安装Java 8+
sudo yum install java-1.8.0-openjdk java-1.8.0-openjdk-devel -y  # CentOS
# 或
sudo apt install openjdk-8-jdk -y  # Ubuntu

# 安装MySQL 8.0
sudo yum install mysql-server -y  # CentOS
# 或
sudo apt install mysql-server -y  # Ubuntu

# 安装Redis
sudo yum install redis -y  # CentOS
# 或
sudo apt install redis-server -y  # Ubuntu

# 安装Nginx
sudo yum install nginx -y  # CentOS
# 或
sudo apt install nginx -y  # Ubuntu

# 安装Node.js 16+
curl -fsSL https://rpm.nodesource.com/setup_16.x | sudo bash -  # CentOS
sudo yum install nodejs -y
# 或
curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -  # Ubuntu
sudo apt install nodejs -y
```

## 2. 数据库配置

### 2.1 启动MySQL服务
```bash
sudo systemctl start mysqld
sudo systemctl enable mysqld
```

### 2.2 配置MySQL
```bash
sudo mysql_secure_installation
```

### 2.3 创建数据库和用户
```sql
CREATE DATABASE web01_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'web01_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON web01_user_db.* TO 'web01_user'@'localhost';
FLUSH PRIVILEGES;
```

## 3. Redis配置

### 3.1 启动Redis服务
```bash
sudo systemctl start redis
sudo systemctl enable redis
```

### 3.2 配置Redis（可选）
```bash
sudo nano /etc/redis/redis.conf
# 修改 bind 127.0.0.1 为 bind 0.0.0.0（如果需要远程访问）
```

## 4. 项目部署

### 4.1 上传项目文件
```bash
# 在服务器上创建项目目录
sudo mkdir -p /opt/web01
sudo chown $USER:$USER /opt/web01

# 上传项目文件到服务器
scp -r ./* user@your_server_ip:/opt/web01/
```

### 4.2 配置后端

#### 4.2.1 修改application.yml
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/web01_user_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
    username: web01_user
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password:  # 如果设置了密码

file:
  upload-path: /opt/web01/uploads/
```

#### 4.2.2 编译后端
```bash
cd /opt/web01/server
./mvnw clean package -DskipTests
```

### 4.3 配置前端

#### 4.3.1 修改API地址
```javascript
// web-user/src/services/api.js 或相关配置文件
const API_BASE_URL = 'http://your_domain.com/api'
```

#### 4.3.2 构建前端
```bash
cd /opt/web01/web-user
npm install
npm run build
```

## 5. Nginx配置

### 5.1 创建Nginx配置文件
```bash
sudo nano /etc/nginx/sites-available/web01
```

### 5.2 Nginx配置内容
```nginx
server {
    listen 80;
    server_name your_domain.com;  # 替换为您的域名

    # 前端静态文件
    location / {
        root /opt/web01/web-user/dist;
        try_files $uri $uri/ /index.html;
        index index.html;
    }

    # 后端API代理
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 文件上传代理
    location /uploads/ {
        proxy_pass http://localhost:8080/uploads/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 静态文件缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

### 5.3 启用配置
```bash
sudo ln -s /etc/nginx/sites-available/web01 /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

## 6. 服务管理

### 6.1 创建systemd服务文件
```bash
sudo nano /etc/systemd/system/web01.service
```

### 6.2 服务配置内容
```ini
[Unit]
Description=Web01 Spring Boot Application
After=network.target

[Service]
Type=simple
User=web01
WorkingDirectory=/opt/web01/server
ExecStart=/usr/bin/java -jar target/server-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### 6.3 启动服务
```bash
sudo systemctl daemon-reload
sudo systemctl enable web01
sudo systemctl start web01
```

## 7. 安全配置

### 7.1 防火墙配置
```bash
# CentOS
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --reload

# Ubuntu
sudo ufw allow 80
sudo ufw allow 443
sudo ufw enable
```

### 7.2 SSL证书配置（推荐）
```bash
# 安装Certbot
sudo yum install certbot python3-certbot-nginx -y  # CentOS
# 或
sudo apt install certbot python3-certbot-nginx -y  # Ubuntu

# 获取SSL证书
sudo certbot --nginx -d your_domain.com
```

## 8. 监控和日志

### 8.1 查看服务状态
```bash
sudo systemctl status web01
sudo journalctl -u web01 -f
```

### 8.2 查看Nginx日志
```bash
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

## 9. 备份策略

### 9.1 数据库备份
```bash
# 创建备份脚本
sudo nano /opt/web01/backup.sh
```

```bash
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u web01_user -p web01_user_db > /opt/web01/backups/db_backup_$DATE.sql
```

### 9.2 定时备份
```bash
# 添加到crontab
crontab -e
# 添加以下行（每天凌晨2点备份）
0 2 * * * /opt/web01/backup.sh
```

## 10. 故障排除

### 10.1 常见问题
1. **端口被占用**：检查8080端口是否被占用
   ```bash
   sudo netstat -tlnp | grep :8080
   ```

2. **数据库连接失败**：检查MySQL服务状态
   ```bash
   sudo systemctl status mysqld
   ```

3. **Redis连接失败**：检查Redis服务状态
   ```bash
   sudo systemctl status redis
   ```

4. **文件权限问题**：确保上传目录有正确权限
   ```bash
   sudo chown -R web01:web01 /opt/web01/uploads/
   sudo chmod -R 755 /opt/web01/uploads/
   ```

### 10.2 日志查看
```bash
# 应用日志
sudo journalctl -u web01 -f

# Nginx日志
sudo tail -f /var/log/nginx/error.log

# MySQL日志
sudo tail -f /var/log/mysqld.log
```
