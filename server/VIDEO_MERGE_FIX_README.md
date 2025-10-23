# 视频合成问题修复方案

## 问题描述

在视频合成过程中出现以下错误：
1. `"AdaptMode":"crop"` - 无效的自适应模式值
2. `"Speed":0` - 视频速度为0，导致视频无法正常播放

## 问题原因

1. **AdaptMode问题**：数据库中模板的 `video_params` 字段存储了无效的 `adaptMode` 值（如 "crop"），而阿里云ICE API只支持 "Contain"、"Cover"、"Fill" 三个值。

2. **Speed问题**：`VideoTrackClip` 对象在某些情况下没有设置 `speed` 值，导致序列化时变成0。

## 修复方案

### 1. 代码修复

#### 前端修复
- 文件：`web-user/src/components/VideoCreate.vue`
- 修改：将默认的 `adaptMode` 从 `'crop'` 改为 `'Contain'`

#### 后端修复
- 文件：`server/src/main/java/com/web01/model/VideoTrackClip.java`
- 修改：为 `speed` 字段设置默认值 `1.0f`

- 文件：`server/src/main/java/com/web01/utils/MergeVideoUtils.java`
- 修改：
  - 在所有 `VideoTrackClip` 实例化时设置默认速度
  - 在 `handleVideoTrackClip` 方法中为时长相等的情况设置默认速度
  - 添加 `AdaptMode` 值验证逻辑

- 文件：`server/src/main/java/com/web01/service/impl/VideoTemplateServiceImpl.java`
- 修改：在创建和更新模板时验证并修复 `AdaptMode` 值

### 2. 数据库修复

#### 修复现有数据
执行SQL脚本：`server/fix_template_adaptmode.sql`

```sql
-- 更新包含"crop"的记录
UPDATE video_template 
SET video_params = JSON_SET(video_params, '$.adaptMode', 'Contain')
WHERE video_params LIKE '%"adaptMode":"crop"%';

-- 更新其他无效值
UPDATE video_template 
SET video_params = JSON_SET(video_params, '$.adaptMode', 'Contain')
WHERE video_params LIKE '%"adaptMode":"%' 
  AND video_params NOT LIKE '%"adaptMode":"Contain"%'
  AND video_params NOT LIKE '%"adaptMode":"Cover"%'
  AND video_params NOT LIKE '%"adaptMode":"Fill"%';

-- 设置默认值
UPDATE video_template 
SET video_params = '{"adaptMode":"Contain","croppingHeight":130}'
WHERE video_params IS NULL OR video_params = '';
```

#### 更新测试数据
- 文件：`server/database.sql`
- 修改：将测试模板的 `adaptMode` 从 `"crop"` 改为 `"Contain"`

## 阿里云ICE API支持的AdaptMode值

1. **Contain**：保持长宽比，在目标区域内自适应缩放（推荐）
2. **Cover**：保持长宽比，填充整个目标区域，可能被裁剪
3. **Fill**：默认值，拉伸填充整个目标区域

## 应用步骤

1. **重启应用**：确保代码修改生效
2. **执行数据库修复脚本**：修复现有模板数据
3. **测试视频合成**：验证问题是否解决

## 验证方法

1. 检查日志中是否还有 "检测到无效的AdaptMode值" 的警告
2. 查看合成的JSON数据中 `AdaptMode` 是否为有效值
3. 查看合成的JSON数据中 `Speed` 是否为有效值（不为0）

## 注意事项

- 修复后的代码会自动验证和修正无效的 `AdaptMode` 值
- 新创建的模板会使用正确的默认值
- 现有模板数据需要手动执行SQL脚本修复
