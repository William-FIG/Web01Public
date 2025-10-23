#!/bin/bash

# 检查所有上传限制的脚本
echo "=== 检查文件上传限制 ==="
echo ""

# 1. 检查Spring Boot配置
echo "1. 检查Spring Boot配置:"
if [ -f "/opt/web-server-1.0.0.jar" ]; then
    echo "✅ JAR文件存在"
    # 解压并检查配置文件
    cd /tmp
    jar xf /opt/web-server-1.0.0.jar BOOT-INF/classes/application-prod.yml 2>/dev/null
    if [ -f "BOOT-INF/classes/application-prod.yml" ]; then
        echo "📋 当前配置:"
        grep -A 5 -B 2 "multipart\|max-file-size\|max-request-size" BOOT-INF/classes/application-prod.yml
        rm -rf BOOT-INF
    else
        echo "❌ 无法读取配置文件"
    fi
else
    echo "❌ JAR文件不存在"
fi
echo ""

# 2. 检查Nginx配置
echo "2. 检查Nginx配置:"
if command -v nginx &> /dev/null; then
    echo "✅ Nginx已安装"
    nginx -t 2>&1
    echo ""
    echo "📋 Nginx配置中的上传限制:"
    grep -r "client_max_body_size" /etc/nginx/ 2>/dev/null || echo "未找到client_max_body_size配置"
else
    echo "❌ Nginx未安装"
fi
echo ""

# 3. 检查系统限制
echo "3. 检查系统限制:"
echo "📋 系统文件大小限制:"
ulimit -f
echo "📋 系统内存限制:"
ulimit -m
echo "📋 系统虚拟内存限制:"
ulimit -v
echo ""

# 4. 检查磁盘空间
echo "4. 检查磁盘空间:"
df -h /opt
echo ""

# 5. 检查临时目录
echo "5. 检查临时目录:"
echo "📋 /tmp 目录空间:"
df -h /tmp
echo "📋 /tmp 目录权限:"
ls -ld /tmp
echo ""

# 6. 检查应用日志中的错误
echo "6. 检查应用日志:"
if [ -f "/opt/web01/logs/app.log" ]; then
    echo "📋 最近的413错误:"
    tail -50 /opt/web01/logs/app.log | grep -i "413\|too large\|entity" || echo "未发现413相关错误"
else
    echo "❌ 应用日志文件不存在"
fi
echo ""

# 7. 检查Nginx错误日志
echo "7. 检查Nginx错误日志:"
if [ -f "/var/log/nginx/error.log" ]; then
    echo "📋 最近的Nginx错误:"
    tail -20 /var/log/nginx/error.log | grep -i "413\|too large" || echo "未发现413相关错误"
else
    echo "❌ Nginx错误日志不存在"
fi
echo ""

# 8. 测试上传限制
echo "8. 测试上传限制:"
echo "📋 测试小文件上传:"
curl -X POST http://localhost:8080/api/aliyun-video/upload-vod \
  -F "file=@/dev/null" \
  -H "Content-Type: multipart/form-data" \
  -w "HTTP状态码: %{http_code}\n" \
  -s -o /dev/null || echo "测试失败"

echo ""
echo "=== 检查完成 ==="
