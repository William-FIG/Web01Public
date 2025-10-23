#!/bin/bash

# 启动测试脚本
APP_JAR="/opt/web-server-1.0.0.jar"
APP_PORT=8080
LOG_DIR="/opt/web01/logs"

echo "=== 启动测试开始 ==="
echo "时间: $(date)"
echo ""

# 清理环境
echo "1. 清理环境..."
pkill -f "$APP_JAR" 2>/dev/null
sleep 3

# 检查端口
echo "2. 检查端口状态..."
netstat -tulnp | grep ":$APP_PORT " || echo "端口未被占用"
echo ""

# 启动应用
echo "3. 启动应用..."
echo "启动时间: $(date)"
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
echo ""

# 连续检查状态
echo "4. 连续检查状态..."
for i in {1..30}; do
    echo "检查 $i/30 - 时间: $(date)"
    
    # 检查进程
    if kill -0 $PID 2>/dev/null; then
        echo "  ✅ 进程运行中 (PID: $PID)"
    else
        echo "  ❌ 进程已退出 (PID: $PID)"
        echo "  退出时间: $(date)"
        echo "  最后日志:"
        tail -10 $LOG_DIR/app.log
        break
    fi
    
    # 检查端口
    if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
        echo "  ✅ 端口已监听"
        netstat -tulnp | grep ":$APP_PORT "
        echo "  启动成功! 总耗时: ${i}秒"
        break
    else
        echo "  ⏳ 端口未监听"
    fi
    
    sleep 1
done

echo ""
echo "5. 最终状态检查..."
echo "时间: $(date)"
echo "进程状态:"
ps aux | grep $PID | grep -v grep || echo "进程不存在"
echo ""
echo "端口状态:"
netstat -tulnp | grep ":$APP_PORT " || echo "端口未监听"
echo ""
echo "=== 测试完成 ==="
