-- 创建数据库
drop database if exists web01_user_db;
CREATE DATABASE IF NOT EXISTS web01_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE web01_user_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
  role VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色',
  email VARCHAR(100) COMMENT '邮箱',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建routee表
CREATE TABLE IF NOT EXISTS routee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL COMMENT 'safeFileName，供访问',
    display_name VARCHAR(255) NOT NULL COMMENT '原始文件名，供展示',
    xml_path VARCHAR(255) NOT NULL COMMENT 'KML文件路径',
    user_id BIGINT NOT NULL COMMENT '上传用户ID',
    username VARCHAR(50) COMMENT '上传用户名',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    difficulty VARCHAR(20) DEFAULT '简单' COMMENT '难度等级：简单/中等/困难',
    length DECIMAL(5,2) COMMENT '路线长度(公里)',
    season VARCHAR(50) COMMENT '适合月份：春季/夏季/秋季/冬季/全年',
    tags VARCHAR(500) COMMENT '路线标签(JSON格式)',
    description TEXT COMMENT '路线描述',
    thumbnail_url VARCHAR(255) COMMENT '缩略图URL',
    city VARCHAR(50) COMMENT '所在城市',
    rating DECIMAL(3,1) DEFAULT 5.0 COMMENT '评分',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    recommend_flag BOOLEAN DEFAULT FALSE COMMENT '是否推荐',
    enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    review_status VARCHAR(20) DEFAULT 'reviewing' COMMENT '审核状态：reviewing-审核中，approved-审核通过，rejected-审核拒绝'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路线表';

-- 插入示例路线数据
INSERT INTO routee (name, display_name, xml_path, user_id, username, upload_time, difficulty, length, season, tags, description, city, rating, view_count, recommend_flag, enable_flag) VALUES
('香山亲子徒步路线.kml', '香山亲子徒步路线', '/uploads/routes/香山亲子徒步路线.kml', 1, 'admin', NOW(), '简单', 3.5, '春季,秋季', '["亲子友好","自然科普","低难度"]', '这条路线特别适合亲子家庭，沿途有丰富的自然景观和休息点，孩子们可以观察各种植物和小动物，同时不会感到太疲惫。', '北京', 4.8, 156, TRUE, TRUE);

-- 创建活动表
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
    activity_type VARCHAR(50) COMMENT '活动类型：自然探索/历史文化/亲子游戏/户外运动/科普教育',
    age_range VARCHAR(50) COMMENT '适合年龄范围：3-6岁/7-12岁/13+岁',
    difficulty_level VARCHAR(20) DEFAULT '简单' COMMENT '难度等级：简单/中等/困难',
    activity_status VARCHAR(20) DEFAULT '报名中' COMMENT '活动状态：报名中/进行中/已结束/已取消',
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

-- 创建活动参与者表
CREATE TABLE IF NOT EXISTS activity_participant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '参与者用户ID',
    username VARCHAR(100) COMMENT '参与者姓名',
    phone VARCHAR(20) COMMENT '参与者电话',
    email VARCHAR(100) COMMENT '参与者邮箱',
    participant_count INT DEFAULT 1 COMMENT '参与人数',
    total_amount DECIMAL(10,2) COMMENT '支付金额',
    payment_status VARCHAR(20) DEFAULT '待支付' COMMENT '支付状态：待支付/已支付/已退款',
    join_status VARCHAR(20) DEFAULT '已报名' COMMENT '参与状态：已报名/已确认/已取消',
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

-- 创建活动评论表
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

-- 插入示例活动数据
INSERT INTO activity (title, description, location, city, activity_time, end_time, organizer_id, organizer_name, organizer_phone, max_participants, current_participants, activity_type, age_range, difficulty_level, activity_status, cover_image, tags, requirements, view_count, recommend_flag, enable_flag) VALUES
('香山亲子徒步探索', '在专业向导带领下，探索森林的奥秘，学习植物知识，体验户外生存技能，培养孩子的观察力和环保意识。', '香山公园', '北京', '2025-01-25 09:00:00', '2025-01-25 16:00:00', 1, '张老师', '13800000001', 30, 28, '自然探索', '5-12岁', '简单', '报名中', 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400&h=300&fit=crop', '["亲子友好","自然科普","户外教育"]', '请携带足够的水和食物，穿着舒适的运动鞋，注意防晒。', 156, TRUE, TRUE);

-- 创建source_video表
CREATE TABLE IF NOT EXISTS source_video (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  video_id VARCHAR(100) NOT NULL COMMENT '视频ID (VOD)',
  video_url VARCHAR(500) COMMENT '视频URL',
  video_cover VARCHAR(500) COMMENT '视频封面',
  file_type INT DEFAULT 0 COMMENT '文件类型 0:视频 1:音频',
  vertical_type INT DEFAULT 0 COMMENT '视频方向 0:横屏 1:竖屏',
  duration_ms INT DEFAULT 0 COMMENT '视频时长(ms)',
  width VARCHAR(20) COMMENT '视频宽',
  height VARCHAR(20) COMMENT '视频高',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  platform_openid VARCHAR(100) COMMENT '其它平台的用户openid',
  form_type INT DEFAULT 1 COMMENT '来源类型: 1:本平台 2:其它平台',
  INDEX idx_user_id (user_id),
  INDEX idx_video_id (video_id),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户上传的视频表';

-- 创建系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  param_key VARCHAR(100) NOT NULL UNIQUE COMMENT '参数键',
  param_value TEXT COMMENT '参数值',
  remark VARCHAR(500) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_param_key (param_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 创建预览视频表
CREATE TABLE IF NOT EXISTS preview_video (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  preview_name VARCHAR(255) COMMENT '预览视频名称',
  user_id BIGINT COMMENT '用户ID',
  video_template_id BIGINT COMMENT '关联模版id',
  vertical_type INT DEFAULT 0 COMMENT '视频方向 0:横屏 1:竖屏',
  video_id VARCHAR(100) COMMENT '视频id (vod)',
  video_url VARCHAR(500) COMMENT '视频url',
  video_cover VARCHAR(500) COMMENT '视频封面',
  duration_ms INT DEFAULT 0 COMMENT '视频时长(ms)',
  width VARCHAR(20) COMMENT '视频宽',
  height VARCHAR(20) COMMENT '视频高',
  merge_data TEXT COMMENT '对应的模版合成数据(json)',
  sort_index INT DEFAULT 0 COMMENT '排序',
  view_count INT DEFAULT 0 COMMENT '观看次数',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  remarks VARCHAR(500) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_video_template_id (video_template_id),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预览视频表';

-- 创建视频模板表
CREATE TABLE IF NOT EXISTS video_template (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  brand_id BIGINT COMMENT '关联品牌id',
  sights_id BIGINT COMMENT '关联景区id',
  template_name VARCHAR(255) COMMENT '模版名称',
  template_type INT DEFAULT 0 COMMENT '模版类型:0:景点模版 1:品牌模版 2:广告模版',
  vertical_type INT DEFAULT 0 COMMENT '模版视频方向 0:横屏 1:竖屏',
  time_line TEXT COMMENT '镜头数据json',
  video_params TEXT COMMENT '视频合成参数,json数据',
  filter_effect VARCHAR(100) COMMENT '滤镜数据',
  movie_effect_flag BOOLEAN DEFAULT FALSE COMMENT '是否使用特效:电影感',
  music_tag_id VARCHAR(100) COMMENT '音频所属的标签id',
  time_line_ms INT DEFAULT 0 COMMENT '镜头总长(ms)',
  user_video_count INT DEFAULT 0 COMMENT '用户视频数量',
  sys_video_count INT DEFAULT 0 COMMENT '素材视频数量',
  use_count INT DEFAULT 0 COMMENT '模版使用量',
  sort_index INT DEFAULT 0 COMMENT '排序',
  advanced_type INT DEFAULT 0 COMMENT '个性化设置:1:B端 2:C端 3:B,C端',
  remarks VARCHAR(500) COMMENT '备注',
  recommend_flag BOOLEAN DEFAULT FALSE COMMENT '是否推荐',
  public_flag BOOLEAN DEFAULT TRUE COMMENT '是否公共模版',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_brand_id (brand_id),
  INDEX idx_sights_id (sights_id),
  INDEX idx_template_type (template_type),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag),
  INDEX idx_recommend_flag (recommend_flag),
  INDEX idx_public_flag (public_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频模版表';

-- 创建合成视频表
CREATE TABLE IF NOT EXISTS merge_video (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT COMMENT '用户id',
  brand_id BIGINT COMMENT '品牌id',
  sights_id BIGINT COMMENT '景点id',
  video_template_id BIGINT COMMENT '使用的模版id',
  preview_video_id BIGINT COMMENT '使用的预览视频id,合成同款用到',
  merge_data TEXT COMMENT '合成视频数据(json),使用了哪些视频',
  merge_status INT DEFAULT 0 COMMENT '合成状态 1:成功 0:失败',
  merge_exec_ms VARCHAR(50) COMMENT '合成耗时(两条视频完成的时间),单位ms',
  merge_no VARCHAR(100) COMMENT '合成编号:用户点击一次合成可能会生成多个视频',
  merge_mode INT DEFAULT 0 COMMENT '合成模式:0:单个视频 1:精选模式 2:极速模式',
  merge_name VARCHAR(255) COMMENT '合成视频名称,用户可编辑',
  vertical_type INT DEFAULT 0 COMMENT '视频方向 0:横屏 1:竖屏',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  platform_openid VARCHAR(100) COMMENT '其它平台的用户openid',
  form_type INT DEFAULT 1 COMMENT '来源类型:1:本平台 2:其它平台',
  INDEX idx_user_id (user_id),
  INDEX idx_video_template_id (video_template_id),
  INDEX idx_preview_video_id (preview_video_id),
  INDEX idx_merge_status (merge_status),
  INDEX idx_merge_no (merge_no),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合成视频表';

-- 创建合成视频信息表
CREATE TABLE IF NOT EXISTS merge_video_info (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  merge_video_id BIGINT COMMENT '关联合成视频id',
  type INT DEFAULT 0 COMMENT '类型 : 0 无水印 1 有水印',
  media_title VARCHAR(255) COMMENT '媒体名称(vod回调)',
  media_id VARCHAR(100) COMMENT '媒体id(vod回调)',
  ice_media_id VARCHAR(100) COMMENT 'ice媒体id(智能媒体)',
  video_url VARCHAR(500) COMMENT '媒体地址(vod回调)',
  video_cover VARCHAR(500) COMMENT '媒体缩略图(vod回调)',
  video_ms VARCHAR(50) COMMENT '媒体时长(vod回调)',
  video_size INT COMMENT '媒体大小(vod回调)',
  merge_status INT DEFAULT 0 COMMENT '合成状态 1:成功 0:失败',
  view_count INT DEFAULT 0 COMMENT '观看次数',
  share_count INT DEFAULT 0 COMMENT '分享次数',
  download_count INT DEFAULT 0 COMMENT '下载次数',
  width VARCHAR(20) COMMENT '视频宽',
  height VARCHAR(20) COMMENT '视频高',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_merge_video_id (merge_video_id),
  INDEX idx_type (type),
  INDEX idx_merge_status (merge_status),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合成视频信息表';

-- 创建景点表
CREATE TABLE IF NOT EXISTS sights (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  sights_name VARCHAR(255) COMMENT '景点名称',
  city VARCHAR(100) COMMENT '城市',
  province VARCHAR(100) COMMENT '省份',
  address VARCHAR(500) COMMENT '详细地址',
  latitude DECIMAL(10, 8) COMMENT '纬度',
  longitude DECIMAL(11, 8) COMMENT '经度',
  description TEXT COMMENT '景点描述',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_city (city),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 创建品牌表
CREATE TABLE IF NOT EXISTS brand (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  brand_name VARCHAR(255) COMMENT '品牌名称',
  brand_logo VARCHAR(500) COMMENT '品牌logo',
  description TEXT COMMENT '品牌描述',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- 创建素材视频表
CREATE TABLE IF NOT EXISTS material_video (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  material_name VARCHAR(255) COMMENT '素材名称',
  user_id BIGINT COMMENT '用户ID',
  material_type INT DEFAULT 0 COMMENT '素材类型 0:视频 1:音频',
  vertical_type INT DEFAULT 0 COMMENT '视频方向 0:横屏 1:竖屏',
  video_id VARCHAR(100) COMMENT '视频id (vod)',
  video_url VARCHAR(500) COMMENT '视频url',
  video_cover VARCHAR(500) COMMENT '视频封面',
  duration_ms INT DEFAULT 0 COMMENT '视频时长(ms)',
  width VARCHAR(20) COMMENT '视频宽',
  height VARCHAR(20) COMMENT '视频高',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_material_type (material_type),
  INDEX idx_video_id (video_id),
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材视频表';

-- 插入系统配置数据
INSERT INTO sys_config (param_key, param_value, remark) VALUES 
('user_merge_max_count', '10', '用户每日合成次数限制'),
('order_integral_rebate', '10', '订单积分返利比例(%)'),
('merge_video_save_days', '30', '合成视频保存天数'),
('user_video_save_days', '7', '用户视频保存天数'),
('lite_env_version', '1.0.0', '小程序二维码版本');

-- 插入测试数据
INSERT INTO user (username, password, role, email) VALUES 
('admin', '$2b$12$enQ.pUnTcgFu8albnivEgepC6MpPnK.ufZcmvzlxnOPnGOtoeEy2y', 'admin', 'admin@example.com'),
('user', '$2b$12$enQ.pUnTcgFu8albnivEgepC6MpPnK.ufZcmvzlxnOPnGOtoeEy2y', 'user','test@example.com');
-- 密码都是：123456用bcrpt加密

-- 创建模板类型表
CREATE TABLE IF NOT EXISTS template_type (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  name VARCHAR(255) COMMENT '类型名称',
  description VARCHAR(500) COMMENT '类型描述',
  sort_index INT DEFAULT 0 COMMENT '排序',
  enable_flag BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  del_flag BOOLEAN DEFAULT FALSE COMMENT '是否删除',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  INDEX idx_enable_flag (enable_flag),
  INDEX idx_del_flag (del_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模板类型表';

-- 创建模板类型标签关联表
CREATE TABLE IF NOT EXISTS template_type_tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  template_type_id BIGINT COMMENT '模板类型ID',
  tag_id BIGINT COMMENT '标签ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_template_type_id (template_type_id),
  INDEX idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模板类型标签关联表';

-- 插入测试视频模板数据（包含完整参数）
INSERT INTO video_template (id, sights_id, brand_id, template_name, template_type, vertical_type, user_video_count, sys_video_count, time_line, video_params, filter_effect, movie_effect_flag, music_tag_id, time_line_ms, sort_index, advanced_type, recommend_flag, public_flag, enable_flag, del_flag, remarks) VALUES 
(1, 1, NULL, '故宫旅游模板', 0, 0, 1, 0, '[{"index":0,"materialType":"1","timeLength":5.0,"tips":"","videoType":0,"volume":1.0}]', '{"adaptMode":"Contain","quality":"high"}', 'm1', FALSE, '1', 5000, 0, 1, TRUE, TRUE, TRUE, FALSE, '故宫旅游宣传模板'),
(2, 2, NULL, '天安门广场模板', 0, 1, 2, 1, '[{"index":0,"materialType":"1","timeLength":5.0,"tips":"","videoType":0,"volume":1.0},{"index":1,"materialType":"2","timeLength":3.0,"tips":"","videoType":0,"volume":1.0}]', '{"adaptMode":"Contain","quality":"high"}', 'm2', FALSE, '1', 8000, 1, 1, TRUE, TRUE, TRUE, FALSE, '天安门广场宣传模板'),
(3, NULL, 1, '品牌宣传模板', 1, 0, 1, 0, '[{"index":0,"materialType":"1","timeLength":5.0,"tips":"","videoType":0,"volume":1.0}]', '{"adaptMode":"Contain","quality":"high"}', 'm1', FALSE, '1', 5000, 2, 1, TRUE, TRUE, TRUE, FALSE, '品牌宣传模板');

-- 插入测试模板类型数据
INSERT INTO template_type (id, name, description, sort_index, enable_flag, del_flag) VALUES 
(1, '景点模板', '适用于景点宣传的模板', 1, TRUE, FALSE),
(2, '品牌模板', '适用于品牌宣传的模板', 2, TRUE, FALSE),
(3, '广告模板', '适用于广告宣传的模板', 3, TRUE, FALSE);

-- 插入测试景点数据
INSERT INTO sights (id, sights_name, city, province, address, latitude, longitude, description, enable_flag, del_flag) VALUES 
(1, '故宫博物院', '北京', '北京市', '北京市东城区景山前街4号', 39.916527, 116.397128, '中国明清两代的皇家宫殿，世界上现存规模最大、保存最完整的木质结构古建筑之一', TRUE, FALSE),
(2, '天安门广场', '北京', '北京市', '北京市东城区天安门广场', 39.908823, 116.397470, '世界上最大的城市广场之一，是重要的旅游景点', TRUE, FALSE),
(3, '颐和园', '北京', '北京市', '北京市海淀区新建宫门路19号', 39.999983, 116.275544, '中国现存最大、保存最完整的皇家园林，被誉为"皇家园林博物馆"', TRUE, FALSE);

-- ========================================
-- 修复现有模板数据的SQL语句
-- 为缺少关键参数的模板添加默认值
-- ========================================

-- 1. 为缺少时间线数据的模板添加默认时间线
UPDATE video_template 
SET time_line = '[{"index":0,"materialType":"1","timeLength":5.0,"tips":"","videoType":0,"volume":1.0}]'
WHERE (time_line IS NULL OR time_line = '') 
AND del_flag = 0;

-- 2. 为缺少视频合成参数的模板添加默认参数
UPDATE video_template 
SET video_params = '{"adaptMode":"crop","quality":"high"}'
WHERE (video_params IS NULL OR video_params = '') 
AND del_flag = 0;

-- 3. 为缺少镜头总长的模板设置默认值
UPDATE video_template 
SET time_line_ms = 5000
WHERE (time_line_ms IS NULL OR time_line_ms = 0) 
AND del_flag = 0;

-- 4. 为缺少滤镜效果的模板设置默认值
UPDATE video_template 
SET filter_effect = 'm1'
WHERE (filter_effect IS NULL OR filter_effect = '') 
AND del_flag = 0;

-- 5. 为缺少电影感特效的模板设置默认值
UPDATE video_template 
SET movie_effect_flag = FALSE
WHERE movie_effect_flag IS NULL 
AND del_flag = 0;

-- 6. 为缺少音频标签ID的模板设置默认值
UPDATE video_template 
SET music_tag_id = '1'
WHERE (music_tag_id IS NULL OR music_tag_id = '') 
AND del_flag = 0;

-- 7. 为缺少排序索引的模板设置默认值
UPDATE video_template 
SET sort_index = 0
WHERE sort_index IS NULL 
AND del_flag = 0;

-- 8. 为缺少个性化设置的模板设置默认值
UPDATE video_template 
SET advanced_type = 1
WHERE advanced_type IS NULL 
AND del_flag = 0;

-- 9. 为缺少推荐标志的模板设置默认值
UPDATE video_template 
SET recommend_flag = TRUE
WHERE recommend_flag IS NULL 
AND del_flag = 0;

-- 10. 为缺少公共标志的模板设置默认值
UPDATE video_template 
SET public_flag = TRUE
WHERE public_flag IS NULL 
AND del_flag = 0;

-- 11. 为缺少启用标志的模板设置默认值
UPDATE video_template 
SET enable_flag = TRUE
WHERE enable_flag IS NULL 
AND del_flag = 0;

-- 12. 为缺少用户视频数量的模板设置默认值
UPDATE video_template 
SET user_video_count = 1
WHERE user_video_count IS NULL 
AND del_flag = 0;

-- 13. 为缺少素材视频数量的模板设置默认值
UPDATE video_template 
SET sys_video_count = 0
WHERE sys_video_count IS NULL 
AND del_flag = 0;

-- -- 验证修复结果
-- SELECT 
--     id,
--     template_name,
--     template_type,
--     vertical_type,
--     user_video_count,
--     sys_video_count,
--     CASE 
--         WHEN time_line IS NOT NULL AND time_line != '' THEN '✓'
--         ELSE '✗'
--     END as has_time_line,
--     CASE 
--         WHEN video_params IS NOT NULL AND video_params != '' THEN '✓'
--         ELSE '✗'
--     END as has_video_params,
--     CASE 
--         WHEN time_line_ms > 0 THEN '✓'
--         ELSE '✗'
--     END as has_time_line_ms,
--     CASE 
--         WHEN filter_effect IS NOT NULL AND filter_effect != '' THEN '✓'
--         ELSE '✗'
--     END as has_filter_effect,
--     CASE 
--         WHEN movie_effect_flag IS NOT NULL THEN '✓'
--         ELSE '✗'
--     END as has_movie_effect,
--     CASE 
--         WHEN music_tag_id IS NOT NULL AND music_tag_id != '' THEN '✓'
--         ELSE '✗'
--     END as has_music_tag,
--     recommend_flag,
--     public_flag,
--     enable_flag
-- FROM video_template 
-- WHERE del_flag = 0 
-- ORDER BY create_time DESC;

