#!/bin/bash

# 设置uploads目录脚本
echo "正在设置uploads目录..."

# 创建uploads目录
sudo mkdir -p /opt/web01/uploads
sudo mkdir -p /opt/web01/uploads/routes
sudo mkdir -p /opt/web01/uploads/images
sudo mkdir -p /opt/web01/uploads/videos
sudo mkdir -p /opt/web01/uploads/files

# 设置权限
sudo chown -R www-data:www-data /opt/web01/uploads
sudo chmod -R 755 /opt/web01/uploads

# 创建日志目录
sudo mkdir -p /opt/web01/logs
sudo chown -R www-data:www-data /opt/web01/logs
sudo chmod -R 755 /opt/web01/logs

echo "uploads目录设置完成！"
echo "目录结构："
ls -la /opt/web01/uploads/

echo "权限设置："
ls -la /opt/web01/
