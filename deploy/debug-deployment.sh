#!/bin/bash

echo "=== 阿里云服务器部署调试脚本 ==="
echo "时间: $(date)"
echo ""

# 1. 检查Java进程
echo "1. 检查Java进程:"
ps aux | grep java
echo ""

# 2. 检查端口占用
echo "2. 检查端口占用:"
netstat -tulnp | grep 8080
echo ""

# 3. 检查JAR文件
echo "3. 检查JAR文件:"
ls -la /opt/web-server-1.0.0.jar
echo ""

# 4. 检查Java版本
echo "4. 检查Java版本:"
java -version
echo ""

# 5. 检查nohup.out日志
echo "5. 检查nohup.out日志 (最后20行):"
if [ -f "nohup.out" ]; then
    tail -20 nohup.out
else
    echo "nohup.out 文件不存在"
fi
echo ""

# 6. 检查系统资源
echo "6. 检查系统资源:"
free -h
df -h
echo ""

# 7. 检查防火墙
echo "7. 检查防火墙状态:"
systemctl status firewalld
echo ""

# 8. 尝试手动启动应用（带详细日志）
echo "8. 尝试手动启动应用:"
echo "请运行以下命令来启动应用并查看详细日志:"
echo "java -jar /opt/web-server-1.0.0.jar --spring.profiles.active=prod"
echo ""

# 9. 检查配置文件
echo "9. 检查配置文件:"
if [ -f "/opt/application-prod.yml" ]; then
    echo "生产环境配置文件存在"
    head -10 /opt/application-prod.yml
else
    echo "生产环境配置文件不存在"
fi
echo ""

echo "=== 调试完成 ==="
