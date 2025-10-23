#!/bin/bash

# 修复文件上传限制的脚本
echo "=== 修复文件上传限制 ==="
echo ""

# 1. 停止应用
echo "1. 停止当前应用..."
pkill -f "web-server-1.0.0.jar"
sleep 3
echo "✅ 应用已停止"
echo ""

# 2. 更新Nginx配置
echo "2. 更新Nginx配置..."
if command -v nginx &> /dev/null; then
    # 备份原配置
    cp /etc/nginx/nginx.conf /etc/nginx/nginx.conf.backup.$(date +%Y%m%d_%H%M%S)
    
    # 在http块中添加全局上传限制
    if ! grep -q "client_max_body_size" /etc/nginx/nginx.conf; then
        sed -i '/http {/a\    client_max_body_size 2G;' /etc/nginx/nginx.conf
    fi
    
    # 检查配置语法
    if nginx -t; then
        nginx -s reload
        echo "✅ Nginx配置已更新并重新加载"
    else
        echo "❌ Nginx配置语法错误，恢复备份"
        cp /etc/nginx/nginx.conf.backup.* /etc/nginx/nginx.conf
        nginx -s reload
    fi
else
    echo "⚠️  Nginx未安装，跳过Nginx配置"
fi
echo ""

# 3. 检查并创建临时目录
echo "3. 检查临时目录..."
mkdir -p /tmp/upload-temp
chmod 755 /tmp/upload-temp
echo "✅ 临时目录已准备"
echo ""

# 4. 检查系统限制
echo "4. 检查系统限制..."
echo "📋 当前系统限制:"
echo "文件大小限制: $(ulimit -f)"
echo "内存限制: $(ulimit -m)"
echo "虚拟内存限制: $(ulimit -v)"
echo ""

# 5. 启动应用
echo "5. 启动应用..."
/opt/start-app-optimized.sh
echo ""

# 6. 等待应用启动
echo "6. 等待应用启动..."
sleep 10

# 7. 检查应用状态
echo "7. 检查应用状态..."
if netstat -tulnp | grep ":8080 " > /dev/null; then
    echo "✅ 应用已启动并监听端口8080"
else
    echo "❌ 应用启动失败"
    exit 1
fi
echo ""

# 8. 测试上传功能
echo "8. 测试上传功能..."
echo "📋 测试小文件上传:"
TEST_RESULT=$(curl -X POST http://localhost:8080/api/aliyun-video/upload-vod \
  -F "file=@/dev/null" \
  -H "Content-Type: multipart/form-data" \
  -w "%{http_code}" \
  -s -o /dev/null)

if [ "$TEST_RESULT" = "413" ]; then
    echo "❌ 仍然有413错误"
else
    echo "✅ 上传测试通过 (状态码: $TEST_RESULT)"
fi
echo ""

# 9. 显示最终配置
echo "9. 最终配置检查:"
echo "📋 Nginx配置:"
grep -r "client_max_body_size" /etc/nginx/ 2>/dev/null || echo "未找到client_max_body_size配置"

echo "📋 应用配置:"
if [ -f "/opt/web01/logs/app.log" ]; then
    echo "应用日志最后10行:"
    tail -10 /opt/web01/logs/app.log
fi
echo ""

echo "=== 修复完成 ==="
echo ""
echo "如果仍有问题，请运行: /opt/check-upload-limits.sh"
