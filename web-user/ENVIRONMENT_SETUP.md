# 环境配置说明

## 自动环境识别

本项目已经配置了自动环境识别功能，无需手动修改配置文件。

### 环境检测逻辑

1. **开发环境**: 当访问 `localhost` 或 `127.0.0.1` 时
2. **生产环境**: 当访问其他域名或IP地址时

### 配置文件

- `src/config/env.js` - 环境配置类
- `src/main.js` - 使用环境配置设置axios
- `vite.config.js` - Vite构建配置

### 使用方法

#### 开发环境
```bash
# 启动开发服务器
npm run dev

# 访问 http://localhost:5173
# 自动连接到 http://localhost:8080 (后端API)
```

#### 生产环境
```bash
# 构建生产版本
npm run build:prod

# 或使用部署脚本
chmod +x deploy.sh
./deploy.sh
```

### 环境变量

系统会自动检测以下信息：
- `hostname` - 当前域名/IP
- `port` - 当前端口
- `protocol` - 协议 (http/https)
- `isLocalhost` - 是否为本地环境
- `isProduction` - 是否为生产环境

### API配置

- **开发环境**: `http://localhost:8080`
- **生产环境**: `http://{当前域名}:8080`

### 调试

在开发环境下，环境信息会自动打印到控制台：
```
🌍 环境配置信息: {
  hostname: "localhost",
  port: "5173",
  protocol: "http:",
  isLocalhost: true,
  isProduction: false,
  apiBaseURL: "http://localhost:8080",
  ...
}
```

### 注意事项

1. 确保后端服务器在8080端口运行
2. 生产环境需要配置正确的域名和端口
3. 如果使用HTTPS，确保证书配置正确
4. 跨域问题已通过CORS配置解决

### 故障排除

如果遇到连接问题：

1. 检查后端服务器是否运行
2. 检查防火墙设置
3. 查看浏览器控制台的环境信息
4. 确认API地址是否正确

### 自定义配置

如需自定义配置，可以修改 `src/config/env.js` 文件中的相关方法。
