-- 清理过期的合成记录SQL脚本
USE web01_user_db;

-- 查询超过30分钟的未完成合成任务
SELECT 
    'merge_video' as table_name,
    COUNT(*) as expired_count,
    '超过30分钟未完成的合成任务' as description
FROM merge_video 
WHERE merge_status = 0 
    AND del_flag = 0 
    AND create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE);

-- 查询相关的merge_video_info记录
SELECT 
    'merge_video_info' as table_name,
    COUNT(*) as related_count,
    '相关的视频信息记录' as description
FROM merge_video_info mvi
INNER JOIN merge_video mv ON mvi.merge_video_id = mv.id
WHERE mv.merge_status = 0 
    AND mv.del_flag = 0 
    AND mv.create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE)
    AND mvi.del_flag = 0;

-- 标记过期的合成记录为失败状态
UPDATE merge_video 
SET merge_status = 0, 
    update_time = NOW()
WHERE merge_status = 0 
    AND del_flag = 0 
    AND create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE);

-- 标记相关的视频信息记录为删除状态
UPDATE merge_video_info mvi
INNER JOIN merge_video mv ON mvi.merge_video_id = mv.id
SET mvi.del_flag = 1,
    mvi.update_time = NOW()
WHERE mv.merge_status = 0 
    AND mv.del_flag = 0 
    AND mv.create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE)
    AND mvi.del_flag = 0;

-- 显示清理结果
SELECT 
    '清理完成' as status,
    '已标记过期合成记录为失败状态' as message,
    NOW() as cleanup_time;
