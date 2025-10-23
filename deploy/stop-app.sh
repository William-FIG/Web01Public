#!/bin/bash

# 应用停止脚本
APP_NAME="web01"
APP_JAR="/opt/web-server-1.0.0.jar"
PID_FILE="/opt/web01/web01.pid"

echo "正在停止 $APP_NAME..."

# 方法1: 通过PID文件停止
if [ -f "$PID_FILE" ]; then
    PID=$(cat $PID_FILE)
    if ps -p $PID > /dev/null; then
        echo "通过PID停止进程: $PID"
        kill $PID
        sleep 3
        
        # 检查是否还在运行
        if ps -p $PID > /dev/null; then
            echo "强制停止进程: $PID"
            kill -9 $PID
        fi
    else
        echo "PID文件存在但进程不存在"
    fi
    rm -f $PID_FILE
fi

# 方法2: 通过进程名停止
echo "检查是否还有相关进程运行..."
PIDS=$(pgrep -f "$APP_JAR")
if [ ! -z "$PIDS" ]; then
    echo "找到相关进程: $PIDS"
    for PID in $PIDS; do
        echo "停止进程: $PID"
        kill $PID
    done
    sleep 3
    
    # 强制停止
    PIDS=$(pgrep -f "$APP_JAR")
    if [ ! -z "$PIDS" ]; then
        echo "强制停止剩余进程: $PIDS"
        for PID in $PIDS; do
            kill -9 $PID
        done
    fi
else
    echo "没有找到相关进程"
fi

# 检查端口是否释放
if netstat -tulnp | grep ":8080 " > /dev/null; then
    echo "警告: 端口8080仍被占用"
    netstat -tulnp | grep ":8080 "
else
    echo "✅ $APP_NAME 已成功停止"
fi
