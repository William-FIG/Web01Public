# 活动推荐功能参数分析

## 功能概述
分析活动页面推荐活动栏需要的参数，并创建相应的数据库表结构，使新建的活动能够显示在推荐活动栏中。

## 活动页面显示需求分析

### 1. 活动卡片显示内容
基于 `Activity.vue` 代码分析，活动卡片需要显示以下信息：

#### 基本信息
- **活动标题** (`title`) - 活动名称
- **活动地点** (`location`) - 具体地点
- **活动时间** (`activity_time`) - 活动开始时间
- **活动状态** (`activity_status`) - 报名中/进行中/已结束

#### 组织者信息
- **组织者头像** (`organizer_avatar`) - 头像URL
- **组织者姓名** (`organizer_name`) - 组织者姓名
- **联系方式** (`organizer_phone`, `organizer_wechat`) - 电话和微信

#### 报名信息
- **已报名人数** (`current_participants`) - 当前参与人数
- **最大人数** (`max_participants`) - 最大参与人数
- **报名进度** - 计算得出 (current_participants / max_participants)

#### 活动详情
- **活动描述** (`description`) - 活动详细介绍
- **适合年龄** (`age_range`) - 年龄范围
- **活动类型** (`activity_type`) - 自然探索/历史文化/亲子游戏等

#### 媒体资源
- **活动封面** (`cover_image`) - 活动图片URL
- **活动海报** (`poster_url`) - 海报URL
- **路线图片** (`route_image`) - 关联路线图片

## 数据库表结构设计

### 1. 活动表 (activity)
```sql
CREATE TABLE IF NOT EXISTS activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(255) NOT NULL COMMENT '活动标题',
    description TEXT COMMENT '活动描述',
    location VARCHAR(255) COMMENT '活动地点',
    city VARCHAR(50) COMMENT '所在城市',
    activity_time DATETIME COMMENT '活动时间',
    end_time DATETIME COMMENT '活动结束时间',
    organizer_id BIGINT NOT NULL COMMENT '组织者用户ID',
    organizer_name VARCHAR(100) COMMENT '组织者姓名',
    organizer_avatar VARCHAR(255) COMMENT '组织者头像URL',
    organizer_phone VARCHAR(20) COMMENT '组织者电话',
    organizer_wechat VARCHAR(50) COMMENT '组织者微信',
    max_participants INT DEFAULT 30 COMMENT '最大参与人数',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    activity_type VARCHAR(50) COMMENT '活动类型',
    age_range VARCHAR(50) COMMENT '适合年龄范围',
    difficulty_level VARCHAR(20) DEFAULT '简单' COMMENT '难度等级',
    activity_status VARCHAR(20) DEFAULT '报名中' COMMENT '活动状态',
    cover_image VARCHAR(255) COMMENT '活动封面图片URL',
    poster_url VARCHAR(255) COMMENT '活动海报URL',
    route_id BIGINT COMMENT '关联路线ID',
    route_name VARCHAR(255) COMMENT '关联路线名称',
    route_image VARCHAR(255) COMMENT '路线图片URL',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '活动费用',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '货币类型',
    tags VARCHAR(500) COMMENT '活动标签(JSON格式)',
    requirements TEXT COMMENT '参与要求',
    equipment_list TEXT COMMENT '装备清单',
    insurance_info TEXT COMMENT '保险信息',
    refund_policy TEXT COMMENT '退款政策',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞次数',
    share_count INT DEFAULT 0 COMMENT '分享次数',
    recommend_flag BOOLEAN DEFAULT FALSE COMMENT '是否推荐',
    public_flag BOOLEAN DEFAULT TRUE COMMENT '是否公开',
    enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_organizer_id (organizer_id),
    INDEX idx_activity_time (activity_time),
    INDEX idx_city (city),
    INDEX idx_activity_type (activity_type),
    INDEX idx_activity_status (activity_status),
    INDEX idx_recommend_flag (recommend_flag),
    INDEX idx_enable_flag (enable_flag),
    INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';
```

### 2. 活动参与者表 (activity_participant)
```sql
CREATE TABLE IF NOT EXISTS activity_participant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '参与者用户ID',
    username VARCHAR(100) COMMENT '参与者姓名',
    phone VARCHAR(20) COMMENT '参与者电话',
    email VARCHAR(100) COMMENT '参与者邮箱',
    participant_count INT DEFAULT 1 COMMENT '参与人数',
    total_amount DECIMAL(10,2) COMMENT '支付金额',
    payment_status VARCHAR(20) DEFAULT '待支付' COMMENT '支付状态',
    join_status VARCHAR(20) DEFAULT '已报名' COMMENT '参与状态',
    special_requirements TEXT COMMENT '特殊要求',
    emergency_contact VARCHAR(100) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系人电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id),
    INDEX idx_payment_status (payment_status),
    INDEX idx_join_status (join_status),
    UNIQUE KEY uk_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动参与者表';
```

### 3. 活动评论表 (activity_comment)
```sql
CREATE TABLE IF NOT EXISTS activity_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '评论用户ID',
    username VARCHAR(100) COMMENT '评论用户姓名',
    user_avatar VARCHAR(255) COMMENT '用户头像',
    content TEXT NOT NULL COMMENT '评论内容',
    rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分(1-5分)',
    images VARCHAR(1000) COMMENT '评论图片(JSON格式)',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    reply_count INT DEFAULT 0 COMMENT '回复数',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID(用于回复)',
    enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_enable_flag (enable_flag),
    INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动评论表';
```

## 推荐活动显示逻辑

### 1. 推荐条件
- `recommend_flag = TRUE` - 设置为推荐活动
- `enable_flag = TRUE` - 活动已启用
- `del_flag = FALSE` - 活动未删除
- `public_flag = TRUE` - 活动公开可见
- `activity_status = '报名中'` - 活动正在报名中

### 2. 排序规则
- 按 `activity_time` 升序排列（时间最近的在前）
- 按 `view_count` 降序排列（浏览次数多的在前）
- 按 `current_participants` 降序排列（报名人数多的在前）

### 3. 显示数量
- 推荐活动栏最多显示 6 个活动
- 近期活动栏显示未来 7 天内的活动

## 前端显示字段映射

### 活动卡片显示字段
```javascript
{
  id: activity.id,
  title: activity.title,
  location: activity.location,
  time: activity.activity_time,
  img: activity.cover_image,
  organizer: {
    name: activity.organizer_name,
    avatar: activity.organizer_avatar,
    phone: activity.organizer_phone,
    wechat: activity.organizer_wechat
  },
  participants: {
    current: activity.current_participants,
    max: activity.max_participants,
    percentage: Math.round((activity.current_participants / activity.max_participants) * 100)
  },
  description: activity.description,
  ageRange: activity.age_range,
  activityType: activity.activity_type,
  status: activity.activity_status
}
```

## 示例数据

### 推荐活动示例
```sql
INSERT INTO activity (title, description, location, city, activity_time, end_time, organizer_id, organizer_name, organizer_phone, max_participants, current_participants, activity_type, age_range, difficulty_level, activity_status, cover_image, tags, requirements, view_count, recommend_flag, enable_flag) VALUES
('香山亲子徒步探索', '在专业向导带领下，探索森林的奥秘，学习植物知识，体验户外生存技能，培养孩子的观察力和环保意识。', '香山公园', '北京', '2025-01-25 09:00:00', '2025-01-25 16:00:00', 1, '张老师', '13800000001', 30, 28, '自然探索', '5-12岁', '简单', '报名中', 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400&h=300&fit=crop', '["亲子友好","自然科普","户外教育"]', '请携带足够的水和食物，穿着舒适的运动鞋，注意防晒。', 156, TRUE, TRUE),
('西湖文化亲子游', '融合西湖的自然美景和丰富的历史文化，沿途有多个互动点，孩子们可以通过游戏了解杭州的历史故事。', '西湖景区', '杭州', '2025-01-28 08:30:00', '2025-01-28 17:00:00', 1, '李老师', '13800000002', 25, 20, '历史文化', '7-12岁', '中等', '报名中', 'https://images.unsplash.com/photo-1517486808906-6ca8b3f04846?w=400&h=300&fit=crop', '["历史文化","风景优美","亲子互动"]', '请携带相机，穿着舒适的鞋子，准备一些零食。', 203, TRUE, TRUE);
```

## 后续开发建议

### 1. 后端开发
- 创建 `Activity` 实体类
- 创建 `ActivityController` 控制器
- 创建 `ActivityService` 服务类
- 实现活动CRUD操作
- 实现推荐活动查询接口

### 2. 前端开发
- 修改 `Activity.vue` 组件，从后端API获取数据
- 实现活动创建表单
- 实现活动详情页面
- 实现活动报名功能

### 3. 功能扩展
- 活动搜索和筛选
- 活动收藏功能
- 活动分享功能
- 活动评价系统
- 活动推荐算法优化
