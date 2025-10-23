package com.web01.service;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.exceptions.ServerException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.vod.model.v20170321.*;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.web01.utils.VodUtil;
import com.web01.utils.RedisUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.aliyun.ice20201109.models.GetMediaProducingJobResponse;

@Service
public class AliyunVodService {
    
    @Autowired
    private StsService stsService;
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    private static String video_auth_key = "video_sts_token";
    
    /**
     * 上传视频到阿里云VOD
     */
    public Map<String, Object> uploadVideo(MultipartFile file) throws Exception {
        System.out.println("开始上传视频到阿里云VOD...");
        
        // 清除Redis缓存，强制获取新的STS Token
        RedisUtil.del(video_auth_key);
        System.out.println("已清除Redis中的STS Token缓存");
        
        if (file != null && !file.isEmpty()) {
            try {
                // 获取STS Token
                AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
                if (assumeRoleResponse == null) {
                    System.out.println("Redis中没有STS Token，开始获取新的Token");
                    assumeRoleResponse = stsService.getStsTokenByPolicy(6); // 使用策略6，同时允许OSS和VOD操作
                    if (assumeRoleResponse == null) {
                        throw new Exception("获取STS Token失败");
                    }
                    RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
                    System.out.println("STS Token获取成功并缓存到Redis");
                } else {
                    System.out.println("从Redis获取到缓存的STS Token");
                }
                
                // 使用STS Token创建客户端
                DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
                
                // 保存文件到临时目录
                String originalFilename = file.getOriginalFilename();
                String fileName = System.currentTimeMillis() + "_" + originalFilename;
                String uploadDir = uploadPath + "videos/";
                
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                
                File dest = new File(dir, fileName);
                file.transferTo(dest);
                
                System.out.println("文件已保存到本地: " + dest.getAbsolutePath());
                
                // 使用阿里云VOD的真实上传API
                CreateUploadVideoRequest request = new CreateUploadVideoRequest();
                request.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
                request.setTitle(originalFilename);
                request.setDescription("上传的视频文件");
                request.setFileName(originalFilename);
                
                CreateUploadVideoResponse response = client.getAcsResponse(request);
                
                System.out.println("获取上传凭证成功:");
                System.out.println("- UploadAuth: " + response.getUploadAuth());
                System.out.println("- UploadAddress: " + response.getUploadAddress());
                System.out.println("- VideoId: " + response.getVideoId());
                System.out.println("- RequestId: " + response.getRequestId());
                
                // 使用上传凭证上传文件到OSS
                String uploadAuth = response.getUploadAuth();
                String uploadAddress = response.getUploadAddress();
                
                // 解析上传地址 - UploadAddress是Base64编码的JSON
                System.out.println("开始解析上传地址: " + uploadAddress);
                
                try {
                    // 解码Base64
                    String decodedAddress = new String(java.util.Base64.getDecoder().decode(uploadAddress));
                    System.out.println("解码后的上传地址: " + decodedAddress);
                    
                    // 解析JSON
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    java.util.Map<String, Object> addressMap = mapper.readValue(decodedAddress, java.util.Map.class);
                    
                    String endpoint = (String) addressMap.get("Endpoint");
                    String bucketName = (String) addressMap.get("Bucket");
                    fileName = (String) addressMap.get("FileName");
                    
                    System.out.println("解析结果:");
                    System.out.println("- Endpoint: " + endpoint);
                    System.out.println("- Bucket: " + bucketName);
                    System.out.println("- FileName: " + fileName);
                    
                    if (endpoint == null || bucketName == null || fileName == null) {
                        throw new Exception("上传地址JSON格式错误，缺少必要字段");
                    }
                    
                    // 创建OSS客户端并上传文件
                    System.out.println("开始创建OSS客户端...");
                    OSS ossClient = new OSSClientBuilder().build(endpoint, 
                        assumeRoleResponse.getCredentials().getAccessKeyId(),
                        assumeRoleResponse.getCredentials().getAccessKeySecret(),
                        assumeRoleResponse.getCredentials().getSecurityToken());
                    
                    try {
                        System.out.println("OSS客户端创建成功，开始上传文件...");
                        PutObjectRequest putRequest = new PutObjectRequest(bucketName, fileName, dest);
                        ossClient.putObject(putRequest);
                        System.out.println("文件上传到OSS成功");
                    } catch (Exception ossException) {
                        System.err.println("OSS上传失败: " + ossException.getMessage());
                        ossException.printStackTrace();
                        throw new Exception("OSS上传失败: " + ossException.getMessage());
                    } finally {
                        System.out.println("关闭OSS客户端...");
                        ossClient.shutdown();
                    }
                    
                } catch (Exception parseException) {
                    System.err.println("解析上传地址失败: " + parseException.getMessage());
                    parseException.printStackTrace();
                    throw new Exception("解析上传地址失败: " + parseException.getMessage());
                }
                
                // 刷新上传凭证
                System.out.println("开始刷新上传凭证...");
                try {
                    RefreshUploadVideoRequest refreshRequest = new RefreshUploadVideoRequest();
                    refreshRequest.setVideoId(response.getVideoId());
                    refreshRequest.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
                    client.getAcsResponse(refreshRequest);
                    System.out.println("刷新上传凭证成功");
                } catch (Exception refreshException) {
                    System.err.println("刷新上传凭证失败: " + refreshException.getMessage());
                    refreshException.printStackTrace();
                    // 不抛出异常，因为文件已经上传成功
                }
                
                Map<String, Object> result = new HashMap<>();
                result.put("videoId", response.getVideoId());
                result.put("requestId", response.getRequestId());
                result.put("fileName", fileName);
                result.put("localPath", dest.getAbsolutePath());
                result.put("message", "视频上传到阿里云VOD成功");
                
                return result;
                
             } catch (Exception e) {
                 System.err.println("阿里云VOD异常: " + e.getMessage());
                 e.printStackTrace();
                 throw new Exception("阿里云VOD上传失败: " + e.getMessage());
             }
        } else {
            throw new Exception("文件为空");
        }
    }
    
    /**
     * 获取视频播放地址
     */
    public Map<String, Object> getPlayInfo(String videoId) throws Exception {
        System.out.println("获取视频播放地址: " + videoId);
        
        try {
            // 使用VodUtil中的getMezzanineInfo方法获取原始文件URL
            GetMezzanineInfoResponse response = VodUtil.getMezzanineInfo(videoId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("videoId", videoId);
            
            if (response.getMezzanine() != null) {
                String fileUrl = response.getMezzanine().getFileURL();
                // 将http地址改为https
                if (StrUtil.isNotEmpty(fileUrl) && fileUrl.startsWith("http://")) {
                    fileUrl = fileUrl.replace("http://", "https://");
                }
                result.put("playUrl", fileUrl);
                result.put("width", response.getMezzanine().getWidth());
                result.put("height", response.getMezzanine().getHeight());
                result.put("duration", response.getMezzanine().getDuration());
                System.out.println("获取到播放URL: " + fileUrl);
            } else {
                System.out.println("未获取到视频信息");
            }
            result.put("requestId", response.getRequestId());
            
            return result;
            
         } catch (Exception e) {
             System.err.println("阿里云VOD异常: " + e.getMessage());
             throw new Exception("获取播放地址失败: " + e.getMessage());
         }
    }
    


    /**
     * 获取视频原始文件信息（推荐用于获取视频URL）
     */
    public Map<String, Object> getMezzanineInfo(String videoId) throws Exception {
        System.out.println("=== AliyunVodService.getMezzanineInfo() 开始执行 ===");
        System.out.println("传入的videoId: " + videoId);
        
        try {
            // 首先尝试获取原始文件信息
            System.out.println("开始调用VodUtil.getMezzanineInfo()...");
            GetMezzanineInfoResponse mezzanineResponse = VodUtil.getMezzanineInfo(videoId);
            System.out.println("VodUtil.getMezzanineInfo() 调用成功");
            
            System.out.println("解析MezzanineInfo返回结果:");
            System.out.println("- FileURL: " + mezzanineResponse.getMezzanine().getFileURL());
            System.out.println("- Width: " + mezzanineResponse.getMezzanine().getWidth());
            System.out.println("- Height: " + mezzanineResponse.getMezzanine().getHeight());
            System.out.println("- Duration: " + mezzanineResponse.getMezzanine().getDuration());
            System.out.println("- Size: " + mezzanineResponse.getMezzanine().getSize());
            
            // 尝试获取播放信息，增加重试机制
            String playURL = null;
            int maxRetries = 3;
            int retryCount = 0;
            
            while (retryCount < maxRetries) {
                try {
                    System.out.println("第" + (retryCount + 1) + "次尝试获取播放信息...");
                    
                    // 等待一段时间让VOD处理完成
                    if (retryCount > 0) {
                        int waitTime = retryCount * 3000; // 3秒、6秒、9秒
                        System.out.println("等待" + waitTime + "毫秒后重试...");
                        Thread.sleep(waitTime);
                    }
                    
                    // 使用RAM AccessKey直接创建客户端，不需要STS Token
                    DefaultAcsClient client = VodUtil.defaultAcsClient();
                    
                    GetPlayInfoRequest playRequest = new GetPlayInfoRequest();
                    playRequest.setVideoId(videoId);
                    
                    GetPlayInfoResponse playResponse = client.getAcsResponse(playRequest);
                    
                    if (playResponse.getPlayInfoList() != null && playResponse.getPlayInfoList().size() > 0) {
                        playURL = playResponse.getPlayInfoList().get(0).getPlayURL();
                        System.out.println("获取到播放URL: " + playURL);
                        break; // 成功获取到播放URL，跳出重试循环
                    } else {
                        System.out.println("播放信息列表为空，准备重试...");
                    }
                } catch (Exception e) {
                    System.out.println("第" + (retryCount + 1) + "次获取播放信息失败: " + e.getMessage());
                    if (retryCount == maxRetries - 1) {
                        System.out.println("已达到最大重试次数，放弃获取播放URL");
                    }
                }
                retryCount++;
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("videoId", videoId);
            result.put("fileURL", mezzanineResponse.getMezzanine().getFileURL());
            result.put("playURL", playURL); // 添加播放URL
            result.put("width", mezzanineResponse.getMezzanine().getWidth());
            result.put("height", mezzanineResponse.getMezzanine().getHeight());
            result.put("duration", mezzanineResponse.getMezzanine().getDuration());
            result.put("size", mezzanineResponse.getMezzanine().getSize());
            result.put("requestId", mezzanineResponse.getRequestId());
            
            System.out.println("返回结果: " + result);
            return result;
            
         } catch (Exception e) {
             System.err.println("=== AliyunVodService.getMezzanineInfo() 发生异常 ===");
             System.err.println("异常信息: " + e.getMessage());
             e.printStackTrace();
             throw new Exception("获取视频原始文件信息失败: " + e.getMessage());
         }
    }
    
    /**
     * 删除视频
     */
    public Map<String, Object> deleteVideo(String videoId) throws Exception {
        System.out.println("删除视频: " + videoId);
        
        try {
            // 获取STS Token
            // AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
            // if (assumeRoleResponse == null) {
            //     assumeRoleResponse = stsService.getStsTokenByPolicy(2);
            //     RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
            // }
            
            // DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
            DefaultAcsClient client = VodUtil.defaultAcsClient();
            
            DeleteVideoRequest request = new DeleteVideoRequest();
            request.setVideoIds(videoId);
            
            DeleteVideoResponse response = client.getAcsResponse(request);
            
            Map<String, Object> result = new HashMap<>();
            result.put("requestId", response.getRequestId());
            result.put("message", "视频删除成功");
            
            return result;
            
         } catch (Exception e) {
             System.err.println("阿里云VOD异常: " + e.getMessage());
             throw new Exception("删除视频失败: " + e.getMessage());
         }
    }
    
    /**
     * 获取视频信息
     */
    public Map<String, Object> getVideoInfo(String videoId) throws Exception {
        System.out.println("获取视频信息: " + videoId);
        
        try {
            // 获取STS Token
            AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
            if (assumeRoleResponse == null) {
                assumeRoleResponse = stsService.getStsTokenByPolicy(2);
                RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
            }
            
            DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
            
            GetVideoInfoRequest request = new GetVideoInfoRequest();
            request.setVideoId(videoId);
            
            GetVideoInfoResponse response = client.getAcsResponse(request);
            
            Map<String, Object> result = new HashMap<>();
            result.put("videoId", videoId);
            result.put("title", response.getVideo().getTitle());
            result.put("duration", response.getVideo().getDuration());
            result.put("size", response.getVideo().getSize());
            result.put("requestId", response.getRequestId());
            
            return result;
            
         } catch (Exception e) {
             System.err.println("阿里云VOD异常: " + e.getMessage());
             throw new Exception("获取视频信息失败: " + e.getMessage());
         }
    }

    /**
     * 获取上传凭证
     */
    public Map<String, Object> getUploadAuth(Integer fileType) throws Exception {
        System.out.println("=== AliyunVodService.getUploadAuth() 开始执行 ===");
        System.out.println("传入的fileType: " + fileType);
        System.out.println("stsService: " + (stsService != null ? "已注入" : "未注入"));
        
        try {
            // 获取STS Token
            System.out.println("开始获取STS Token...");
            AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
            if (assumeRoleResponse == null) {
                System.out.println("Redis中没有STS Token，开始获取新的Token");
                assumeRoleResponse = stsService.getStsTokenByPolicy(2);
                if (assumeRoleResponse == null) {
                    System.err.println("获取STS Token失败");
                    throw new Exception("获取STS Token失败");
                }
                RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
                System.out.println("STS Token获取成功并缓存到Redis");
            } else {
                System.out.println("从Redis获取到缓存的STS Token");
            }
            
            System.out.println("STS Token获取成功，开始创建客户端...");
            
            // 使用STS Token创建客户端
            DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
            System.out.println("VOD客户端创建成功");
            
            // 根据文件类型设置正确的扩展名和文件名
            String extension;
            String fileName;
            if (fileType == 1) {
                // 音频类型 - 使用mp3扩展名
                extension = ".mp3";
                fileName = "audio_" + System.currentTimeMillis() + extension;
            } else {
                // 视频类型 - 使用mp4扩展名
                extension = ".mp4";
                fileName = "video_" + System.currentTimeMillis() + extension;
            }
            
            System.out.println("生成的文件名: " + fileName);
            
            // 获取上传凭证
            CreateUploadVideoRequest request = new CreateUploadVideoRequest();
            request.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
            request.setTitle("上传文件_" + System.currentTimeMillis());
            request.setDescription("用户上传的文件");
            request.setFileName(fileName);
            
            // 设置标签
            request.setTags("user_upload");
            
            // 设置用户数据（可选）
            if (fileType == 1) {
                // 音频类型设置
                request.setUserData("{\"Type\":\"Audio\",\"Category\":\"UserUpload\"}");
            } else {
                // 视频类型设置
                request.setUserData("{\"Type\":\"Video\",\"Category\":\"UserUpload\"}");
            }
            
            System.out.println("准备调用阿里云VOD API...");
            CreateUploadVideoResponse response = client.getAcsResponse(request);
            System.out.println("阿里云VOD API调用成功");
            
            Map<String, Object> result = new HashMap<>();
            result.put("uploadAuth", response.getUploadAuth());
            result.put("uploadAddress", response.getUploadAddress());
            result.put("videoId", response.getVideoId());
            result.put("requestId", response.getRequestId());
            
            System.out.println("返回结果: " + result);
            return result;
        } catch (Exception e) {
            System.err.println("=== AliyunVodService.getUploadAuth() 发生异常 ===");
            System.err.println("异常信息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * 刷新上传凭证
     */
    public Map<String, Object> refreshUploadAuth(String videoId) throws Exception {
        System.out.println("刷新上传凭证，视频ID: " + videoId);
        
        try {
            // 获取STS Token
            AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
            if (assumeRoleResponse == null) {
                assumeRoleResponse = stsService.getStsTokenByPolicy(2);
                RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
            }
            
            // 使用STS Token创建客户端
            DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
            
            // 刷新上传凭证
            RefreshUploadVideoRequest request = new RefreshUploadVideoRequest();
            request.setVideoId(videoId);
            request.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
            
            RefreshUploadVideoResponse response = client.getAcsResponse(request);
            
            Map<String, Object> result = new HashMap<>();
            result.put("uploadAuth", response.getUploadAuth());
            result.put("uploadAddress", response.getUploadAddress());
            result.put("videoId", videoId);
            result.put("requestId", response.getRequestId());
            
            return result;
        } catch (Exception e) {
            System.err.println("刷新上传凭证失败: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 获取视频播放凭证
     */
    public Map<String, Object> getVideoPlayAuth(String videoId) throws Exception {
        System.out.println("获取视频播放凭证，视频ID: " + videoId);
        
        try {
            // 获取STS Token
            AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
            if (assumeRoleResponse == null) {
                assumeRoleResponse = stsService.getStsTokenByPolicy(2);
                RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
            }
            
            // 使用STS Token创建客户端
            DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
            
            // 获取播放凭证
            GetVideoPlayAuthRequest request = new GetVideoPlayAuthRequest();
            request.setVideoId(videoId);
            request.setAuthInfoTimeout(3600L); // 1小时有效期
            // 添加SecurityToken
            request.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
            
            GetVideoPlayAuthResponse response = client.getAcsResponse(request);
            
            Map<String, Object> result = new HashMap<>();
            result.put("playAuth", response.getPlayAuth());
            result.put("requestId", response.getRequestId());
            
            // 添加视频元信息
            if (response.getVideoMeta() != null) {
                Map<String, Object> videoMeta = new HashMap<>();
                videoMeta.put("status", response.getVideoMeta().getStatus());
                videoMeta.put("duration", response.getVideoMeta().getDuration());
                videoMeta.put("title", response.getVideoMeta().getTitle());
                videoMeta.put("videoId", response.getVideoMeta().getVideoId());
                videoMeta.put("coverURL", response.getVideoMeta().getCoverURL());
                result.put("videoMeta", videoMeta);
            }
            
            return result;
        } catch (Exception e) {
            System.err.println("获取视频播放凭证失败: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 获取ICE合成视频的URL
     * @param jobId ICE合成任务的JobId
     * @return 包含MediaURL的Map对象
     * @throws Exception
     */
    public Map<String, Object> getIceVideoUrl(String jobId) throws Exception {
        System.out.println("开始获取ICE合成视频URL，jobId: " + jobId);
        
        try {
            GetMediaProducingJobResponse response = VodUtil.getIceVideoUrl(jobId);
            
            Map<String, Object> result = new HashMap<>();
            
            if (response.getBody() != null) {
                // 根据ICE API文档，响应结构是MediaProducingJob对象
                // 需要从response.getBody()中获取MediaProducingJob字段
                Object mediaProducingJob = response.getBody().getMediaProducingJob();
                
                if (mediaProducingJob != null) {
                    // 使用反射获取MediaProducingJob对象的字段
                    try {
                        java.lang.reflect.Field[] fields = mediaProducingJob.getClass().getDeclaredFields();
                        for (java.lang.reflect.Field field : fields) {
                            field.setAccessible(true);
                            Object value = field.get(mediaProducingJob);
                            if (value != null) {
                                result.put(field.getName(), value);
                            }
                        }
                        
                        // 特别处理关键字段
                        result.put("jobId", getFieldValue(mediaProducingJob, "JobId"));
                        result.put("status", getFieldValue(mediaProducingJob, "Status"));
                        result.put("mediaURL", getFieldValue(mediaProducingJob, "MediaURL"));
                        result.put("mediaId", getFieldValue(mediaProducingJob, "MediaId"));
                        result.put("vodMediaId", getFieldValue(mediaProducingJob, "VodMediaId"));
                        result.put("duration", getFieldValue(mediaProducingJob, "Duration"));
                        result.put("createTime", getFieldValue(mediaProducingJob, "CreateTime"));
                        result.put("completeTime", getFieldValue(mediaProducingJob, "CompleteTime"));
                        result.put("message", getFieldValue(mediaProducingJob, "Message"));
                        result.put("code", getFieldValue(mediaProducingJob, "Code"));
                        
                        System.out.println("获取ICE合成视频URL成功，jobId: " + jobId + ", status: " + result.get("status") + ", mediaURL: " + result.get("mediaURL"));
                    } catch (Exception e) {
                        System.err.println("解析ICE响应字段失败: " + e.getMessage());
                        result.put("error", "解析响应字段失败: " + e.getMessage());
                    }
                } else {
                    System.out.println("ICE响应中MediaProducingJob为空，jobId: " + jobId);
                    result.put("error", "MediaProducingJob为空");
                }
            } else {
                System.out.println("ICE响应体为空，jobId: " + jobId);
                result.put("error", "ICE响应体为空");
            }
            
            return result;
        } catch (Exception e) {
            System.err.println("获取ICE合成视频URL失败，jobId: " + jobId + ", 错误: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * 使用反射获取对象字段值
     */
    private Object getFieldValue(Object obj, String fieldName) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            return null;
        }
    }
} 