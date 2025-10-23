#!/bin/bash

# 前端部署脚本
echo "🚀 开始部署前端应用..."

# 检查Node.js是否安装
if ! command -v node &> /dev/null; then
    echo "❌ 错误: Node.js未安装"
    exit 1
fi

# 检查npm是否安装
if ! command -v npm &> /dev/null; then
    echo "❌ 错误: npm未安装"
    exit 1
fi

# 安装依赖
echo "📦 安装依赖..."
npm install

# 构建生产版本
echo "🔨 构建生产版本..."
npm run build:prod

# 检查构建是否成功
if [ $? -eq 0 ]; then
    echo "✅ 构建成功!"
    echo "📁 构建文件位于: dist/"
    echo ""
    echo "📋 部署说明:"
    echo "1. 将 dist/ 目录下的所有文件复制到Web服务器"
    echo "2. 确保Web服务器配置了正确的路由重写规则"
    echo "3. 确保后端API服务器正在运行"
    echo ""
    echo "🌐 环境信息:"
    echo "- 开发环境: npm run dev"
    echo "- 生产构建: npm run build:prod"
    echo "- 预览构建: npm run preview"
else
    echo "❌ 构建失败!"
    exit 1
fi
