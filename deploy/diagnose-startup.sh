#!/bin/bash

# 应用启动诊断脚本
APP_NAME="web01"
APP_JAR="/opt/web-server-1.0.0.jar"
APP_PORT=8080
LOG_DIR="/opt/web01/logs"
PID_FILE="/opt/web01/web01.pid"

echo "=== $APP_NAME 启动诊断 ==="
echo ""

# 1. 检查系统资源
echo "1. 检查系统资源:"
echo "内存使用情况:"
free -h
echo ""
echo "磁盘使用情况:"
df -h /opt
echo ""
echo "CPU使用情况:"
top -bn1 | head -20
echo ""

# 2. 检查Java环境
echo "2. 检查Java环境:"
echo "Java版本:"
java -version 2>&1
echo ""
echo "JAVA_HOME: $JAVA_HOME"
echo ""

# 3. 检查JAR文件
echo "3. 检查JAR文件:"
if [ -f "$APP_JAR" ]; then
    echo "✅ JAR文件存在: $APP_JAR"
    echo "文件大小: $(ls -lh $APP_JAR | awk '{print $5}')"
    echo "文件权限: $(ls -la $APP_JAR | awk '{print $1}')"
else
    echo "❌ JAR文件不存在: $APP_JAR"
fi
echo ""

# 4. 检查端口占用
echo "4. 检查端口占用:"
echo "端口 $APP_PORT 占用情况:"
netstat -tulnp | grep ":$APP_PORT " || echo "端口未被占用"
echo ""

# 5. 检查数据库连接
echo "5. 检查数据库连接:"
if command -v mysql &> /dev/null; then
    echo "尝试连接数据库..."
    mysql -h localhost -u root -p180204Zwm. -e "SELECT 1;" 2>/dev/null && echo "✅ 数据库连接成功" || echo "❌ 数据库连接失败"
else
    echo "MySQL客户端未安装"
fi
echo ""

# 6. 检查Redis连接
echo "6. 检查Redis连接:"
if command -v redis-cli &> /dev/null; then
    echo "尝试连接Redis..."
    redis-cli ping 2>/dev/null && echo "✅ Redis连接成功" || echo "❌ Redis连接失败"
else
    echo "Redis客户端未安装"
fi
echo ""

# 7. 检查日志目录
echo "7. 检查日志目录:"
if [ -d "$LOG_DIR" ]; then
    echo "✅ 日志目录存在: $LOG_DIR"
    echo "目录权限: $(ls -ld $LOG_DIR)"
    echo "可用空间: $(df -h $LOG_DIR | tail -1 | awk '{print $4}')"
else
    echo "❌ 日志目录不存在: $LOG_DIR"
fi
echo ""

# 8. 检查最近的错误日志
echo "8. 检查最近的错误日志:"
if [ -f "$LOG_DIR/app.log" ]; then
    echo "最后50行日志中的错误信息:"
    tail -50 $LOG_DIR/app.log | grep -i "error\|exception\|failed\|fatal" || echo "未发现明显错误"
else
    echo "❌ 日志文件不存在"
fi
echo ""

# 9. 检查系统服务
echo "9. 检查系统服务:"
echo "可能相关的服务:"
systemctl list-units --type=service | grep -E "(web|java|spring)" 2>/dev/null || echo "未发现相关服务"
echo ""

# 10. 检查进程
echo "10. 检查相关进程:"
echo "Java进程:"
ps aux | grep java | grep -v grep || echo "未发现Java进程"
echo ""
echo "web01相关进程:"
ps aux | grep web01 | grep -v grep || echo "未发现web01进程"
echo ""

# 11. 尝试启动并立即检查
echo "11. 尝试启动并立即检查:"
echo "停止现有进程..."
pkill -f "$APP_JAR" 2>/dev/null
sleep 2

echo "启动应用..."
nohup java -jar \
    -Dspring.profiles.active=prod \
    -Dserver.port=$APP_PORT \
    -Dlogging.file.path=$LOG_DIR \
    -Dfile.upload-path=/opt/web01/uploads/ \
    -Xms512m \
    -Xmx1024m \
    -XX:+UseG1GC \
    -XX:+UseStringDeduplication \
    $APP_JAR > $LOG_DIR/app.log 2>&1 &

PID=$!
echo "启动的PID: $PID"

# 等待5秒后检查
echo "等待5秒后检查状态..."
sleep 5

if kill -0 $PID 2>/dev/null; then
    echo "✅ 进程仍在运行"
else
    echo "❌ 进程已退出"
    echo "退出原因检查:"
    tail -20 $LOG_DIR/app.log
fi

if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
    echo "✅ 端口已监听"
else
    echo "❌ 端口未监听"
fi

echo ""
echo "=== 诊断完成 ==="
