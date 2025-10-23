#!/bin/bash

# 应用启动脚本
APP_NAME="web01"
APP_JAR="/opt/web-server-1.0.0.jar"
APP_PORT=8080
LOG_DIR="/opt/web01/logs"
PID_FILE="/opt/web01/web01.pid"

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

# 检查端口是否被占用
if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
    echo "警告: 端口 $APP_PORT 已被占用"
    echo "正在运行的进程:"
    netstat -tulnp | grep ":$APP_PORT "
    echo ""
    read -p "是否要停止现有进程并继续? (y/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        # 停止现有进程
        pkill -f "$APP_JAR"
        sleep 3
    else
        exit 1
    fi
fi

# 启动应用
echo "正在启动 $APP_NAME..."
echo "JAR文件: $APP_JAR"
echo "端口: $APP_PORT"
echo "日志目录: $LOG_DIR"
echo ""

# 使用生产环境配置启动
nohup java -jar \
    -Dspring.profiles.active=prod \
    -Dserver.port=$APP_PORT \
    -Dlogging.file.path=$LOG_DIR \
    -Xms512m \
    -Xmx1024m \
    -XX:+UseG1GC \
    -XX:+UseStringDeduplication \
    $APP_JAR > $LOG_DIR/app.log 2>&1 &

# 保存PID
echo $! > $PID_FILE

# 等待应用启动
echo "等待应用启动..."
sleep 5

# 检查应用是否成功启动
if netstat -tulnp | grep ":$APP_PORT " > /dev/null; then
    echo "✅ $APP_NAME 启动成功!"
    echo "PID: $(cat $PID_FILE)"
    echo "端口: $APP_PORT"
    echo "日志文件: $LOG_DIR/app.log"
    echo ""
    echo "查看实时日志: tail -f $LOG_DIR/app.log"
    echo "停止应用: ./stop-app.sh"
else
    echo "❌ $APP_NAME 启动失败!"
    echo "请检查日志文件: $LOG_DIR/app.log"
    echo "最后20行日志:"
    tail -20 $LOG_DIR/app.log
fi
