#!/bin/bash

echo "=== 部署上传限制修复 ==="

# 1. 备份当前Nginx配置
echo "1. 备份当前Nginx配置..."
cp /etc/nginx/conf.d/my.conf /etc/nginx/conf.d/my.conf.backup.$(date +%Y%m%d_%H%M%S)

# 2. 复制新的Nginx配置
echo "2. 复制新的Nginx配置..."
cp /opt/web01/deploy/nginx-web01.conf /etc/nginx/conf.d/my.conf

# 3. 创建必要的目录
echo "3. 创建必要的目录..."
mkdir -p /opt/web01/nginx_temp
mkdir -p /opt/web01/tmp
mkdir -p /opt/web01/logs
chmod 755 /opt/web01/nginx_temp
chmod 777 /opt/web01/tmp

# 4. 测试Nginx配置
echo "4. 测试Nginx配置..."
nginx -t
if [ $? -ne 0 ]; then
    echo "❌ Nginx配置测试失败，恢复备份"
    cp /etc/nginx/conf.d/my.conf.backup.* /etc/nginx/conf.d/my.conf
    nginx -s reload
    exit 1
fi

# 5. 重启Nginx
echo "5. 重启Nginx..."
systemctl restart nginx
if [ $? -ne 0 ]; then
    echo "❌ Nginx重启失败"
    exit 1
fi

# 6. 重启Spring Boot应用
echo "6. 重启Spring Boot应用..."
cd /opt/web01
pkill -f "web-server-1.0.0.jar" 2>/dev/null
sleep 3

nohup java -jar web-server-1.0.0.jar --spring.profiles.active=prod > /opt/web01/logs/app.log 2>&1 &
echo "✅ 应用已重启"

# 7. 等待服务启动
echo "7. 等待服务启动..."
sleep 10

# 8. 验证服务状态
echo "8. 验证服务状态..."
if systemctl is-active --quiet nginx; then
    echo "✅ Nginx运行正常"
else
    echo "❌ Nginx未运行"
fi

if netstat -tulnp | grep ":8080 " > /dev/null; then
    echo "✅ Spring Boot应用运行正常"
else
    echo "❌ Spring Boot应用未运行"
fi

echo "=== 部署完成 ==="
echo "现在可以测试大文件上传了。"








