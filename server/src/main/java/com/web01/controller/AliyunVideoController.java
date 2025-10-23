package com.web01.controller;

import com.web01.common.R;
import com.web01.service.AliyunVodService;
import com.web01.service.ISourceVideoService;
import com.web01.entity.SourceVideo;
import com.web01.entity.MergeVideo;
import com.web01.entity.MergeVideoInfo;
import com.web01.mapper.MergeVideoMapper;
import com.web01.mapper.MergeVideoInfoMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import com.web01.entity.PreviewVideo;
import com.web01.entity.MaterialVideo;
import com.web01.mapper.PreviewVideoMapper;
import com.web01.mapper.MaterialVideoMapper;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;


@RestController
@RequestMapping("/api/aliyun-video")
@CrossOrigin(origins = "*")
public class AliyunVideoController {

    private static final Logger log = LoggerFactory.getLogger(AliyunVideoController.class);

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private AliyunVodService aliyunVodService;

    @Autowired
    private ISourceVideoService sourceVideoService;

    @Autowired
    private MergeVideoMapper mergeVideoMapper;

    @Autowired
    private MergeVideoInfoMapper mergeVideoInfoMapper;

    @Autowired
    private PreviewVideoMapper previewVideoMapper;

    @Autowired
    private MaterialVideoMapper materialVideoMapper;

    /**
     * 获取上传凭证
     */
    @PostMapping("/upload-auth")
    public R uploadAuth(@RequestBody Map<String, Object> body) {
        System.out.println("=== AliyunVideoController.uploadAuth() 被调用 ===");
        System.out.println("接收到的参数: " + body);

        try {
            Object fileTypeObj = body.get("fileType");
            Integer fileType = null;
            
            if (fileTypeObj == null) {
                fileType = 0; // 默认为视频
            } else if (fileTypeObj instanceof Integer) {
                fileType = (Integer) fileTypeObj;
            } else if (fileTypeObj instanceof String) {
                try {
                    fileType = Integer.parseInt((String) fileTypeObj);
                } catch (NumberFormatException e) {
                    fileType = 0; // 解析失败时默认为视频
                }
            } else {
                fileType = 0; // 其他类型默认为视频
            }

            System.out.println("处理后的fileType: " + fileType);
            System.out.println("准备调用 aliyunVodService.getUploadAuth()");

            // 调用阿里云VOD服务获取上传凭证
            Map<String, Object> result = aliyunVodService.getUploadAuth(fileType);

            System.out.println("aliyunVodService.getUploadAuth() 调用成功");
            System.out.println("返回结果: " + result);

            return R.ok().put("data", result);
        } catch (Exception e) {
            System.err.println("=== AliyunVideoController.uploadAuth() 发生异常 ===");
            e.printStackTrace();
            return R.error("获取上传凭证失败: " + e.getMessage());
        }
    }

    /**
     * 刷新上传凭证
     */
    @PostMapping("/refresh-upload-auth")
    public R refreshUploadAuth(@RequestBody Map<String, Object> body) {
        try {
            String videoId = (String) body.get("videoId");
            if (videoId == null) {
                return R.error("videoId不能为空");
            }

            // 调用阿里云VOD服务刷新上传凭证
            Map<String, Object> result = aliyunVodService.refreshUploadAuth(videoId);

            return R.ok().put("data", result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("刷新上传凭证失败: " + e.getMessage());
        }
    }

    /**
     * 注册视频素材
     */
    @PostMapping("/register-video")
    public R registerVideo(@RequestBody Map<String, Object> body, @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            String videoId = (String) body.get("videoId");
            String videoUrl = (String) body.get("videoUrl");
            Integer fileType = (Integer) body.get("fileType");
            Integer durationMs = (Integer) body.get("durationMs");
            String videoName = (String) body.get("videoName");

            if (videoId == null) {
                return R.error("videoId不能为空");
            }

            // 如果没有提供videoUrl，尝试从阿里云VOD获取播放地址
            if (videoUrl == null) {
                try {
                    Map<String, Object> videoInfo = aliyunVodService.getPlayInfo(videoId);
                    if (videoInfo != null && videoInfo.get("playInfoList") != null) {
                        java.util.List<Map<String, Object>> playInfoList = (java.util.List<Map<String, Object>>) videoInfo.get("playInfoList");
                        if (!playInfoList.isEmpty()) {
                            videoUrl = (String) playInfoList.get(0).get("playURL");
                        }
                    }
                } catch (Exception e) {
                    System.err.println("获取播放地址失败: " + e.getMessage());
                }
            }

            // 如果仍然没有videoUrl，使用默认格式
            if (videoUrl == null) {
                videoUrl = "https://vod.cn-shanghai.aliyuncs.com/" + videoId;
            }

            // 创建SourceVideo对象
            SourceVideo sourceVideo = new SourceVideo();
            sourceVideo.setUserId(Long.parseLong(userIdStr));
            sourceVideo.setVideoId(videoId);
            sourceVideo.setVideoUrl(videoUrl);
            sourceVideo.setFileType(fileType != null ? fileType : 0);
            sourceVideo.setDurationMs(durationMs != null ? durationMs : 0);
            sourceVideo.setEnableFlag(true);
            sourceVideo.setDelFlag(false);
            sourceVideo.setCreateTime(LocalDateTime.now());
            sourceVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = sourceVideoService.create(sourceVideo);

            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("videoId", videoId);
            data.put("videoUrl", videoUrl);
            data.put("fileName", videoName);

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("注册视频失败: " + e.getMessage());
        }
    }

    /**
     * 获取我的视频列表
     */
    @GetMapping("/my-videos")
    public R getMyVideos(@RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            Long userId = Long.parseLong(userIdStr);

            List<Map<String, Object>> videoList = new ArrayList<>();

            // 1. 查询用户直接上传的视频（source_video表）
            QueryWrapper<SourceVideo> sourceVideoQuery = new QueryWrapper<>();
            sourceVideoQuery.lambda()
                    .eq(SourceVideo::getUserId, userId)
                    .eq(SourceVideo::getEnableFlag, true)
                    .eq(SourceVideo::getDelFlag, false)
                    .orderByDesc(SourceVideo::getCreateTime);

            List<SourceVideo> sourceVideos = sourceVideoService.list(sourceVideoQuery);

            for (SourceVideo sourceVideo : sourceVideos) {
                Map<String, Object> video = new HashMap<>();
                video.put("id", sourceVideo.getId());
                video.put("title", "用户上传视频");
                video.put("url", sourceVideo.getVideoUrl());
                video.put("cover", sourceVideo.getVideoCover());
                video.put("duration", sourceVideo.getDurationMs());
                video.put("width", sourceVideo.getWidth());
                video.put("height", sourceVideo.getHeight());
                video.put("createTime", sourceVideo.getCreateTime());
                video.put("videoId", sourceVideo.getVideoId());
                video.put("type", "source"); // 标记为用户上传视频

                videoList.add(video);
            }

            // 2. 查询用户合成完成的视频（merge_video表）
            QueryWrapper<MergeVideo> mergeVideoQuery = new QueryWrapper<>();
            mergeVideoQuery.lambda()
                    .eq(MergeVideo::getUserId, userId)
                    .eq(MergeVideo::getMergeStatus, 1) // 合成成功的视频
                    .eq(MergeVideo::getDelFlag, false)
                    .orderByDesc(MergeVideo::getCreateTime);

            List<MergeVideo> mergeVideos = mergeVideoMapper.selectList(mergeVideoQuery);

            for (MergeVideo mergeVideo : mergeVideos) {
                // 查询对应的视频信息
                QueryWrapper<MergeVideoInfo> infoQuery = new QueryWrapper<>();
                infoQuery.lambda()
                        .eq(MergeVideoInfo::getMergeVideoId, mergeVideo.getId())
                        .eq(MergeVideoInfo::getMergeStatus, 1) // 合成成功的视频信息
                        .eq(MergeVideoInfo::getDelFlag, false);

                List<MergeVideoInfo> videoInfos = mergeVideoInfoMapper.selectList(infoQuery);

                for (MergeVideoInfo videoInfo : videoInfos) {
                    Map<String, Object> video = new HashMap<>();
                    video.put("id", videoInfo.getId());
                    video.put("title", mergeVideo.getMergeName() != null ? mergeVideo.getMergeName() : "合成视频");
                    video.put("url", videoInfo.getVideoUrl());
                    video.put("cover", videoInfo.getVideoCover());
                    video.put("duration", videoInfo.getVideoMs());
                    video.put("width", videoInfo.getWidth());
                    video.put("height", videoInfo.getHeight());
                    video.put("createTime", mergeVideo.getCreateTime());
                    video.put("mergeVideoId", mergeVideo.getId());
                    video.put("type", "merge"); // 标记为合成视频

                    videoList.add(video);
                }
            }

            // 按创建时间排序
            videoList.sort((a, b) -> {
                LocalDateTime timeA = (LocalDateTime) a.get("createTime");
                LocalDateTime timeB = (LocalDateTime) b.get("createTime");
                return timeB.compareTo(timeA); // 降序排列
            });

            return R.ok().put("data", videoList);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取视频列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户上传的原始视频列表
     */
    @GetMapping("/source-videos")
    public R getSourceVideos(@RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            Long userId = Long.parseLong(userIdStr);

            // 查询用户直接上传的视频（source_video表）
            QueryWrapper<SourceVideo> sourceVideoQuery = new QueryWrapper<>();
            sourceVideoQuery.lambda()
                    .eq(SourceVideo::getUserId, userId)
                    .eq(SourceVideo::getEnableFlag, true)
                    .eq(SourceVideo::getDelFlag, false)
                    .orderByDesc(SourceVideo::getCreateTime);

            List<SourceVideo> sourceVideos = sourceVideoService.list(sourceVideoQuery);

            List<Map<String, Object>> videoList = new ArrayList<>();
            for (SourceVideo sourceVideo : sourceVideos) {
                Map<String, Object> video = new HashMap<>();
                video.put("id", sourceVideo.getId());
                video.put("title", "用户上传视频");
                
                // 动态获取最新的播放URL
                String playUrl = null;
                try {
                    if (StrUtil.isNotEmpty(sourceVideo.getVideoId())) {
                        Map<String, Object> playInfo = aliyunVodService.getPlayInfo(sourceVideo.getVideoId());
                        if (playInfo != null && playInfo.get("playUrl") != null) {
                            playUrl = (String) playInfo.get("playUrl");
                            log.info("获取到最新播放URL: " + playUrl);
                        } else {
                            log.warn("无法获取播放URL，videoId: " + sourceVideo.getVideoId());
                        }
                    }
                } catch (Exception e) {
                    log.warn("获取视频播放URL失败，videoId: " + sourceVideo.getVideoId() + ", 错误: " + e.getMessage());
                }
                
                // 如果无法获取VOD播放URL，使用数据库中的URL作为备选
                if (StrUtil.isEmpty(playUrl)) {
                    playUrl = sourceVideo.getVideoUrl();
                    log.info("使用数据库中的URL作为备选: " + playUrl);
                }
                
                video.put("url", playUrl);
                video.put("cover", sourceVideo.getVideoCover());
                video.put("duration", sourceVideo.getDurationMs());
                video.put("width", sourceVideo.getWidth());
                video.put("height", sourceVideo.getHeight());
                video.put("createTime", sourceVideo.getCreateTime());
                video.put("videoId", sourceVideo.getVideoId());
                video.put("type", "source"); // 标记为用户上传视频

                videoList.add(video);
            }

            return R.ok().put("data", videoList);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取视频列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户合成视频列表
     */
    @GetMapping("/merge-videos")
    public R getMergeVideos(@RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            Long userId = Long.parseLong(userIdStr);

            // 查询用户合成完成的视频（merge_video表）
            QueryWrapper<MergeVideo> mergeVideoQuery = new QueryWrapper<>();
            mergeVideoQuery.lambda()
                    .eq(MergeVideo::getUserId, userId)
                    .eq(MergeVideo::getMergeStatus, 1) // 合成成功的视频
                    .eq(MergeVideo::getDelFlag, false)
                    .orderByDesc(MergeVideo::getCreateTime);

            List<MergeVideo> mergeVideos = mergeVideoMapper.selectList(mergeVideoQuery);

            List<Map<String, Object>> videoList = new ArrayList<>();
            for (MergeVideo mergeVideo : mergeVideos) {
                // 查询对应的视频信息
                QueryWrapper<MergeVideoInfo> infoQuery = new QueryWrapper<>();
                infoQuery.lambda()
                        .eq(MergeVideoInfo::getMergeVideoId, mergeVideo.getId())
                        .eq(MergeVideoInfo::getMergeStatus, 1) // 合成成功的视频信息
                        .eq(MergeVideoInfo::getDelFlag, false);

                List<MergeVideoInfo> videoInfos = mergeVideoInfoMapper.selectList(infoQuery);

                for (MergeVideoInfo videoInfo : videoInfos) {
                    Map<String, Object> video = new HashMap<>();
                    video.put("id", videoInfo.getId());
                    video.put("title", mergeVideo.getMergeName() != null ? mergeVideo.getMergeName() : "合成视频");
                    
                    // 直接使用数据库中的视频URL，ICE合成的视频URL是直接可用的
                    String playUrl = videoInfo.getVideoUrl();
                    if (StrUtil.isNotEmpty(playUrl)) {
                        log.info("使用数据库中的合成视频URL: " + playUrl);
                    } else {
                        log.warn("数据库中合成视频URL为空，mergeVideoId: " + mergeVideo.getId());
                    }
                    
                    video.put("url", playUrl);
                    video.put("cover", videoInfo.getVideoCover());
                    video.put("duration", videoInfo.getVideoMs());
                    video.put("width", videoInfo.getWidth());
                    video.put("height", videoInfo.getHeight());
                    video.put("createTime", mergeVideo.getCreateTime());
                    video.put("mergeVideoId", mergeVideo.getId());
                    video.put("type", "merge"); // 标记为合成视频

                    videoList.add(video);
                }
            }

            return R.ok().put("data", videoList);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取合成视频列表失败: " + e.getMessage());
        }
    }

    /**
     * 删除视频
     */
    @DeleteMapping("/delete-video")
    public R deleteVideo(@RequestBody Map<String, Object> body, @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            Long userId = Long.parseLong(userIdStr);
            Object videoIdObj = body.get("videoId");
            if (videoIdObj == null) {
                return R.error("videoId不能为空");
            }

            // 处理不同类型的videoId
            String videoId = null;
            Long recordId = null;
            
            if (videoIdObj instanceof String) {
                videoId = (String) videoIdObj;
            } else if (videoIdObj instanceof Integer) {
                recordId = Long.valueOf((Integer) videoIdObj);
            } else if (videoIdObj instanceof Long) {
                recordId = (Long) videoIdObj;
            } else {
                return R.error("videoId格式不正确");
            }

            // 如果提供了recordId，先查询对应的视频信息
            if (recordId != null) {
                log.info("尝试删除视频，recordId: {}, userId: {}", recordId, userId);
                
                // 先尝试查询合成视频信息
                MergeVideoInfo videoInfo = mergeVideoInfoMapper.selectById(recordId);
                if (videoInfo != null) {
                    log.info("找到合成视频信息: {}", videoInfo);
                    // 验证权限：确保只能删除自己的视频
                    MergeVideo mergeVideo = mergeVideoMapper.selectById(videoInfo.getMergeVideoId());
                    if (mergeVideo != null && mergeVideo.getUserId().equals(userId)) {
                        log.info("权限验证通过，开始删除合成视频");
                        // 逻辑删除合成视频信息
                        MergeVideoInfo updateInfo = new MergeVideoInfo();
                        updateInfo.setId(videoInfo.getId());
                        updateInfo.setDelFlag(true);
                        mergeVideoInfoMapper.updateById(updateInfo);

                        // 检查是否还有其他视频信息，如果没有则删除主合成记录
                        QueryWrapper<MergeVideoInfo> remainingQuery = new QueryWrapper<>();
                        remainingQuery.lambda()
                                .eq(MergeVideoInfo::getMergeVideoId, videoInfo.getMergeVideoId())
                                .eq(MergeVideoInfo::getDelFlag, false);

                        Long remainingCount = mergeVideoInfoMapper.selectCount(remainingQuery);
                        log.info("剩余视频信息数量: {}", remainingCount);
                        if (remainingCount == 0) {
                            // 删除主合成记录
                            MergeVideo updateMerge = new MergeVideo();
                            updateMerge.setId(videoInfo.getMergeVideoId());
                            updateMerge.setDelFlag(true);
                            mergeVideoMapper.updateById(updateMerge);
                            log.info("删除主合成记录");
                        }

                        return R.ok("视频删除成功");
                    } else {
                        log.warn("权限验证失败，mergeVideo: {}, userId: {}", mergeVideo, userId);
                        return R.error("无权限删除此视频");
                    }
                }

                // 如果不是合成视频，尝试查询用户上传的视频
                log.info("尝试查询用户上传视频，recordId: {}, userId: {}", recordId, userId);
                SourceVideo sourceVideo = sourceVideoService.getById(recordId);
                log.info("查询结果: {}", sourceVideo);
                
                if (sourceVideo != null && sourceVideo.getUserId().equals(userId)) {
                    log.info("找到用户上传视频: {}", sourceVideo);
                    log.info("视频当前状态 - delFlag: {}, enableFlag: {}", sourceVideo.getDelFlag(), sourceVideo.getEnableFlag());
                    
                    try {
                        // 删除阿里云VOD中的视频
                        aliyunVodService.deleteVideo(sourceVideo.getVideoId());
                        log.info("阿里云VOD视频删除成功: {}", sourceVideo.getVideoId());
                    } catch (Exception e) {
                        log.warn("阿里云VOD视频删除失败: {}, 错误: {}", sourceVideo.getVideoId(), e.getMessage());
                        // 继续删除数据库记录
                    }
                    
                    // 逻辑删除数据库中的记录
                    log.info("开始逻辑删除数据库记录，ID: {}", sourceVideo.getId());
                    sourceVideo.setDelFlag(true);
                    sourceVideo.setUpdateTime(LocalDateTime.now());
                    log.info("设置删除标志后的视频对象: {}", sourceVideo);
                    
                    boolean updateResult = sourceVideoService.updateById(sourceVideo);
                    log.info("数据库记录删除结果: {}, 记录ID: {}", updateResult, sourceVideo.getId());
                    
                    if (!updateResult) {
                        log.error("数据库记录删除失败，记录ID: {}", sourceVideo.getId());
                        return R.error("数据库记录删除失败");
                    }
                    
                    // 验证删除结果
                    SourceVideo verifyVideo = sourceVideoService.getById(recordId);
                    log.info("删除后验证结果: {}", verifyVideo);
                    if (verifyVideo != null && verifyVideo.getDelFlag()) {
                        log.info("删除验证成功，delFlag已设置为true");
                    } else {
                        log.error("删除验证失败，delFlag未正确设置");
                    }

                    return R.ok("视频删除成功");
                } else {
                    log.warn("未找到视频或权限不足，sourceVideo: {}, userId: {}", sourceVideo, userId);
                    return R.error("无权限删除此视频或视频不存在");
                }
            }

            // 如果提供了videoId（字符串），直接删除
            if (videoId != null) {
                // 删除阿里云VOD中的视频
                aliyunVodService.deleteVideo(videoId);

                // 删除数据库中的记录
                sourceVideoService.delete(videoId);

                return R.ok("视频删除成功");
            }

            return R.error("未找到要删除的视频");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("删除视频失败: " + e.getMessage());
        }
    }

    /**
     * 删除预览视频
     */
    @DeleteMapping("/delete-preview-video")
    public R deletePreviewVideo(@RequestBody Map<String, Object> body, @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            Long userId = Long.parseLong(userIdStr);
            Object idObj = body.get("id");
            if (idObj == null) {
                return R.error("视频ID不能为空");
            }

            Long videoId = null;
            if (idObj instanceof Integer) {
                videoId = Long.valueOf((Integer) idObj);
            } else if (idObj instanceof Long) {
                videoId = (Long) idObj;
            } else {
                return R.error("视频ID格式不正确");
            }

            log.info("尝试删除预览视频，ID: {}, userId: {}", videoId, userId);
            
            // 查询预览视频信息
            PreviewVideo previewVideo = previewVideoMapper.selectById(videoId);
            if (previewVideo == null) {
                return R.error("视频不存在");
            }

            // 验证权限：确保只能删除自己的视频
            if (!previewVideo.getUserId().equals(userId)) {
                log.warn("权限验证失败，previewVideo: {}, userId: {}", previewVideo, userId);
                return R.error("无权限删除此视频");
            }

            try {
                // 删除阿里云VOD中的视频
                aliyunVodService.deleteVideo(previewVideo.getVideoId());
                log.info("阿里云VOD视频删除成功: {}", previewVideo.getVideoId());
            } catch (Exception e) {
                log.warn("阿里云VOD视频删除失败: {}, 错误: {}", previewVideo.getVideoId(), e.getMessage());
                // 继续删除数据库记录
            }
            
            // 逻辑删除数据库中的记录
            PreviewVideo updatePreview = new PreviewVideo();
            updatePreview.setId(previewVideo.getId());
            updatePreview.setDelFlag(true);
            previewVideoMapper.updateById(updatePreview);
            log.info("预览视频数据库记录删除成功");

            return R.ok("预览视频删除成功");
        } catch (Exception e) {
            log.error("删除预览视频失败", e);
            return R.error("删除预览视频失败: " + e.getMessage());
        }
    }

    /**
     * 删除素材视频
     */
    @DeleteMapping("/delete-material-video")
    public R deleteMaterialVideo(@RequestBody Map<String, Object> body, @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            Long userId = Long.parseLong(userIdStr);
            Object idObj = body.get("id");
            if (idObj == null) {
                return R.error("视频ID不能为空");
            }

            Long videoId = null;
            if (idObj instanceof Integer) {
                videoId = Long.valueOf((Integer) idObj);
            } else if (idObj instanceof Long) {
                videoId = (Long) idObj;
            } else {
                return R.error("视频ID格式不正确");
            }

            log.info("尝试删除素材视频，ID: {}, userId: {}", videoId, userId);
            
            // 查询素材视频信息
            MaterialVideo materialVideo = materialVideoMapper.selectById(videoId);
            if (materialVideo == null) {
                return R.error("视频不存在");
            }

            // 验证权限：确保只能删除自己的视频
            if (!materialVideo.getUserId().equals(userId)) {
                log.warn("权限验证失败，materialVideo: {}, userId: {}", materialVideo, userId);
                return R.error("无权限删除此视频");
            }

            try {
                // 删除阿里云VOD中的视频
                aliyunVodService.deleteVideo(materialVideo.getVideoId());
                log.info("阿里云VOD视频删除成功: {}", materialVideo.getVideoId());
            } catch (Exception e) {
                log.warn("阿里云VOD视频删除失败: {}, 错误: {}", materialVideo.getVideoId(), e.getMessage());
                // 继续删除数据库记录
            }
            
            // 逻辑删除数据库中的记录
            MaterialVideo updateMaterial = new MaterialVideo();
            updateMaterial.setId(materialVideo.getId());
            updateMaterial.setDelFlag(true);
            materialVideoMapper.updateById(updateMaterial);
            log.info("素材视频数据库记录删除成功");

            return R.ok("素材视频删除成功");
        } catch (Exception e) {
            log.error("删除素材视频失败", e);
            return R.error("删除素材视频失败: " + e.getMessage());
        }
    }

    /**
     * 获取视频播放信息
     */
    @PostMapping("/play-info")
    public R getPlayInfo(@RequestBody Map<String, Object> body) {
        try {
            String videoId = (String) body.get("videoId");
            if (videoId == null) {
                return R.error("videoId不能为空");
            }

            log.info("尝试获取视频播放信息，videoId: " + videoId);
            // 调用阿里云VOD服务获取播放信息
            Map<String, Object> result = aliyunVodService.getPlayInfo(videoId);
            log.info("获取播放信息成功: " + result);
            return R.ok().put("data", result);
        } catch (Exception e) {
            log.error("获取播放信息失败: " + e.getMessage(), e);
            return R.error("获取播放信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取视频播放凭证
     */
    @PostMapping("/play-auth")
    public R getPlayAuth(@RequestBody Map<String, Object> body) {
        try {
            String videoId = (String) body.get("videoId");
            if (videoId == null) {
                return R.error("videoId不能为空");
            }

            // 调用阿里云VOD服务获取播放凭证
            Map<String, Object> result = aliyunVodService.getVideoPlayAuth(videoId);

            return R.ok().put("data", result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取播放凭证失败: " + e.getMessage());
        }
    }

    /**
     * 代理上传到阿里云VOD
     */
    @PostMapping("/upload-vod")
    public R uploadVod(@RequestParam("file") MultipartFile file,
                       @RequestParam("uploadAuth") String uploadAuth,
                       @RequestParam("uploadAddress") String uploadAddress,
                       @RequestParam("videoId") String videoId,
                       @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 解析上传地址
            String uploadAddressJson = new String(java.util.Base64.getDecoder().decode(uploadAddress));
            Map<String, Object> uploadAddressObj = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(uploadAddressJson, Map.class);

            String endpoint = (String) uploadAddressObj.get("Endpoint");
            String bucketName = (String) uploadAddressObj.get("Bucket");
            String objectKey = (String) uploadAddressObj.get("FileName");

            System.out.println("解析的上传地址信息: " + uploadAddressObj);

            // 解析上传凭证
            String uploadAuthJson = new String(java.util.Base64.getDecoder().decode(uploadAuth));
            System.out.println("原始上传凭证JSON: " + uploadAuthJson);

            Map<String, Object> uploadAuthObj = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(uploadAuthJson, Map.class);

            System.out.println("解析的上传凭证信息: " + uploadAuthObj);
            System.out.println("上传凭证字段详情:");
            for (Map.Entry<String, Object> entry : uploadAuthObj.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            }

            // 生成Policy
            String accessKeyId = (String) uploadAuthObj.get("AccessKeyId");
            String accessKeySecret = (String) uploadAuthObj.get("AccessKeySecret");
            String securityToken = (String) uploadAuthObj.get("SecurityToken");

            // 创建Policy JSON
            Map<String, Object> policyMap = new HashMap<>();
            policyMap.put("expiration", (String) uploadAuthObj.get("ExpireUTCTime"));

            List<List<Object>> conditions = new ArrayList<>();
            // 添加bucket条件
            List<Object> bucketCondition = new ArrayList<>();
            bucketCondition.add("eq");
            bucketCondition.add("$bucket");
            bucketCondition.add(bucketName);
            conditions.add(bucketCondition);

            // 添加key条件
            List<Object> keyCondition = new ArrayList<>();
            keyCondition.add("eq");
            keyCondition.add("$key");
            keyCondition.add(objectKey);
            conditions.add(keyCondition);

            // 添加文件大小条件（最大100MB）
            List<Object> sizeCondition = new ArrayList<>();
            sizeCondition.add("content-length-range");
            sizeCondition.add(0);
            sizeCondition.add(104857600); // 100MB
            conditions.add(sizeCondition);

            policyMap.put("conditions", conditions);

            // 将Policy转换为JSON并Base64编码
            String policyJson = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(policyMap);
            String policyBase64 = java.util.Base64.getEncoder().encodeToString(policyJson.getBytes("UTF-8"));

            // 使用AccessKeySecret对Policy进行签名
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA1");
            javax.crypto.spec.SecretKeySpec secretKeySpec = new javax.crypto.spec.SecretKeySpec(accessKeySecret.getBytes("UTF-8"), "HmacSHA1");
            mac.init(secretKeySpec);
            byte[] signatureBytes = mac.doFinal(policyBase64.getBytes("UTF-8"));
            String signature = java.util.Base64.getEncoder().encodeToString(signatureBytes);

            System.out.println("生成的Policy: " + policyJson);
            System.out.println("生成的Policy Base64: " + policyBase64);
            System.out.println("生成的Signature: " + signature);

            // 构建上传表单数据
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("key", objectKey);
            body.add("OSSAccessKeyId", accessKeyId);
            body.add("policy", policyBase64);
            body.add("signature", signature);
            body.add("x-oss-security-token", securityToken);
            body.add("success_action_status", "200");

            // 添加文件，注意字段名必须是"file"
            body.add("file", new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            });

            System.out.println("构建的表单数据字段:");
            System.out.println("- key: " + objectKey);
            System.out.println("- OSSAccessKeyId: " + accessKeyId);
            System.out.println("- policy: " + policyBase64);
            System.out.println("- signature: " + signature);
            System.out.println("- x-oss-security-token: " + securityToken);

            // 上传到OSS
            RestTemplate restTemplate = new RestTemplate();
            // 使用正确的OSS域名格式：bucket.endpoint
            String uploadUrl = "https://" + bucketName + "." + endpoint.replace("https://", "");

            HttpEntity<MultiValueMap<String, Object>> requestEntity =
                new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(uploadUrl, requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                // 刷新上传凭证
                aliyunVodService.refreshUploadAuth(videoId);

                // 获取VOD播放地址而不是OSS地址
                String playUrl = "https://outin-9f7c1c27a55c11ef8e5700163e14b095.oss-cn-shanghai.aliyuncs.com/" + objectKey;
                
                // 注意：这里返回的是OSS地址，但实际使用时需要通过VOD API获取播放地址
                // 或者配置OSS bucket为公开读取权限
                
                Map<String, Object> data = new HashMap<>();
                data.put("videoId", videoId);
                data.put("url", playUrl);
                data.put("ossUrl", "https://" + bucketName + "." + endpoint.replace("https://", "") + "/" + objectKey);

                return R.ok().put("data", data);
            } else {
                return R.error("上传失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("上传失败: " + e.getMessage());
        }
    }



    /**
     * 获取VOD播放地址
     */
    @PostMapping("/get-play-url")
    public R getPlayUrl(@RequestBody Map<String, Object> body) {
        try {
            String videoId = (String) body.get("videoId");
            if (videoId == null) {
                return R.error("videoId不能为空");
            }

            // 调用阿里云VOD服务获取原始视频文件信息
            Map<String, Object> result = aliyunVodService.getMezzanineInfo(videoId);

            return R.ok().put("data", result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取播放地址失败: " + e.getMessage());
        }
    }

    /**
     * 获取ICE合成视频的URL
     */
    @PostMapping("/get-ice-video-url")
    public R getIceVideoUrl(@RequestBody Map<String, Object> body) {
        try {
            String jobId = (String) body.get("jobId");
            if (jobId == null || jobId.isEmpty()) {
                return R.error("jobId不能为空");
            }

            // 调用阿里云ICE服务获取合成视频URL
            Map<String, Object> result = aliyunVodService.getIceVideoUrl(jobId);

            return R.ok().put("data", result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取ICE合成视频URL失败: " + e.getMessage());
        }
    }

    /**
     * 保存视频到个人中心
     */
    @PostMapping("/save-video")
    public R saveVideo(@RequestBody Map<String, Object> body, @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            String url = (String) body.get("url");
            String title = (String) body.get("title");
            String username = (String) body.get("username");

            if (url == null) {
                return R.error("视频URL不能为空");
            }

            // 创建SourceVideo对象
            SourceVideo sourceVideo = new SourceVideo();
            sourceVideo.setUserId(Long.parseLong(userIdStr));
            sourceVideo.setVideoId("saved_" + System.currentTimeMillis());
            sourceVideo.setVideoUrl(url);
            sourceVideo.setFileType(0); // 视频
            sourceVideo.setDurationMs(0);
            sourceVideo.setEnableFlag(true);
            sourceVideo.setDelFlag(false);
            sourceVideo.setCreateTime(LocalDateTime.now());
            sourceVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = sourceVideoService.create(sourceVideo);

            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("url", url);
            data.put("title", title);

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("保存视频失败: " + e.getMessage());
        }
    }

    /**
     * 统一上传接口 - 预览视频
     */
    @PostMapping("/upload-preview-video")
    public R uploadPreviewVideo(@RequestParam("file") MultipartFile file,
                               @RequestParam("previewName") String previewName,
                               @RequestParam("videoTemplateId") Long videoTemplateId,
                               @RequestParam(value = "verticalType", defaultValue = "0") Integer verticalType,
                               @RequestParam(value = "remarks", required = false) String remarks,
                               @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 上传到阿里云VOD
            Map<String, Object> uploadResult = aliyunVodService.uploadVideo(file);
            String videoId = (String) uploadResult.get("videoId");
            
            // 获取视频信息
            Map<String, Object> videoInfo = aliyunVodService.getMezzanineInfo(videoId);
            
            // 创建预览视频对象
            PreviewVideo previewVideo = new PreviewVideo();
            previewVideo.setPreviewName(previewName);
            previewVideo.setUserId(Long.parseLong(userIdStr));
            previewVideo.setVideoTemplateId(videoTemplateId);
            previewVideo.setVerticalType(verticalType);
            previewVideo.setVideoId(videoId);
            previewVideo.setVideoUrl((String) videoInfo.get("fileURL"));
            previewVideo.setVideoCover((String) videoInfo.get("coverURL"));
            
            // 处理duration字段，可能是Double、Integer或String类型
            Object durationObj = videoInfo.get("duration");
            Integer durationMs = null;
            if (durationObj instanceof Double) {
                durationMs = ((Double) durationObj).intValue();
            } else if (durationObj instanceof Integer) {
                durationMs = (Integer) durationObj;
            } else if (durationObj instanceof String) {
                String durationStr = (String) durationObj;
                try {
                    // 如果是浮点数字符串，先转换为Double再转为Integer
                    if (durationStr.contains(".")) {
                        durationMs = (int) Double.parseDouble(durationStr);
                    } else {
                        durationMs = Integer.parseInt(durationStr);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无法解析duration字段: {}", durationStr);
                    durationMs = 0; // 设置默认值
                }
            }
            previewVideo.setDurationMs(durationMs);
            
            previewVideo.setWidth(String.valueOf(videoInfo.get("width")));
            previewVideo.setHeight(String.valueOf(videoInfo.get("height")));
            previewVideo.setRemarks(remarks);
            previewVideo.setEnableFlag(true);
            previewVideo.setDelFlag(false);
            previewVideo.setCreateTime(LocalDateTime.now());
            previewVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = (long) previewVideoMapper.insert(previewVideo);

            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("videoId", videoId);
            data.put("videoUrl", previewVideo.getVideoUrl());
            data.put("previewName", previewName);

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("上传预览视频失败: " + e.getMessage());
        }
    }

    /**
     * 统一上传接口 - 素材视频
     */
    @PostMapping("/upload-material-video")
    public R uploadMaterialVideo(@RequestParam("file") MultipartFile file,
                                @RequestParam("materialName") String materialName,
                                @RequestParam("materialType") Integer materialType,
                                @RequestParam(value = "verticalType", defaultValue = "0") Integer verticalType,
                                @RequestParam(value = "tagIds", required = false) String tagIds,
                                @RequestParam(value = "sightsId", required = false) Long sightsId,
                                @RequestParam(value = "brandId", required = false) Long brandId,
                                @RequestParam(value = "remarks", required = false) String remarks,
                                @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 上传到阿里云VOD
            Map<String, Object> uploadResult = aliyunVodService.uploadVideo(file);
            String videoId = (String) uploadResult.get("videoId");
            
            // 获取视频信息
            Map<String, Object> videoInfo = aliyunVodService.getMezzanineInfo(videoId);
            
            // 创建素材视频对象
            MaterialVideo materialVideo = new MaterialVideo();
            materialVideo.setMaterialName(materialName);
            materialVideo.setUserId(Long.parseLong(userIdStr));
            materialVideo.setMaterialType(materialType); // 0:视频 1:音频
            materialVideo.setVerticalType(verticalType);
            materialVideo.setVideoId(videoId);
            materialVideo.setVideoUrl((String) videoInfo.get("fileURL"));
            materialVideo.setVideoCover((String) videoInfo.get("coverURL"));
            
            // 处理duration字段，可能是Double、Integer或String类型
            Object durationObj = videoInfo.get("duration");
            Integer durationMs = null;
            if (durationObj instanceof Double) {
                durationMs = ((Double) durationObj).intValue();
            } else if (durationObj instanceof Integer) {
                durationMs = (Integer) durationObj;
            } else if (durationObj instanceof String) {
                String durationStr = (String) durationObj;
                try {
                    // 如果是浮点数字符串，先转换为Double再转为Integer
                    if (durationStr.contains(".")) {
                        durationMs = (int) Double.parseDouble(durationStr);
                    } else {
                        durationMs = Integer.parseInt(durationStr);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无法解析duration字段: {}", durationStr);
                    durationMs = 0; // 设置默认值
                }
            }
            materialVideo.setDurationMs(durationMs);
            
            materialVideo.setWidth(String.valueOf(videoInfo.get("width")));
            materialVideo.setHeight(String.valueOf(videoInfo.get("height")));
            materialVideo.setEnableFlag(true);
            materialVideo.setDelFlag(false);
            materialVideo.setCreateTime(LocalDateTime.now());
            materialVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = (long) materialVideoMapper.insert(materialVideo);

            // 如果有标签，保存标签关联
            if (StrUtil.isNotEmpty(tagIds)) {
                // 这里可以添加标签关联逻辑
                log.info("素材视频标签: {}", tagIds);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("videoId", videoId);
            data.put("videoUrl", materialVideo.getVideoUrl());
            data.put("materialName", materialName);

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("上传素材视频失败: " + e.getMessage());
        }
    }

    /**
     * 注册素材视频到数据库
     */
    @PostMapping("/register-material-video")
    public R registerMaterialVideo(@RequestParam("file") MultipartFile file,
                                 @RequestParam("materialName") String materialName,
                                 @RequestParam("materialType") Integer materialType,
                                 @RequestParam(value = "verticalType", defaultValue = "0") Integer verticalType,
                                 @RequestParam(value = "tagIds", required = false) String tagIds,
                                 @RequestParam(value = "sightsId", required = false) Long sightsId,
                                 @RequestParam(value = "brandId", required = false) Long brandId,
                                 @RequestParam(value = "remarks", required = false) String remarks,
                                 @RequestParam("videoId") String videoId,
                                 @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 获取视频信息
            Map<String, Object> videoInfo = aliyunVodService.getMezzanineInfo(videoId);
            
            // 优先使用VOD播放URL，如果没有则使用原始文件URL
            String videoUrl = (String) videoInfo.get("playURL");
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = (String) videoInfo.get("fileURL");
                log.info("VOD播放URL为空，使用原始文件URL: {}", videoUrl);
            } else {
                log.info("使用VOD播放URL: {}", videoUrl);
            }
            
            // 创建素材视频对象
            MaterialVideo materialVideo = new MaterialVideo();
            materialVideo.setMaterialName(materialName);
            materialVideo.setUserId(Long.parseLong(userIdStr));
            materialVideo.setMaterialType(materialType); // 0:视频 1:音频
            materialVideo.setVerticalType(verticalType);
            materialVideo.setVideoId(videoId);
            materialVideo.setVideoUrl(videoUrl);
            materialVideo.setVideoCover((String) videoInfo.get("coverURL"));
            
            // 处理duration字段，可能是Double、Integer或String类型
            Object durationObj = videoInfo.get("duration");
            Integer durationMs = null;
            if (durationObj instanceof Double) {
                durationMs = ((Double) durationObj).intValue();
            } else if (durationObj instanceof Integer) {
                durationMs = (Integer) durationObj;
            } else if (durationObj instanceof String) {
                String durationStr = (String) durationObj;
                try {
                    // 如果是浮点数字符串，先转换为Double再转为Integer
                    if (durationStr.contains(".")) {
                        durationMs = (int) Double.parseDouble(durationStr);
                    } else {
                        durationMs = Integer.parseInt(durationStr);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无法解析duration字段: {}", durationStr);
                    durationMs = 0; // 设置默认值
                }
            }
            materialVideo.setDurationMs(durationMs);
            
            materialVideo.setWidth(String.valueOf(videoInfo.get("width")));
            materialVideo.setHeight(String.valueOf(videoInfo.get("height")));
            materialVideo.setEnableFlag(true);
            materialVideo.setDelFlag(false);
            materialVideo.setCreateTime(LocalDateTime.now());
            materialVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = (long) materialVideoMapper.insert(materialVideo);

            // 如果有标签，保存标签关联
            if (StrUtil.isNotEmpty(tagIds)) {
                // 这里可以添加标签关联逻辑
                log.info("素材视频标签: {}", tagIds);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("videoId", videoId);
            data.put("videoUrl", materialVideo.getVideoUrl());
            data.put("materialName", materialName);

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("注册素材视频失败: " + e.getMessage());
        }
    }

    /**
     * 注册预览视频到数据库
     */
    @PostMapping("/register-preview-video")
    public R registerPreviewVideo(@RequestParam("file") MultipartFile file,
                                @RequestParam("previewName") String previewName,
                                @RequestParam(value = "videoTemplateId", required = false) Long videoTemplateId,
                                @RequestParam(value = "verticalType", defaultValue = "0") Integer verticalType,
                                @RequestParam(value = "remarks", required = false) String remarks,
                                @RequestParam("videoId") String videoId,
                                @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 获取视频信息
            Map<String, Object> videoInfo = aliyunVodService.getMezzanineInfo(videoId);
            
            // 优先使用VOD播放URL，如果没有则使用原始文件URL
            String videoUrl = (String) videoInfo.get("playURL");
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = (String) videoInfo.get("fileURL");
                log.info("VOD播放URL为空，使用原始文件URL: {}", videoUrl);
            } else {
                log.info("使用VOD播放URL: {}", videoUrl);
            }
            
            // 创建预览视频对象
            PreviewVideo previewVideo = new PreviewVideo();
            previewVideo.setPreviewName(previewName);
            previewVideo.setUserId(Long.parseLong(userIdStr));
            if (videoTemplateId != null) {
                previewVideo.setVideoTemplateId(videoTemplateId);
            }
            previewVideo.setVerticalType(verticalType);
            previewVideo.setVideoId(videoId);
            previewVideo.setVideoUrl(videoUrl);
            previewVideo.setVideoCover((String) videoInfo.get("coverURL"));
            
            // 处理duration字段，可能是Double、Integer或String类型
            Object durationObj = videoInfo.get("duration");
            Integer durationMs = null;
            if (durationObj instanceof Double) {
                durationMs = ((Double) durationObj).intValue();
            } else if (durationObj instanceof Integer) {
                durationMs = (Integer) durationObj;
            } else if (durationObj instanceof String) {
                String durationStr = (String) durationObj;
                try {
                    // 如果是浮点数字符串，先转换为Double再转为Integer
                    if (durationStr.contains(".")) {
                        durationMs = (int) Double.parseDouble(durationStr);
                    } else {
                        durationMs = Integer.parseInt(durationStr);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无法解析duration字段: {}", durationStr);
                    durationMs = 0; // 设置默认值
                }
            }
            previewVideo.setDurationMs(durationMs);
            
            previewVideo.setWidth(String.valueOf(videoInfo.get("width")));
            previewVideo.setHeight(String.valueOf(videoInfo.get("height")));
            previewVideo.setRemarks(remarks);
            previewVideo.setEnableFlag(true);
            previewVideo.setDelFlag(false);
            previewVideo.setCreateTime(LocalDateTime.now());
            previewVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = (long) previewVideoMapper.insert(previewVideo);

            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("videoId", videoId);
            data.put("videoUrl", previewVideo.getVideoUrl());
            data.put("previewName", previewName);

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("注册预览视频失败: " + e.getMessage());
        }
    }

    /**
     * 获取预览视频列表
     */
    @GetMapping("/preview-video/list")
    public R getPreviewVideoList(@RequestHeader("Authorization") String token,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 分页查询预览视频
            Page<PreviewVideo> pageParam = new Page<>(page, size);
            QueryWrapper<PreviewVideo> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda()
                    .eq(PreviewVideo::getDelFlag, false)
                    .eq(PreviewVideo::getEnableFlag, true)
                    .eq(PreviewVideo::getUserId, Long.parseLong(userIdStr))
                    .orderByDesc(PreviewVideo::getCreateTime);

            Page<PreviewVideo> result = previewVideoMapper.selectPage(pageParam, queryWrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("records", result.getRecords());
            data.put("total", result.getTotal());
            data.put("pages", result.getPages());
            data.put("current", result.getCurrent());
            data.put("size", result.getSize());

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取预览视频列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取素材视频列表
     */
    @GetMapping("/material-video/list")
    public R getMaterialVideoList(@RequestHeader("Authorization") String token,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 分页查询素材视频
            Page<MaterialVideo> pageParam = new Page<>(page, size);
            QueryWrapper<MaterialVideo> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda()
                    .eq(MaterialVideo::getDelFlag, false)
                    .eq(MaterialVideo::getEnableFlag, true)
                    .eq(MaterialVideo::getUserId, Long.parseLong(userIdStr))
                    .orderByDesc(MaterialVideo::getCreateTime);

            Page<MaterialVideo> result = materialVideoMapper.selectPage(pageParam, queryWrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("records", result.getRecords());
            data.put("total", result.getTotal());
            data.put("pages", result.getPages());
            data.put("current", result.getCurrent());
            data.put("size", result.getSize());

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取素材视频列表失败: " + e.getMessage());
        }
    }

    /**
     * 测试VOD API连接
     */
    @GetMapping("/test-vod")
    public R testVodConnection() {
        try {
            log.info("开始测试VOD API连接...");
            
            // 测试获取一个已知的视频信息（使用一个测试视频ID）
            String testVideoId = "70bfdbb2732771f0800a6723b78e0102"; // 使用数据库中的videoId
            
            Map<String, Object> result = aliyunVodService.getPlayInfo(testVideoId);
            log.info("VOD API测试成功: " + result);
            
            return R.ok().put("data", result);
        } catch (Exception e) {
            log.error("VOD API测试失败: " + e.getMessage(), e);
            return R.error("VOD API测试失败: " + e.getMessage());
        }
    }

    /**
     * 获取音频素材列表
     */
    @GetMapping("/audio-material/list")
    public R getAudioMaterialList(@RequestHeader("Authorization") String token,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        try {
            // 验证token
            if (token == null || token.isEmpty()) {
                return R.error("未登录或token无效");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
            if (userIdStr == null) {
                return R.error("token已过期或无效");
            }

            // 分页查询音频素材 (materialType = 1 表示音频)
            Page<MaterialVideo> pageParam = new Page<>(page, size);
            QueryWrapper<MaterialVideo> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda()
                    .eq(MaterialVideo::getDelFlag, false)
                    .eq(MaterialVideo::getEnableFlag, true)
                    .eq(MaterialVideo::getMaterialType, 1) // 音频类型
                    .orderByDesc(MaterialVideo::getCreateTime);

            Page<MaterialVideo> result = materialVideoMapper.selectPage(pageParam, queryWrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("records", result.getRecords());
            data.put("total", result.getTotal());
            data.put("pages", result.getPages());
            data.put("current", result.getCurrent());
            data.put("size", result.getSize());

            return R.ok().put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取音频素材列表失败: " + e.getMessage());
        }
    }
}