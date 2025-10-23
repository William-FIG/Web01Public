# 路径配置修复文档

## 问题描述
项目中有多个Java文件硬编码了Windows开发环境的路径：
```
D:/Planning/Summer_Intern/web01/server/uploads/
```

这个路径在Windows开发环境中可以正常工作，但在Linux服务器上会导致文件上传和访问失败。

## 解决方案
将所有硬编码的Windows路径替换为使用配置文件中的路径配置。

## 修改的文件

### 1. WebMvcConfig.java
- **位置**: `server/src/main/java/com/web01/config/WebMvcConfig.java`
- **修改内容**: 
  - 添加了 `@Value("${file.upload-path}")` 注解来注入配置
  - 将硬编码的Windows路径替换为配置文件中的路径
  - 修改了静态资源处理器的路径配置

### 2. StaticResourceController.java
- **位置**: `server/src/main/java/com/web01/controller/StaticResourceController.java`
- **修改内容**:
  - 添加了 `@Value("${file.upload-path}")` 注解来注入配置
  - 将 `UPLOAD_BASE_PATH` 常量替换为从配置文件读取的路径

### 3. TestController.java
- **位置**: `server/src/main/java/com/web01/controller/TestController.java`
- **修改内容**:
  - 添加了 `@Value("${file.upload-path}")` 注解来注入配置
  - 将硬编码的上传目录路径替换为配置文件中的路径

### 4. UploadController.java
- **位置**: `server/src/main/java/com/web01/controller/UploadController.java`
- **修改内容**:
  - 添加了 `@Value("${file.upload-path}")` 注解来注入配置
  - 将所有硬编码的上传路径（images、videos、files）替换为配置文件中的路径

### 5. AliyunVodService.java
- **位置**: `server/src/main/java/com/web01/service/AliyunVodService.java`
- **修改内容**:
  - 添加了 `@Value("${file.upload-path}")` 注解来注入配置
  - 将视频上传的临时目录路径替换为配置文件中的路径

## 配置文件
生产环境配置文件 `application-prod.yml` 中已经正确配置了Linux路径：
```yaml
# 生产环境文件上传路径
file:
  upload-path: /opt/web01/uploads/
```

## 部署注意事项
1. 确保Linux服务器上的 `/opt/web01/uploads/` 目录存在且有正确的读写权限
2. 确保应用程序有权限创建和访问该目录下的子目录（images、videos、files、routes等）
3. 建议在部署脚本中添加目录创建和权限设置的步骤

## 验证方法
1. 启动应用程序后，检查日志中是否显示正确的上传路径
2. 尝试上传文件，确认文件能够正确保存到Linux路径
3. 访问上传的文件，确认能够正确读取

## 兼容性
- Windows开发环境：使用 `application.yml` 中的配置
- Linux生产环境：使用 `application-prod.yml` 中的配置
- 通过配置文件实现环境隔离，无需修改代码
