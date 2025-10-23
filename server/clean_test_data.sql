-- 清理测试数据的SQL脚本
USE web01_user_db;

-- 删除预览视频中的测试数据
DELETE FROM preview_video WHERE video_id LIKE 'test_%' OR video_id LIKE 'your_real_vod_%';

-- 删除素材视频中的测试数据
DELETE FROM material_video WHERE video_id LIKE 'test_%' OR video_id LIKE 'your_real_vod_%';

-- 删除用户上传视频中的测试数据
DELETE FROM source_video WHERE video_id LIKE 'test_%' OR video_id LIKE 'your_real_vod_%';

-- 删除合成视频中的测试数据
DELETE FROM merge_video WHERE merge_name LIKE '%测试%' OR merge_name LIKE '%test%';

-- 删除合成视频信息中的测试数据
DELETE FROM merge_video_info WHERE media_id LIKE 'test_%' OR media_id LIKE 'your_real_vod_%';

-- 显示清理结果
SELECT 'preview_video' as table_name, COUNT(*) as remaining_count FROM preview_video
UNION ALL
SELECT 'material_video' as table_name, COUNT(*) as remaining_count FROM material_video
UNION ALL
SELECT 'source_video' as table_name, COUNT(*) as remaining_count FROM source_video
UNION ALL
SELECT 'merge_video' as table_name, COUNT(*) as remaining_count FROM merge_video
UNION ALL
SELECT 'merge_video_info' as table_name, COUNT(*) as remaining_count FROM merge_video_info; 