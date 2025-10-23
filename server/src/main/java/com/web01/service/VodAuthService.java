package com.web01.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.vod.model.v20170321.*;
import com.web01.service.StsService;
import com.web01.param.RefreshUploadAuthParam;
import com.web01.param.VideoUploadAuthParam;
import com.web01.utils.VodUtil;
import com.web01.model.UploadAuthData;
import com.web01.common.VideoConstants;
import com.web01.common.VideoCallBackEnum;
import com.web01.utils.RedisUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Log4j2
public class VodAuthService {

    @Autowired
    private StsService stsService;

    private static String video_auth_key = "video_sts_token";


    /**
     * 获取视频上传凭证
     *
     * @param param
     * @return
     * @throws ClientException
     */
    public UploadAuthData createUploadAuth(VideoUploadAuthParam param) throws ClientException {
        log.info("开始创建上传凭证，参数: {}", JSONArray.toJSONString(param));
        Long userId = param.getUserId();
        AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
        if (assumeRoleResponse == null) {
            log.info("Redis中没有STS Token，开始获取新的Token");
            assumeRoleResponse = stsService.getStsTokenByPolicy(2);
            if (assumeRoleResponse == null) {
                log.error("获取STS Token失败");
                throw new ClientException("获取STS Token失败");
            }
            RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
            log.info("STS Token获取成功并缓存到Redis");
        } else {
            log.info("从Redis获取到缓存的STS Token");
        }
        
        String videoUploadType = param.getUploadType();
        //自定义数据
        Map<String, Object> userDataMap = new HashMap<>();
        Map<String, Object> extendMap = initUploadVideoExtend(param.getUploadType(), param.getUserData());
        extendMap.put(VideoCallBackEnum.USER_ID.getMessage(), userId);
        userDataMap.put("Extend", extendMap);
        
        // 暂时注释掉分类ID，使用默认值
        Long cateId = null;
        if (VideoCallBackEnum.MERGE_VIDEO.getMessage().equals(videoUploadType)) {
            cateId = VideoConstants.CATEID_MERGE;
        } else if (VideoCallBackEnum.MATERIAL_VIDEO.getMessage().equals(videoUploadType)) {
            cateId = VideoConstants.CATEID_MATERIAL;
        } else if (VideoCallBackEnum.MATERIAL_AUDIO.getMessage().equals(videoUploadType)) {
            cateId = VideoConstants.CATEID_AUDIO;
        } else if (VideoCallBackEnum.PREVIEW_VIDEO.getMessage().equals(videoUploadType)) {
            cateId = VideoConstants.CATEID_PREVIEW;
        } else {
            cateId = VideoConstants.CATEID_USER;
        }
        
        log.info("VodAuthService - uploadType: {}, cateId: {}", videoUploadType, cateId);
        
        // 按照参考文档的方式，直接使用STS Token
        DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);

        boolean isVideo = (0 == param.getFileType());
        String fileName = userId + "_" + IdUtil.fastUUID();

        UploadAuthData uploadAuthData = new UploadAuthData();
        if (isVideo) {
            fileName = fileName + VideoConstants.FILE_SUFFIX_MP4;

            CreateUploadVideoRequest createUploadVideoRequest = new CreateUploadVideoRequest();
            createUploadVideoRequest.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
            createUploadVideoRequest.setFileName(fileName);
            createUploadVideoRequest.setTitle(fileName);
            createUploadVideoRequest.setTags(param.getTags());
            createUploadVideoRequest.setUserData(JSONArray.toJSONString(userDataMap));
            // 暂时注释掉cateId和storageLocation，使用默认值
            createUploadVideoRequest.setCateId(cateId);
            // createUploadVideoRequest.setStorageLocation(VideoConstants.STORAGE_LOCATION);
            
            log.info("准备调用阿里云VOD API创建上传凭证");
            log.info("请求参数: fileName={}", fileName);
            
            CreateUploadVideoResponse createUploadVideoResponse = client.getAcsResponse(createUploadVideoRequest);
            String videoId = createUploadVideoResponse.getVideoId();
            log.info("完成调用获取视频凭证 ，videoId:[{}]", videoId);

            BeanUtil.copyProperties(createUploadVideoResponse, uploadAuthData);
            uploadAuthData.setType("0");
        } else {
            CreateUploadImageRequest createUploadImageRequest = new CreateUploadImageRequest();
            createUploadImageRequest.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());
            createUploadImageRequest.setTitle(fileName);
            createUploadImageRequest.setImageType("default");
            createUploadImageRequest.setTags(param.getTags());
            // 暂时注释掉cateId和storageLocation，使用默认值
            createUploadImageRequest.setCateId(cateId);
            // createUploadImageRequest.setStorageLocation(VideoConstants.STORAGE_LOCATION);
            createUploadImageRequest.setUserData(JSONArray.toJSONString(userDataMap));
            CreateUploadImageResponse createUploadImageResponse = client.getAcsResponse(createUploadImageRequest);
            String videoId = createUploadImageResponse.getImageId();
            log.info("完成调用获取上传图片凭证 ，videoId:[{}]", videoId);

            BeanUtil.copyProperties(createUploadImageResponse, uploadAuthData);
            uploadAuthData.setType("1");
            uploadAuthData.setVideoId(videoId);
        }

        return uploadAuthData;
    }

    /**
     * 刷新视频上传凭证
     *
     * @param param
     * @return
     */
    public RefreshUploadVideoResponse refreshUploadAuth(RefreshUploadAuthParam param) throws ClientException {
        log.info("刷新视频上传凭证参数： " + JSONArray.toJSON(param));
        AssumeRoleResponse assumeRoleResponse = RedisUtil.getObject(video_auth_key, AssumeRoleResponse.class);
        if (assumeRoleResponse == null) {
            assumeRoleResponse = stsService.getStsTokenByPolicy(2);
            RedisUtil.setObject(video_auth_key, assumeRoleResponse, 3000);
        }
        DefaultAcsClient client = VodUtil.defaultAcsClient(assumeRoleResponse);
        RefreshUploadVideoRequest refreshUploadVideoRequest = new RefreshUploadVideoRequest();
        refreshUploadVideoRequest.setVideoId(param.getVideoId());
        refreshUploadVideoRequest.setSecurityToken(assumeRoleResponse.getCredentials().getSecurityToken());

        RefreshUploadVideoResponse refreshUploadVideoResponse = client.getAcsResponse(refreshUploadVideoRequest);

        String videoId = refreshUploadVideoResponse.getVideoId();
        log.info("完成调用刷新视频上传凭证，videoId:[{}]", videoId);
        return refreshUploadVideoResponse;
    }

    /**
     * 组装视频上传参数
     *
     * @param
     * @return
     * @throws
     */
    private Map<String, Object> initUploadVideoExtend(String videoUploadType, String userData) {


        Map<String, Object> extendMap = new HashMap<>();
        extendMap.put(VideoCallBackEnum.VIDEO_UPLOAD_TYPE.getMessage(),
                videoUploadType);

        //TODO:如果后续需要更多的自定义参数,再进行补充
        JSONObject userJson = JSONObject.parseObject(userData);


        return extendMap;
    }
}
