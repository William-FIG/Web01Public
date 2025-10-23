# 快速部署指南

## 当前问题诊断

根据您的错误信息，应用没有正常启动。请按以下步骤操作：

## 1. 立即诊断

在服务器上运行以下命令：

```bash
# 检查nohup.out日志
cat nohup.out

# 检查Java进程
ps aux | grep java

# 检查端口
netstat -tulnp | grep 8080

# 检查JAR文件
ls -la /opt/web-server-1.0.0.jar
```

## 2. 常见问题解决

### 问题1: JAR文件不存在或损坏
```bash
# 重新上传JAR文件
scp server/target/web-server-1.0.0.jar root@8.148.213.205:/opt/
```

### 问题2: Java版本不兼容
```bash
# 检查Java版本
java -version

# 如果版本不对，安装Java 8
yum install java-1.8.0-openjdk java-1.8.0-openjdk-devel -y
```

### 问题3: 配置文件问题
```bash
# 创建生产环境配置文件
mkdir -p /opt/web01
cp server/src/main/resources/application-prod.yml /opt/application-prod.yml
```

## 3. 正确的启动方式

### 方法1: 使用启动脚本（推荐）
```bash
# 上传启动脚本
scp deploy/start-app.sh root@8.148.213.205:/opt/
scp deploy/stop-app.sh root@8.148.213.205:/opt/

# 在服务器上执行
chmod +x /opt/start-app.sh
chmod +x /opt/stop-app.sh

# 启动应用
/opt/start-app.sh
```

### 方法2: 手动启动（调试用）
```bash
# 停止现有进程
pkill -f web-server

# 创建日志目录
mkdir -p /opt/web01/logs

# 启动应用（带详细日志）
java -jar /opt/web-server-1.0.0.jar \
  --spring.profiles.active=prod \
  --server.port=8080 \
  --logging.file.path=/opt/web01/logs \
  > /opt/web01/logs/app.log 2>&1 &
```

## 4. 验证部署

### 检查应用状态
```bash
# 检查进程
ps aux | grep java

# 检查端口
netstat -tulnp | grep 8080

# 检查日志
tail -f /opt/web01/logs/app.log
```

### 测试API
```bash
# 测试健康检查
curl http://localhost:8080/health

# 测试API接口
curl http://localhost:8080/api/route/list
```

## 5. 前端部署

### 构建前端
```bash
# 在本地构建
cd web-user
npm run build

# 上传到服务器
scp -r dist/* root@8.148.213.205:/var/dist/
```

### 配置Nginx
```bash
# 上传Nginx配置
scp deploy/nginx-web01.conf root@8.148.213.205:/etc/nginx/conf.d/web01.conf

# 测试配置
nginx -t

# 重启Nginx
systemctl restart nginx
```

## 6. 数据库配置

### 检查数据库连接
```bash
# 连接MySQL
mysql -u root -p

# 创建数据库和用户
CREATE DATABASE IF NOT EXISTS web01_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'web01_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON web01_user_db.* TO 'web01_user'@'localhost';
FLUSH PRIVILEGES;
```

### 导入数据（如果需要）
```bash
# 如果有SQL文件
mysql -u web01_user -p web01_user_db < backup.sql
```

## 7. 故障排除

### 查看详细日志
```bash
# 应用日志
tail -f /opt/web01/logs/app.log

# Nginx日志
tail -f /var/log/nginx/error.log
tail -f /var/log/nginx/access.log

# 系统日志
journalctl -u nginx -f
```

### 常见错误及解决方案

1. **端口被占用**
   ```bash
   netstat -tulnp | grep 8080
   kill -9 <PID>
   ```

2. **权限问题**
   ```bash
   chown -R root:root /opt/web01
   chmod -R 755 /opt/web01
   ```

3. **内存不足**
   ```bash
   free -h
   # 如果内存不足，调整JVM参数
   java -jar -Xms256m -Xmx512m /opt/web-server-1.0.0.jar
   ```

## 8. 生产环境优化

### 创建systemd服务
```bash
# 创建服务文件
cat > /etc/systemd/system/web01.service << EOF
[Unit]
Description=Web01 Spring Boot Application
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod web-server-1.0.0.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 启用服务
systemctl daemon-reload
systemctl enable web01
systemctl start web01
```

### 监控脚本
```bash
# 创建监控脚本
cat > /opt/monitor.sh << EOF
#!/bin/bash
if ! netstat -tulnp | grep ":8080 " > /dev/null; then
    echo "$(date): 应用未运行，正在重启..."
    systemctl restart web01
fi
EOF

chmod +x /opt/monitor.sh

# 添加到crontab（每5分钟检查一次）
echo "*/5 * * * * /opt/monitor.sh" | crontab -
```

## 9. 安全配置

### 防火墙设置
```bash
# 只开放必要端口
firewall-cmd --permanent --add-service=http
firewall-cmd --permanent --add-service=https
firewall-cmd --reload
```

### SSL证书（可选）
```bash
# 安装Certbot
yum install certbot python3-certbot-nginx -y

# 获取证书
certbot --nginx -d your-domain.com
```

## 10. 备份策略

### 数据库备份
```bash
# 创建备份脚本
cat > /opt/backup.sh << EOF
#!/bin/bash
DATE=\$(date +%Y%m%d_%H%M%S)
mysqldump -u web01_user -p web01_user_db > /opt/backups/db_backup_\$DATE.sql
EOF

chmod +x /opt/backup.sh

# 定时备份（每天凌晨2点）
echo "0 2 * * * /opt/backup.sh" | crontab -
```
