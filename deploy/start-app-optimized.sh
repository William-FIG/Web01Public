#!/bin/bash

# 优化的应用启动脚本 - 基于实际测试结果
APP_NAME="web01"
APP_JAR="/opt/web-server-1.0.0.jar"
APP_PORT=8080
LOG_DIR="/opt/web01/logs"
PID_FILE="/opt/web01/web01.pid"
MAX_WAIT_TIME=15  # 基于测试结果，设置为15秒

# 创建日志目录
mkdir -p $LOG_DIR

# 检查JAR文件是否存在
if [ ! -f "$APP_JAR" ]; then
    echo "错误: JAR文件不存在: $APP_JAR"
    exit 1
fi

# 检查Java是否安装
if ! command -v java &> /dev/null; then
    echo "错误: Java未安装"
    exit 1
fi

# 停止现有进程
echo "🔄 检查并停止现有进程..."
pkill -f "$APP_JAR" 2>/dev/null
sleep 3

# 检查端口是否被占用
if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
    echo "⚠️  端口 $APP_PORT 仍被占用，强制停止..."
    netstat -tulnp | grep ":$APP_PORT " | awk '{print $7}' | cut -d'/' -f1 | xargs kill -9 2>/dev/null
    sleep 2
fi

# 启动应用
echo "🚀 正在启动 $APP_NAME..."
echo "📁 JAR文件: $APP_JAR"
echo "🔌 端口: $APP_PORT"
echo "📝 日志目录: $LOG_DIR"
echo "⏱️  预计启动时间: 9-12秒"
echo ""

# 记录启动开始时间
START_TIME=$(date +%s)

# 使用生产环境配置启动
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

# 保存PID
echo $! > $PID_FILE
echo "🆔 进程PID: $(cat $PID_FILE)"

# 等待应用启动
echo "⏳ 等待应用启动..."
echo "📊 正在监控启动状态..."

# 使用循环检查启动状态
for i in $(seq 1 $MAX_WAIT_TIME); do
    # 检查进程是否还在运行
    if ! kill -0 $(cat $PID_FILE) 2>/dev/null; then
        echo "❌ 进程已退出，启动失败!"
        echo "📋 请检查日志文件: $LOG_DIR/app.log"
        echo "📄 最后20行日志:"
        tail -20 $LOG_DIR/app.log
        exit 1
    fi
    
    # 检查端口是否已监听
    if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
        END_TIME=$(date +%s)
        DURATION=$((END_TIME - START_TIME))
        echo "✅ $APP_NAME 启动成功!"
        echo "🆔 PID: $(cat $PID_FILE)"
        echo "🔌 端口: $APP_PORT"
        echo "⏱️  实际启动耗时: ${DURATION}秒"
        echo "📝 日志文件: $LOG_DIR/app.log"
        echo ""
        echo "🔍 查看实时日志: tail -f $LOG_DIR/app.log"
        echo "🛑 停止应用: pkill -f $APP_JAR"
        echo "📊 检查状态: /opt/check-app-status.sh"
        exit 0
    fi
    
    # 显示进度
    if [ $((i % 3)) -eq 0 ]; then
        echo "⏳ 等待中... ${i}/${MAX_WAIT_TIME}秒"
    fi
    
    sleep 1
done

END_TIME=$(date +%s)
DURATION=$((END_TIME - START_TIME))
echo "❌ 启动超时! 等待了${DURATION}秒仍未启动"
echo "📋 请检查日志文件: $LOG_DIR/app.log"
echo "📄 最后30行日志:"
tail -30 $LOG_DIR/app.log
exit 1


