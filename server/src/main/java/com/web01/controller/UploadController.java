package com.web01.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.web01.common.R;
import com.web01.entity.MaterialVideo;
import com.web01.entity.PreviewVideo;
import com.web01.mapper.MaterialVideoMapper;
import com.web01.mapper.PreviewVideoMapper;
import com.web01.service.AliyunVodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import static jdk.nashorn.internal.objects.NativeMath.log;
import static jdk.nashorn.internal.runtime.regexp.joni.Config.log;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private AliyunVodService aliyunVodService;

    @Autowired
    private PreviewVideoMapper previewVideoMapper;

    @Autowired
    private MaterialVideoMapper materialVideoMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    @PostMapping("/image")
    public R uploadImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return R.error("文件为空");
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + ext;
            String uploadDir = uploadPath + "images/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            File dest = new File(dir, fileName);
            file.transferTo(dest);

            String url = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                    + "/uploads/images/" + fileName;
            HashMap<String, Object> data = new HashMap<>();
            data.put("url", url);
            return R.ok(data).put("code", 0);
        } catch (Exception e) {
            return R.error("上传失败");
        }
    }

    @PostMapping("/images")
    public R uploadImages(@RequestParam("files") MultipartFile[] files, HttpServletRequest request) {
        if (files == null || files.length == 0) {
            return R.error("文件为空");
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            try {
                String originalFilename = file.getOriginalFilename();
                String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
                String fileName = UUID.randomUUID().toString() + ext;
                String uploadDir = uploadPath + "images/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();
                File dest = new File(dir, fileName);
                file.transferTo(dest);

                String url = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                        + "/uploads/images/" + fileName;
                Map<String, Object> item = new HashMap<>();
                item.put("url", url);
                result.add(item);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return R.ok(result).put("code", 0);
    }

    @PostMapping("/video")
    public R uploadVideo(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return R.error("文件为空");
        }
        try {
            // 1. 保存原始视频
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + ext;
            String uploadDir = uploadPath + "videos/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            File originalFile = new File(dir, fileName);
            file.transferTo(originalFile);

            // 2. 剪辑视频（取前30秒）
            String clippedName = "clip_" + fileName;
            File clippedFile = new File(dir, clippedName);
            String ffmpegCmd = String.format(
                "ffmpeg -y -i \"%s\" -ss 00:00:00 -t 00:00:30 -c copy \"%s\"",
                originalFile.getAbsolutePath(), clippedFile.getAbsolutePath()
            );
            Process process = Runtime.getRuntime().exec(ffmpegCmd);
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                return R.error("视频剪辑失败");
            }

            // 3. 返回剪辑后视频的URL
            String url = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                    + "/uploads/videos/" + clippedName;
            HashMap<String, Object> data = new HashMap<>();
            data.put("url", url); // 剪辑后视频url
            data.put("originalUrl", request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + "/uploads/videos/" + fileName);
            return R.ok(data).put("code", 0);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("上传或剪辑失败");
        }
    }

    @PostMapping("/media")
    public R uploadMedia(@RequestParam("files") MultipartFile[] files, HttpServletRequest request) {
        if (files == null || files.length == 0) {
            return R.error("文件为空");
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            try {
                String originalFilename = file.getOriginalFilename();
                String ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
                String fileName = UUID.randomUUID().toString() + ext;
                String type = ext.matches("\\.(jpg|jpeg|png|gif|bmp)$") ? "image" : "video";
                String uploadDir = type.equals("image") ?
                    uploadPath + "images/" :
                    uploadPath + "videos/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();
                File dest = new File(dir, fileName);
                file.transferTo(dest);
                String url = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                    + (type.equals("image") ? "/uploads/images/" : "/uploads/videos/") + fileName;
                Map<String, Object> item = new HashMap<>();
                item.put("url", url);
                item.put("type", type);
                result.add(item);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return R.ok(result).put("code", 0);
    }

    // 保存视频接口（示例：保存到内存列表，实际可保存到数据库）
    private static final List<Map<String, Object>> savedVideos = new ArrayList<>();
    @PostMapping("/save-video")
    public R saveVideo(@RequestBody Map<String, Object> body) {
        // body: { url: 剪辑后视频url, title: 标题, username: 用户名 }
        Map<String, Object> video = new HashMap<>();
        video.put("url", body.get("url"));
        video.put("title", body.getOrDefault("title", "我的剪辑视频"));
        video.put("username", body.get("username"));
        savedVideos.add(video);
        return R.ok().put("code", 0);
    }
    @GetMapping("/my-videos/{username}")
    public R getMyVideos(@PathVariable String username, @RequestHeader("Authorization") String token) {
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
        
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map<String, Object> v : savedVideos) {
            if (username.equals(v.get("username"))) list.add(v);
        }
        return R.ok(list).put("code", 0);
    }

    @PostMapping("/file")
    public Map<String, Object> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        String dirPath = uploadPath + "files/"; // 使用配置文件中的路径
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs(); // 自动创建多级目录
        }
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String savePath = dirPath + fileName;
        file.transferTo(new File(savePath));
        String url = "http://localhost:8080/uploads/files/" + fileName; // 静态资源映射
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("data", Collections.singletonMap("url", url));
        return result;
    }

    /**
     * 上传预览视频
     */
    @PostMapping("/preview-video")
    public R uploadPreviewVideo(@RequestParam("file") MultipartFile file,
                               @RequestParam("previewName") String previewName,
                               @RequestParam("videoTemplateId") Long videoTemplateId,
                               @RequestParam(value = "verticalType", defaultValue = "0") Integer verticalType,
                               @RequestParam(value = "remarks", required = false) String remarks,
                               HttpServletRequest request) {
        try {
            // 验证token
            String token = request.getHeader("Authorization");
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
            previewVideo.setVideoTemplateId(videoTemplateId);
            previewVideo.setVerticalType(verticalType);
            previewVideo.setVideoId(videoId);
            previewVideo.setVideoUrl((String) videoInfo.get("fileURL"));
            previewVideo.setVideoCover((String) videoInfo.get("coverURL"));
            previewVideo.setDurationMs((Integer) videoInfo.get("duration"));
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
     * 上传素材视频
     */
    @PostMapping("/material-video")
    public R uploadMaterialVideo(@RequestParam("file") MultipartFile file,
                                @RequestParam("materialName") String materialName,
                                @RequestParam("materialType") Integer materialType,
                                @RequestParam(value = "verticalType", defaultValue = "0") Integer verticalType,
                                @RequestParam(value = "tagIds", required = false) String tagIds,
                                @RequestParam(value = "sightsId", required = false) Long sightsId,
                                @RequestParam(value = "brandId", required = false) Long brandId,
                                @RequestParam(value = "remarks", required = false) String remarks,
                                HttpServletRequest request) {
        try {
            // 验证token
            String token = request.getHeader("Authorization");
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
            materialVideo.setMaterialType(materialType); // 0:视频 1:音频
            materialVideo.setVerticalType(verticalType);
            materialVideo.setVideoId(videoId);
            materialVideo.setVideoUrl((String) videoInfo.get("fileURL"));
            materialVideo.setVideoCover((String) videoInfo.get("coverURL"));
            materialVideo.setDurationMs((Integer) videoInfo.get("duration"));
            materialVideo.setWidth(String.valueOf(videoInfo.get("width")));
            materialVideo.setHeight(String.valueOf(videoInfo.get("height")));
            materialVideo.setEnableFlag(true);
            materialVideo.setDelFlag(false);
            materialVideo.setCreateTime(LocalDateTime.now());
            materialVideo.setUpdateTime(LocalDateTime.now());

            // 保存到数据库
            Long id = (long) materialVideoMapper.insert(materialVideo);

            // 如果有标签，保存标签关联
            if (tagIds != null && !tagIds.isEmpty()) {
                // 这里可以添加标签关联逻辑
                log("素材视频标签: {}", tagIds);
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
} 