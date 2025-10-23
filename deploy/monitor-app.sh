#!/bin/bash

# 应用监控脚本
APP_NAME="web01"
APP_JAR="/opt/web-server-1.0.0.jar"
APP_PORT=8080
PID_FILE="/opt/web01/web01.pid"
LOG_DIR="/opt/web01/logs"
CHECK_INTERVAL=30  # 检查间隔（秒）

echo "=== $APP_NAME 监控脚本启动 ==="
echo "检查间隔: ${CHECK_INTERVAL}秒"
echo ""

while true; do
    echo "=== 检查时间: $(date) ==="
    
    # 检查PID文件
    if [ -f "$PID_FILE" ]; then
        PID=$(cat $PID_FILE)
        if kill -0 $PID 2>/dev/null; then
            echo "✅ 进程运行中 (PID: $PID)"
            
            # 检查端口
            if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
                echo "✅ 端口监听正常"
            else
                echo "⚠️  端口未监听，但进程存在"
            fi
        else
            echo "❌ 进程不存在 (PID: $PID)"
            echo "正在重启应用..."
            ./deploy/start-app-improved.sh
        fi
    else
        echo "❌ PID文件不存在"
        echo "正在启动应用..."
        ./deploy/start-app-improved.sh
    fi
    
    echo "等待 ${CHECK_INTERVAL} 秒后下次检查..."
    echo ""
    sleep $CHECK_INTERVAL
done


