package com.web01.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.vod.model.v20170321.GetImageInfoResponse;
import com.aliyuncs.vod.model.v20170321.GetMezzanineInfoResponse;
import com.aliyuncs.vod.model.v20170321.GetVideoInfoResponse;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.web01.entity.*;
import com.web01.mapper.*;
import com.web01.service.IVideoCallbackService;
import com.web01.utils.VodUtil;
import com.web01.common.VideoConstants;
import com.web01.common.ProduceVideoEnum;
import com.web01.common.VideoCallBackEnum;
import com.web01.exception.AppRunTimeException;
import com.web01.utils.RedisUtil;
import com.web01.security.RedisKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

/**
 * @author freshbin
 * @date 2018-10-25 14:07:23
 */
@Service(value = "videoCallbackService")
public class VideoCallbackServiceImpl implements IVideoCallbackService, Runnable {
    private static final Logger logger = LoggerFactory.getLogger(VideoCallbackServiceImpl.class);


    @Autowired
    private MaterialVideoMapper materialVideoMapper;
    @Autowired
    private MergeVideoMapper mergeVideoMapper;
    @Autowired
    private MergeVideoInfoMapper mergeVideoInfoMapper;

    @Autowired
    private SourceVideoMapper sourceVideoMappers;
    @Autowired
    private PreviewVideoMapper previewVideoMapper;

    @Override
    public void FileUploadCompleteCallback(Map<String, Object> callbackMap) {
        logger.info("开始进入视频上传完成回调方法");
        // 获取回调中的自定义参数
        Map<String, Object> extendMap = checkExtendMap(callbackMap);
        logger.info("回调中的自定义参数：" + extendMap);

        if (ObjectUtils.isEmpty(extendMap) || !VideoCallBackEnum.FileUploadComplete.getMessage()
                .equals(extendMap.get(VideoCallBackEnum.EventType.getMessage()))) {
            return;
        }


    }

    @Override
    public void ProduceMediaCompleteCallback(Map<String, Object> callbackMap) throws Exception {
        logger.info("开始进入视频合成回调:{}", JSONObject.toJSONString(callbackMap));
        String mediaId = callbackMap.get(VideoCallBackEnum.MediaId.getMessage()).toString();

        // 获取回调中的自定义参数
        Map<String, Object> extendMap = checkExtendMap(callbackMap);
        logger.info("回调中的自定义参数：" + extendMap);

        Long mergeId = (Long) extendMap.getOrDefault(VideoCallBackEnum.MERGE_VIDEO_ID.getMessage(), 0L);


        // 视频处理失败，
        if (VideoCallBackEnum.fail.getMessage().equals(callbackMap.get(VideoCallBackEnum.Status.getMessage()))) {
            logger.info("合成视频失败");
            MergeVideo update = new MergeVideo();
            update.setId(mergeId);
            update.setMergeStatus(0);
            mergeVideoMapper.updateById(update);

        } else {
            //合成成功 ,但合成视频状态的修改 应该在截图完成回调中 修改
        }

    }

    @Override
    public void IceProduceMediaCompleteCallback(Map<String, Object> callbackMap2) throws Exception {
        logger.info("开始进入智能媒体-视频合成回调:{}", JSONObject.toJSONString(callbackMap2));
        Map<String, Object> callbackMap = (Map<String, Object>) callbackMap2.get("MessageBody");
        Map<String, Object> userDataMap = (Map<String, Object>) JSON.parse((String) callbackMap.get("UserData"));
        Map<String, Object> customMap = checkExtendMap(userDataMap);
        Long mergeVideoId = null;
        if (customMap != null) {
            logger.info("回调中的用户自定义参数：" + JSONObject.toJSONString(customMap));
            mergeVideoId = (Long) customMap.getOrDefault("mergeVideoId", null);
        }


        // 视频处理失败， 不返回 mediaId
        if ("Failed".equals(callbackMap.get(VideoCallBackEnum.Status.getMessage()))) {
            logger.info("合成视频失败:"+mergeVideoId+","+callbackMap.get("ErrorMessage"));
            MergeVideo update = new MergeVideo();
            update.setId(mergeVideoId);
            update.setMergeStatus(0);
            mergeVideoMapper.updateById(update);

        } else {
            String mediaId = callbackMap.get(VideoCallBackEnum.MediaId.getMessage()).toString();
            //合成成功 ,但合成视频状态的修改 应该在截图完成回调中 修改
            // 获取回调中的自定义参数
            Map<String, Object> extendMap = checkExtendMap(callbackMap);
            logger.info("回调中的自定义参数：" + extendMap);
            String vodMediaId = (String) extendMap.getOrDefault("VodMediaId", "");
            //更新视频信息的vod Id
            UpdateWrapper<MergeVideoInfo> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda().eq(MergeVideoInfo::getMergeVideoId, mergeVideoId)
                    .set(MergeVideoInfo::getMediaId, vodMediaId);
            mergeVideoInfoMapper.update(null, updateWrapper);


        }


    }

    /**
     * 视频截图完成
     *
     * @param callbackMap 回调参数
     * @throws Exception
     */
    @Override
    @Transactional
    public void SnapshotCompleteCallback(Map<String, Object> callbackMap) throws Exception {
        logger.info("开始进入视频截图回调:{}", JSONObject.toJSONString(callbackMap));
        Object videoCoverObjct = callbackMap.get(VideoCallBackEnum.CoverUrl.getMessage());
        String mediaId = callbackMap.get(VideoCallBackEnum.VideoId.getMessage()).toString();

        // 获取回调中的自定义参数
        Map<String, Object> extendMap = checkExtendMap(callbackMap);
        logger.info("回调中的自定义参数：" + extendMap);
        String uploadType = "0";
        Long mergeId = 0L;
        //视频的类型
        if (extendMap != null) {
            uploadType = (String) extendMap.getOrDefault(VideoCallBackEnum.VIDEO_UPLOAD_TYPE.getMessage(), "0");
        } else {
            //合成视频 从智能媒体转存到vod ,目前是没有附带自定义参数的,
            //如果找到数据,则认为这是合成视频的回调
            Long id = this.getMergeVideoId(mediaId);
            if (id != null) {
                mergeId = id;
                uploadType = "1";
            }

        }
        logger.info("视频类型:" + uploadType);

        // 获取视频信息
        GetMezzanineInfoResponse getMezzanineInfoResponse = VodUtil.getMezzanineInfo(mediaId);
        GetVideoInfoResponse getVideoInfoResponse = VodUtil.getVideoInfo(mediaId);
        logger.info("视频截图回调GetVideoInfoResponse的信息：" + JSONObject.toJSONString(getVideoInfoResponse));
        logger.info("视频截图回调GetMezzanineInfoResponse的信息：" + JSONObject.toJSONString(getMezzanineInfoResponse));

        float videoDur = getVideoInfoResponse.getVideo().getDuration();
        String coverUrl = getVideoInfoResponse.getVideo().getCoverURL();
        String fileUrl = getMezzanineInfoResponse.getMezzanine().getFileURL();
        Long widthLong = getMezzanineInfoResponse.getMezzanine().getWidth();
        Long heightLong = getMezzanineInfoResponse.getMezzanine().getHeight();

        //http://xxxx?Expires=167575&xxx  封面地址后面会附带一些参数,这些参数不需要
        if (StrUtil.isNotEmpty(coverUrl) && coverUrl.contains("?")) {
            coverUrl = coverUrl.split("\\?")[0];
        }
        if (StrUtil.isNotEmpty(fileUrl) && fileUrl.contains("?")) {
            fileUrl = fileUrl.split("\\?")[0];
        }
        //将回调中的http地址改为https
        if (StrUtil.isNotEmpty(fileUrl) && fileUrl.startsWith(VideoConstants.VOD_DOMAIN_NAME_HTTP)) {
            fileUrl = fileUrl.replace(VideoConstants.VOD_DOMAIN_NAME_HTTP, VideoConstants.VOD_DOMAIN_NAME_HTTPS);
        }

        String width = ProduceVideoEnum.DEFAULT_WIDTH_1280.getMessage();
        String height = ProduceVideoEnum.DEFAULT_HEIGHT_720.getMessage();

        if (!ObjectUtils.isEmpty(widthLong)) {
            width = String.valueOf(widthLong);
        }
        if (!ObjectUtils.isEmpty(heightLong)) {
            height = String.valueOf(heightLong);
        }
        
        //视频流数据不为空
        if (getMezzanineInfoResponse != null && getMezzanineInfoResponse.getMezzanine() != null && 
            getMezzanineInfoResponse.getMezzanine().getVideoStreamList() != null && 
            !getMezzanineInfoResponse.getMezzanine().getVideoStreamList().isEmpty()) {
            GetMezzanineInfoResponse.Mezzanine.VideoStream videoStream = getMezzanineInfoResponse.getMezzanine().getVideoStreamList().get(0);
            //视频旋转角度
            String rotate = videoStream.getRotate();

            //旋转了横竖屏,   宽,高需要对调
            if ("90".equals(rotate) || "270".equals(rotate)) {
                String temp = width;
                width = height;
                height = temp;
            }
        }

        //视频方向 0 横屏 1 竖屏
        int verticalType = (Integer.valueOf(width) >= Integer.valueOf(height)) ? 0 : 1;

        boolean find = false;
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("video_id", mediaId);

        //合成视频回调
        if (VideoCallBackEnum.MERGE_VIDEO.getMessage().equals(uploadType)) {

//            //更新无水印视频的信息
//            QueryWrapper<MergeVideoInfo> queryFindWrapper = new QueryWrapper<>();
//            queryFindWrapper.lambda().eq(MergeVideoInfo::getMergeVideoId, mergeId)
//                    .eq(MergeVideoInfo::getType, 0);
//            MergeVideoInfo mergeVideoInfo = mergeVideoInfoMapper.selectOne(queryFindWrapper);
//            if (mergeVideoInfo != null) {
//                MergeVideoInfo update = new MergeVideoInfo();
//                update.setId(mergeVideoInfo.getId());
//                update.setVideoUrl(fileUrl);
//                update.setMergeStatus(1);
//                update.setVideoMs(String.valueOf((videoDur * 1000)));
//                update.setVideoCover(coverUrl);
//                update.setHeight(height);
//                update.setWidth(width);
//                mergeVideoInfoMapper.updateById(update);
//                find = true;
//            }

            //更新有水印视频信息 (水印的视频 是通过转码获取,封面,和videoId是一样的)
            QueryWrapper<MergeVideoInfo> queryFindWrapper2 = new QueryWrapper<>();
            queryFindWrapper2.lambda().eq(MergeVideoInfo::getMergeVideoId, mergeId)
                    .eq(MergeVideoInfo::getType, 1);
            MergeVideoInfo mergeVideoInfoWater = mergeVideoInfoMapper.selectOne(queryFindWrapper2);
            if (mergeVideoInfoWater != null) {
                MergeVideoInfo update = new MergeVideoInfo();
                update.setId(mergeVideoInfoWater.getId());
                update.setVideoUrl(fileUrl);
                update.setMergeStatus(1);
                update.setVideoMs(String.valueOf((videoDur * 1000)));
                update.setVideoCover(coverUrl);
                update.setHeight(height);
                update.setWidth(width);

                mergeVideoInfoMapper.updateById(update);
                find = true;
            }

            this.checkMergeVideoStatus(mergeId);

        } else if (VideoCallBackEnum.SOURCE_VIDEO.getMessage().equals(uploadType)) {
            //用户上传视频回调
            SourceVideo video = sourceVideoMappers.selectOne(queryWrapper);
            if (video != null) {
                SourceVideo update = new SourceVideo();
                update.setId(video.getId());
                update.setDurationMs((int) (videoDur * 1000));
                update.setVideoCover(coverUrl);
                update.setVideoUrl(fileUrl);
                update.setHeight(height);
                update.setWidth(width);
                update.setVerticalType(verticalType);
                sourceVideoMappers.updateById(update);
                find = true;
            }
        } else if (VideoCallBackEnum.MATERIAL_VIDEO.getMessage().equals(uploadType) || VideoCallBackEnum.MATERIAL_AUDIO.getMessage().equals(uploadType)) {
            //素材视频,音频回调
            MaterialVideo materialVideo = materialVideoMapper.selectOne(queryWrapper);
            if (materialVideo != null) {
                MaterialVideo update = new MaterialVideo();
                update.setDurationMs((int) (videoDur * 1000));
                update.setVideoCover(coverUrl);
                update.setVideoUrl(fileUrl);
                update.setHeight(height);
                update.setWidth(width);
                update.setId(materialVideo.getId());
                update.setVerticalType(verticalType);
                materialVideoMapper.updateById(update);
                find = true;
            }
        } else if (VideoCallBackEnum.PREVIEW_VIDEO.getMessage().equals(uploadType)) {
            //预览视频回调
            PreviewVideo video = previewVideoMapper.selectOne(queryWrapper);
            if (video != null) {
                PreviewVideo update = new PreviewVideo();
                update.setId(video.getId());
                update.setDurationMs((int) (videoDur * 1000));
                update.setVideoCover(coverUrl);
                update.setVideoUrl(fileUrl);
                update.setHeight(height);
                update.setWidth(width);
                update.setVerticalType(verticalType);
                previewVideoMapper.updateById(update);
                find = true;
            }

        }
        //如果没有找到,可能是 对应的数据还未创建,先把这些信息放在redis,创建数据时再从redis拿数据
        if (!find) {
            MaterialVideo info = new MaterialVideo();
            info.setDurationMs((int) (videoDur * 1000));
            info.setVideoCover(coverUrl);
            info.setVideoUrl(fileUrl);
            info.setHeight(height);
            info.setWidth(width);
            info.setVideoId(mediaId);
            info.setVerticalType(verticalType);
            //放在redis 保存1天
            RedisUtil.setObject(RedisKey.VOD_VIDEO_INFO + mediaId, info, RedisUtil.TIME_DAYS_S);

        }

        logger.info("完成视频截图回调");
    }

    /**
     * 示例
     * {
     * "Status": "success",
     * "IsAudio": false,
     * "VideoId": "25c8c810ab6771ed800a7630a6ac0102",
     * "EventType": "StreamTranscodeComplete",
     * "Size": 3984624,
     * "WatermarkId": "adfa8d367724c411c339abc7d6ea2c2b",
     * "Definition": "HD",
     * "Fps": "25",
     * "StartTime": "2023-02-13T06:25:13Z",
     * "Duration": 15.0,
     * "Bitrate": "2125",
     * "Encrypt": false,
     * "FileUrl": "http://outin-9b4541dca3a211ed8fa100163e10fc78.oss-cn-shenzhen.aliyuncs.com/25c8c810ab6771ed800a7630a6ac0102/bb5a0f22d16347a1b835f076c6a12c43-38397eb35cb740c1a89fb06b7e9254b8-hd.mp4",
     * "Format": "mp4",
     * "FinishTime": "2023-02-13T06:25:20Z",
     * "Extend": "{\"mergeVideoId\":1625018187127066624,\"mergeVideoInfoType\":0,\"videoUploadType\":\"MERGE_VIDEO\",\"userId\":1}",
     * "EventTime": "2023-02-13T06:25:20Z",
     * "Height": 1920,
     * "Width": 1080,
     * "JobId": "2b1825d975464acf95c8731dadd05ca1"
     * }
     *
     * @param callbackMap 回调参数
     * @throws Exception
     */
    @Override
    public void StreamTranscodeCompleteCallback(Map<String, Object> callbackMap) throws Exception {
        logger.info("开始进入视频转码回调:{}", JSONObject.toJSONString(callbackMap));

        //现在只生成1条视频,不需要通过视频转码生成不同的视频,先不处理
        if (true) {
            return;
        }

        String mediaId = callbackMap.get(VideoCallBackEnum.VideoId.getMessage()).toString();
        String fileUrl = callbackMap.get(VideoCallBackEnum.FileUrl.getMessage()).toString();
        if (StrUtil.isNotEmpty(fileUrl) && fileUrl.contains("?")) {
            fileUrl = fileUrl.split("\\?")[0];
            //logger.info(coverUrl);

        }
        //将回调中的http地址改为https
        if (StrUtil.isNotEmpty(fileUrl) && fileUrl.startsWith(VideoConstants.VOD_DOMAIN_NAME_HTTP)) {
            fileUrl = fileUrl.replace(VideoConstants.VOD_DOMAIN_NAME_HTTP, VideoConstants.VOD_DOMAIN_NAME_HTTPS);
        }

        // 获取回调中的自定义参数
        Map<String, Object> extendMap = checkExtendMap(callbackMap);
        logger.info("回调中的自定义参数：" + extendMap);


        Long mergeId = 0L;
        if (extendMap != null) {
            mergeId = (Long) extendMap.getOrDefault(VideoCallBackEnum.MERGE_VIDEO_ID.getMessage(), 0L);
        } else {
            //合成视频 从智能媒体转存到vod ,目前是没有附带自定义参数的,
            //如果找到数据,则认为这是合成视频的回调
            Long id = this.getMergeVideoId(mediaId);
            if (id != null) {
                mergeId = id;
            }
        }


        if (!mergeId.equals(0L)) {
            //有水印的视频 是通过转码获取;
            QueryWrapper<MergeVideoInfo> queryFindWrapper = new QueryWrapper<>();
            queryFindWrapper.lambda().eq(MergeVideoInfo::getMergeVideoId, mergeId)
                    .eq(MergeVideoInfo::getType, 1);
            MergeVideoInfo mergeVideoInfo = mergeVideoInfoMapper.selectOne(queryFindWrapper);
            if (mergeVideoInfo != null) {
                MergeVideoInfo update = new MergeVideoInfo();
                update.setId(mergeVideoInfo.getId());
                update.setMergeStatus(1);
                update.setVideoUrl(fileUrl);
                mergeVideoInfoMapper.updateById(update);
            }

            this.checkMergeVideoStatus(mergeId);
        }
        logger.info("完成视频转码回调");

    }

    @Override
    public void ImageUploadCompleteCallback(Map<String, Object> callbackMap) throws Exception {
        logger.info("开始进入图片上传回调:{}", JSONObject.toJSONString(callbackMap));
        String imageId = (String) callbackMap.get("ImageId");


        // 获取回调中的自定义参数
        Map<String, Object> extendMap = checkExtendMap(callbackMap);
        logger.info("回调中的自定义参数：" + extendMap);
        String uploadType = "0";
        //视频的类型
        if (extendMap != null) {
            uploadType = (String) extendMap.getOrDefault(VideoCallBackEnum.VIDEO_UPLOAD_TYPE.getMessage(), "0");
        }
        logger.info("视频类型:" + uploadType);

        GetImageInfoResponse getImageInfoResponse = VodUtil.getImageinfo(imageId);
        logger.info("getImageInfoResponse的信息：" + JSON.toJSONString(getImageInfoResponse));
        Integer height = getImageInfoResponse.getImageInfo().getMezzanine().getHeight();
        Integer width = getImageInfoResponse.getImageInfo().getMezzanine().getWidth();
        String h = height != null ? String.valueOf(height) : "";
        String w = width != null ? String.valueOf(width) : "";
        //视频方向 0 横屏 1 竖屏
        int verticalType = (width >= height) ? 0 : 1;
        boolean find = false;
        if (VideoCallBackEnum.SOURCE_VIDEO.getMessage().equals(uploadType)) {
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("video_id", imageId);

            SourceVideo video = sourceVideoMappers.selectOne(queryWrapper);
            if (video != null) {
                SourceVideo update = new SourceVideo();
                update.setId(video.getId());
                update.setHeight(h);
                update.setWidth(w);
                update.setVerticalType(verticalType);
                sourceVideoMappers.updateById(update);
                find = true;
            }
        }

        //如果没有找到,可能是 对应的数据还未创建,先把这些信息放在redis,创建数据时再从redis拿数据
        if (!find) {
            MaterialVideo info = new MaterialVideo();
//
//            info.setVideoCover(coverUrl);
            info.setHeight(h);
            info.setWidth(w);
            info.setVideoId(imageId);
            info.setVerticalType(verticalType);
            //放在redis 保存1天
            RedisUtil.setObject(RedisKey.VOD_VIDEO_INFO + imageId, info, RedisUtil.TIME_DAYS_S);

        }


    }


    @Override
    public void run() {

    }

    /**
     * 检查更新合成视频记录的状态
     *
     * @param mergeId
     */
    private void checkMergeVideoStatus(Long mergeId) {
        //检查视频是否都已经完成 (目前只有1条视频)
        QueryWrapper<MergeVideoInfo> queryAllWrapper = new QueryWrapper<>();
        queryAllWrapper.lambda().eq(MergeVideoInfo::getMergeVideoId, mergeId)
                .eq(MergeVideoInfo::getMergeStatus, 1);
        long count = mergeVideoInfoMapper.selectCount(queryAllWrapper);
        //修改合成视频记录的状态:成功
        if (count == 1) {
            MergeVideo find = mergeVideoMapper.selectById(mergeId);
            Duration duration = Duration.between(find.getCreateTime(), LocalDateTime.now());
            long mergeExecMs = duration.toMillis();
            MergeVideo update = new MergeVideo();
            update.setId(mergeId);
            update.setMergeStatus(1);
            update.setMergeExecMs(String.valueOf(mergeExecMs));
            mergeVideoMapper.updateById(update);
        }
    }

    private Long getMergeVideoId(String vodId) {
        //合成视频 从智能媒体转存到vod ,目前是没有附带自定义参数的,
        QueryWrapper<MergeVideoInfo> mergeVideoInfoQueryWrapper = new QueryWrapper<>();
        mergeVideoInfoQueryWrapper.lambda().eq(MergeVideoInfo::getMediaId, vodId).last("limit 1");
        MergeVideoInfo find = mergeVideoInfoMapper.selectOne(mergeVideoInfoQueryWrapper);
        //如果找到数据,则认为这是合成视频的回调
        if (find != null) {
            return find.getMergeVideoId();

        }
        return null;
    }

    /**
     * 解析回调中的自定义参数
     *
     * @param callbackMap
     * @return
     */
    private Map<String, Object> checkExtendMap(Map<String, Object> callbackMap) {
        Map<String, Object> extendMap = null;
        Object extendObj = callbackMap.get(VideoCallBackEnum.Extend.getMessage());
        if (extendObj != null) {
            if (extendObj instanceof Map) {
                extendMap = (Map<String, Object>) extendObj;
            } else if (extendObj instanceof String) {
                extendMap = JSONObject.parseObject((String) extendObj, Map.class);
            }
        }
        return extendMap;
    }
}
