package com.web01.utils;


import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.ice20201109.models.SubmitMediaProducingJobRequest;
import com.aliyun.ice20201109.models.SubmitMediaProducingJobResponse;
import com.aliyuncs.vod.model.v20170321.GetImageInfoResponse;
import com.aliyuncs.vod.model.v20170321.GetMezzanineInfoResponse;
import com.aliyuncs.vod.model.v20170321.ProduceEditingProjectVideoRequest;
import com.aliyuncs.vod.model.v20170321.ProduceEditingProjectVideoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.web01.exception.AppRunTimeException;
import com.web01.vo.TimeLineData;
import com.web01.vo.UserData;
import com.web01.vo.VideoParamsData;
import com.web01.entity.MaterialVideo;
import com.web01.entity.SourceVideo;
import com.web01.entity.VideoTemplate;
import com.web01.model.*;
import com.web01.common.VideoConstants;
import com.web01.common.ProduceVideoEnum;
import com.web01.common.VideoCallBackEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @author hzg
 * @version 2023/02/10
 * 合成视频工具
 */
@Log4j2
public class MergeVideoUtils {
    private static final String STYLE_TIME_LENGTH = "timeLength";
    private static final String STYLE_VIDEO_TYPE = "videoType";
    private static final String VIDEO_CUT_IN = "in";
    private static final String VIDEO_CUT_OUT = "out";
    private static final String FADE_IN_EFFECT = "In";
    private static final String FADE_OUT_EFFECT = "Out";
    private static final int DEFAULT_FONT_SIZE = 50;
    private static final String DEFAULT_ICON = "b23ee5bd8bee4e1599dd4c8d560e7d70";

    /**
     * APP合成视频分类
     */
    private static final Long SERVER_MERGE_VIDEO_CATEID = VideoConstants.CATEID_MERGE;


    public static SubmitMediaProducingJobResponse mergeVideoIce(String timeline, String title,
                                                                Map<String, Object> extendMap, int verticalType) throws Exception {
        log.info("开始调用智能媒资-合成视频接口MergeVideoUtils.mergeVideoIce：==-==timeLine:{},----------extendMap:{}", timeline, extendMap);
        
        // 验证必要参数
        if (StrUtil.isEmpty(timeline)) {
            throw new AppRunTimeException("时间线参数不能为空");
        }
        if (StrUtil.isEmpty(title)) {
            throw new AppRunTimeException("视频标题不能为空");
        }
        
        // 通过Timeline创建合成任务
        SubmitMediaProducingJobRequest request = new SubmitMediaProducingJobRequest();

//        输出成品的目标类型。取值：
//        oss-object（客户在阿里云oss bucket下的oss object）
//        vod-media（阿里云vod的媒资）
        request.setOutputMediaTarget("vod-media");
        //OutputMediaConfig：视频合成配置
        Map<String, Object> outputMediaConfig = new HashMap<>(5);
        outputMediaConfig.put("StorageLocation", VideoConstants.STORAGE_LOCATION);
        outputMediaConfig.put("FileName", title + VideoConstants.FILE_SUFFIX_MP4);
        //水印转码
        outputMediaConfig.put("VodTemplateGroupId", VideoConstants.WATERMARK_TRANSCODE_TEMPLATE_ID);

        //横屏
        if (verticalType == 0) {
            outputMediaConfig.put("Width", VideoConstants.DEFAULT_WIDTH);
            outputMediaConfig.put("Height", VideoConstants.DEFAULT_HEIGHT);
        } else {
            //竖屏
            outputMediaConfig.put("Width", VideoConstants.DEFAULT_HEIGHT);
            outputMediaConfig.put("Height", VideoConstants.DEFAULT_WIDTH);
        }

        request.setOutputMediaConfig(JSONObject.toJSONString(outputMediaConfig));

        //时间线
        request.setTimeline(timeline);

        // 自定义参数
        UserData userData = new UserData();
        userData.setExtend(extendMap);
        request.setUserData(JSONArray.toJSONString(userData));

        log.info("userData:{}", JSONObject.toJSON(userData));
        log.info("准备调用阿里云合成视频接口的请求参数:" + JSONObject.toJSONString(request));
        
        try {
            SubmitMediaProducingJobResponse submitMediaProducingJobResponse = VodUtil.defaultIceClient()
                    .submitMediaProducingJob(request);
            log.info("完成调用合成视频接口 MergeVideoUtils.mergeVideo:" + JSONObject.toJSONString(submitMediaProducingJobResponse));
            return submitMediaProducingJobResponse;
        } catch (Exception e) {
            log.error("ICE API调用失败，错误详情：", e);
            log.error("请求参数：timeline={}, title={}, verticalType={}", timeline, title, verticalType);
            log.error("输出配置：{}", JSONObject.toJSONString(outputMediaConfig));
            
            // 如果是400错误，提供更详细的诊断信息
            if (e.getMessage() != null && e.getMessage().contains("400")) {
                log.error("检测到阿里云ICE API 400错误，可能的原因：");
                log.error("1. AccessKey权限不足，请检查RAM用户是否有ICE服务权限");
                log.error("2. 存储位置配置错误：{}", VideoConstants.STORAGE_LOCATION);
                log.error("3. 转码模板配置错误：{}", VideoConstants.WATERMARK_TRANSCODE_TEMPLATE_ID);
                log.error("4. 时间线参数格式错误或素材ID无效");
                log.error("5. 地区配置错误：{}", VideoConstants.REGION_ID);
            }
            
            throw e;
        }
    }


    public static ProduceEditingProjectVideoResponse mergeVideo(String timeline, String title,
                                                                Map<String, Object> extendMap) throws Exception {
        log.info("开始调用合成视频接口MergeVideoUtils.mergeVideo：==-==timeLine:{},----------extendMap:{}", timeline, extendMap);

        ProduceEditingProjectVideoRequest request = new ProduceEditingProjectVideoRequest();

        request.setTitle(title);
        request.setTimeline(timeline);

        //必须在request.setUserDatat之前，因为userData中有参数需要在这里用到，因为userData有长度限制，所以用完合成视频封面图这个参数之后就要移除掉
        request.setMediaMetadata(fillMediaMetadata(extendMap));

        //ProduceConfig：视频合成配置
        Map<String, Object> produceConfig = new HashMap<>(2);
        //水印转码
        produceConfig.put("TemplateGroupId", VideoConstants.WATERMARK_TRANSCODE_TEMPLATE_ID);
        produceConfig.put("Width", VideoConstants.DEFAULT_WIDTH);
        produceConfig.put("Height", VideoConstants.DEFAULT_HEIGHT);
        request.setProduceConfig(JSON.toJSONString(produceConfig));

        // 自定义参数
        UserData userData = new UserData();
        userData.setExtend(extendMap);
        request.setUserData(JSONArray.toJSONString(userData));

        log.info("userData:{}", JSONObject.toJSON(userData));

        log.info("准备调用阿里云合成视频接口的请求参数:" + JSONObject.toJSONString(request));
        ProduceEditingProjectVideoResponse produceEditingProjectVideoResponse = VodUtil.defaultAcsClient()
                .getAcsResponse(request);
        log.info(
                "完成调用合成视频接口 MergeVideoUtils.mergeVideo:" + JSONObject.toJSONString(produceEditingProjectVideoResponse));
        return produceEditingProjectVideoResponse;
    }

    private static String fillMediaMetadata(Map<String, Object> extendMap) {
        Map<String, Object> mediaMetadata = new HashMap<>(2);
        mediaMetadata.put("CateId", SERVER_MERGE_VIDEO_CATEID);

        if (!ObjectUtils.isEmpty(extendMap)) {
            Object mergeVideoCoverObj = extendMap.get(ProduceVideoEnum.MERGE_VIDEO_COVER_VALUE.getMessage());
            if (!ObjectUtils.isEmpty(mergeVideoCoverObj)) {
                String mergeVideoCover = String.valueOf(mergeVideoCoverObj);
                log.info("合成视频的封面图：{}", mergeVideoCover);
                mediaMetadata.put("CoverURL", mergeVideoCover);

                extendMap.remove(ProduceVideoEnum.MERGE_VIDEO_COVER_VALUE.getMessage());
            }
        }

        return JSONArray.toJSONString(mediaMetadata);
    }

    public static String getTimelineJson(List<SourceVideo> sourceVideos, List<MaterialVideo> materialVideos, MaterialVideo music,
                                         VideoTemplate styleVideo, int verticalType) {
        Timeline timeline = new Timeline();

        VideoParamsData videoParamsData = null;
        if (StrUtil.isNotEmpty(styleVideo.getVideoParams())) {
            videoParamsData = JSON.parseObject(styleVideo.getVideoParams(), VideoParamsData.class);
        }
        List<VideoTrack> videoTracks = getVideoTracks(sourceVideos, materialVideos, styleVideo, videoParamsData, verticalType);
        timeline.setVideoTracks(videoTracks);

        List<AudioTrack> audioTracks = getAudioTracksByStyle(styleVideo, music);
        timeline.setAudioTracks(audioTracks);

        List<EffectTrack> effectTracks = getEffectTracksByStyle(styleVideo);
        timeline.setEffectTracks(effectTracks);

        //添加水印 144*144 2024-0124 隐藏水印
        // List<ImageTrack> imageTracks = new ArrayList<>();
        // List<ImageTrackClip> imageTrackClipList = new ArrayList<>();

        // ImageTrackClip imageTrackClip = new ImageTrackClip();
        // imageTrackClip.setWidth(144f);
        // imageTrackClip.setHeight(144f);
        // imageTrackClip.setImageId(VideoConstants.VIDEO_WATERMARK_VIDEO_ID);
        // if (verticalType == 0) {
        //     imageTrackClip.setX(1920f - 200f);
        //     imageTrackClip.setY(1080f - 300f);
        // } else {
        //     imageTrackClip.setX(1080f - 200f);
        //     imageTrackClip.setY(1920f - 300f);
        // }

        // imageTrackClipList.add(imageTrackClip);

        // ImageTrack imageTrack = new ImageTrack();
        // imageTrack.setImageTrackClips(imageTrackClipList);

        // imageTracks.add(imageTrack);
        // timeline.setImageTracks(imageTracks);


        //电影感,加上全局图片:黑边    横屏视频有效
        if (styleVideo.getMovieEffectFlag() && verticalType == 0) {

            int croppingHeight = videoParamsData.getCroppingHeight();

            String bgId = VideoConstants.VIDEO_BLACK_BG_VIDEO_ID_130PX;
            if (croppingHeight == 200) {
                bgId = VideoConstants.VIDEO_BLACK_BG_VIDEO_ID_200PX;
            } else if (croppingHeight == 100) {
                bgId = VideoConstants.VIDEO_BLACK_BG_VIDEO_ID_100PX;
            }

            VideoTrack videoTrack = new VideoTrack();
            List<VideoTrackClip> videoTrackClipList = new ArrayList<>();
            VideoTrackClip bgClip = new VideoTrackClip();
            bgClip.setType("GlobalImage");
            bgClip.setMediaId(bgId);
            videoTrackClipList.add(bgClip);

            videoTrack.setVideoTrackClips(videoTrackClipList);
            timeline.getVideoTracks().add(videoTrack);

        }


        // 在序列化之前确保所有VideoTrackClip都有正确的speed值
        if (timeline.getVideoTracks() != null) {
            for (VideoTrack videoTrack : timeline.getVideoTracks()) {
                if (videoTrack.getVideoTrackClips() != null) {
                    for (VideoTrackClip clip : videoTrack.getVideoTrackClips()) {
                        if (clip.getSpeed() == null || clip.getSpeed() == 0) {
                            log.warn("检测到speed为null或0，强制设置为1.0f");
                            clip.setSpeed(1.0f);
                        }
                    }
                }
            }
        }
        
        String timelineJson = JSON.toJSONString(timeline);
        // 添加调试日志
        log.info("生成的Timeline JSON: {}", timelineJson);
        return timelineJson;
    }

    /**
     * APP 端处理的视频工程数据，可直接进行合并
     *
     * @param param
     * @return
     */
    @SuppressWarnings("unchecked")
    public static void immediatelyMerge(String param) throws Exception {
        Map<String, Object> map = (Map<String, Object>) JSON.parse(param);
        Map<String, Object> projectMap = new ObjectMapper().convertValue((map.get("project")), HashMap.class);
        Map<String, Object> styleMap = new ObjectMapper().convertValue(projectMap.get("style"), HashMap.class);

        Map<String, Object> extendMap = userInfo(map);

        // 模板
        String styleId = (String) styleMap.get("id");
        String musicId = (String) styleMap.get("musicId");
        String timelineMs = (String) styleMap.get("timelineMs");

        // 视频
        List<Object> list = (List<Object>) projectMap.get("videos");
        Timeline timeline = new Timeline();
        timeline.setVideoTracks(getVideoTracksInOrder(list, styleId));
        timeline.setAudioTracks(getAudioTracksByIdAndDuration(musicId, Float.parseFloat(timelineMs)));
        String timelineJson = JSON.toJSONString(timeline);
        mergeVideo(timelineJson, new Date().toString(), extendMap);
    }

    // 可以与 ProduceVideoMainProcess 中的函数合并。 11-10
    private static Map<String, Object> userInfo(Map<String, Object> userMap) {
        Map<String, Object> extendMap = new HashMap<>();
        // 用户的账号信息
        extendMap.put(VideoCallBackEnum.accid.getMessage(), userMap.get("accid"));
        if (!ObjectUtils.isEmpty(userMap.get("tid")))
            extendMap.put(VideoCallBackEnum.tid.getMessage(), userMap.get("tid"));

        extendMap.put(VideoCallBackEnum.EventType.getMessage(), VideoCallBackEnum.ProduceMediaComplete.getMessage());
        extendMap.put(VideoCallBackEnum.mergeType.getMessage(), VideoCallBackEnum.APP_MERGE_VIDEO.getMessage());
        extendMap.put(ProduceVideoEnum.videoFrom.getMessage(), ProduceVideoEnum.pupServer.getMessage());
        return extendMap;
    }

    /**
     * 根据 用户视频、素材、模板 返回视频轨道
     *
     * @param sourceVideos   用户视频
     * @param materialVideos 素材视频
     * @param styleVideo     模板
     * @param verticalType   视频方向  0 横屏 1 竖屏
     * @return
     */
    private static List<VideoTrack> getVideoTracks(List<SourceVideo> sourceVideos, List<MaterialVideo> materialVideos,
                                                   VideoTemplate styleVideo, VideoParamsData videoParamsData, int verticalType) {
        int sourceVideoNum = 0;
        int materialVideoNum = 0;
        float length = -1;
        int type = -1;

        List<VideoTrackClip> videoTrackClipList = new ArrayList<>();
        List<TimeLineData> timelineList = JSON.parseArray(styleVideo.getTimeLine(), TimeLineData.class);

        //遮幅上下高度
        float croppingUp = 0f;
        float croppingDown = 0f;
        //输出内容区域高度
        float contentHeight = 1080f - croppingDown - croppingUp;
        //输出内容区域宽度
        float contentWidth = 1920f;

        float timelineIn = 0f;
        for (TimeLineData time : timelineList) {
            length = time.getTimeLength();
            type = time.getVideoType();

            VideoTrackClip videoTrackClip = new VideoTrackClip();
            // 确保设置默认速度
            videoTrackClip.setSpeed(1.0f);

            boolean isUserVideo = type == 1;

            float videoWidth = 0f;
            float videoHeight = 0f;
            //音量
            String volume = "0";
            if (type == 1) { // 用户视频
                SourceVideo sVideo = sourceVideos.get(sourceVideoNum++);
                //用户镜头使用用户视频设置的音量
                volume = sVideo.getVolume();
                //如果宽高没有数据
                if (StrUtil.isEmpty(sVideo.getWidth())) {
                    // 获取视频信息
                    if (sVideo.getFileType() == 0) {
                        // 这个可以获取到视频宽高,单用户QPS限制为100次/秒。
                        try {
                            GetMezzanineInfoResponse getMezzanineInfoResponse = VodUtil.getMezzanineInfo(sVideo.getVideoId());
                            log.info("getMezzanineInfoResponse信息:" + JSON.toJSONString(getMezzanineInfoResponse));
                            videoWidth = getMezzanineInfoResponse.getMezzanine().getWidth();
                            videoHeight = getMezzanineInfoResponse.getMezzanine().getHeight();
                            //视频流数据不为空
                            if (getMezzanineInfoResponse.getMezzanine().getVideoStreamList() != null && !getMezzanineInfoResponse.getMezzanine().getVideoStreamList().isEmpty()) {
                                GetMezzanineInfoResponse.Mezzanine.VideoStream videoStream = getMezzanineInfoResponse.getMezzanine().getVideoStreamList().get(0);
                                //视频旋转角度
                                String rotate = videoStream.getRotate();
                                //旋转了横竖屏,   宽,高需要对调
                                if ("90".equals(rotate) || "270".equals(rotate)) {
                                    float temp = videoWidth;
                                    videoWidth = videoHeight;
                                    videoHeight = temp;
                                }
                            }
                        } catch (Exception e) {
                            log.error("异常", e);
                        }
                    } else if (sVideo.getFileType() == 1) {
                        //获取图片信息
                        try {
                            GetImageInfoResponse getImageInfoResponse = VodUtil.getImageinfo(sVideo.getVideoId());
                            log.info("getImageInfoResponse的信息：" + JSON.toJSONString(getImageInfoResponse));
                            videoWidth = getImageInfoResponse.getImageInfo().getMezzanine().getWidth();
                            videoHeight = getImageInfoResponse.getImageInfo().getMezzanine().getHeight();
                        } catch (Exception e) {
                            log.error("异常", e);
                        }
                    }

                } else {
                    videoWidth = Float.parseFloat(sVideo.getWidth());
                    videoHeight = Float.parseFloat(sVideo.getHeight());
                }

                //图片
                if (sVideo.getFileType() == 1) {
                    videoTrackClip.setType("Image");
                    videoTrackClip.setDuration(length);
                } else {


                    int durationMs = (int) (length * 1000);
                    if (sVideo.getDurationMs() != null) {
                        durationMs = sVideo.getDurationMs();
                    }

                    handleVideoTrackClip(videoTrackClip, durationMs, length);


                }

                videoTrackClip.setMediaId(sVideo.getVideoId());


            } else if (type == 0) { // 素材视频
                //素材镜头使用模版镜头设置的音量
                volume = String.valueOf(time.getVolume());
                //素材默认从开始位置进行截取
                MaterialVideo materialVideo = materialVideos.get(materialVideoNum++);
                videoTrackClip.setMediaId(materialVideo.getVideoId());

                int durationMs = (int) (length * 1000);
                if (materialVideo.getDurationMs() != null) {
                    durationMs = materialVideo.getDurationMs();
                }

                handleVideoTrackClip(videoTrackClip, durationMs, length);


            }


            //设置音量
            setVolumeEffect(videoTrackClip, volume);

            //用户素材是否横屏
            boolean isLandscape = videoWidth >= videoHeight;

            //视频尺寸自适应方式
            String adaptMode = "crop";
            //模版的视频参数
            if (videoParamsData != null) {
                adaptMode = videoParamsData.getAdaptMode();
            }
            // 验证AdaptMode的值，确保是阿里云ICE API支持的有效值
            if (adaptMode != null && !adaptMode.equals("crop") && !adaptMode.equals("Cover") && !adaptMode.equals("Fill")) {
                log.warn("检测到无效的AdaptMode值: {}, 自动修正为crop", adaptMode);
                adaptMode = "crop";
            }
            //只对用户素材 处理

            if (isUserVideo) {
                if (verticalType == 0) {
                    videoTrackClip.setHeight(1080f);
                    videoTrackClip.setWidth(1920f);
                } else {
                    videoTrackClip.setHeight(1920f);
                    videoTrackClip.setWidth(1080f);
                }


                if ("crop".equals(adaptMode)) {
                    //背景模糊化 - 已禁用
                    // Effect bEffect = EffectUtil.getBackgroundBlurEffect(0.1f);
                    // videoTrackClip.getEffects().add(bEffect);

                    //设置固定的height,width
                    if (verticalType == 0) {
                        videoTrackClip.setHeight(1080f);
                        videoTrackClip.setWidth(1920f);
                    } else {
                        videoTrackClip.setHeight(1920f);
                        videoTrackClip.setWidth(1080f);
                    }
                    //计算x偏移,让Contain 居中
//                        float x = 0f;
//                        float coverWidth = (videoWidth / videoHeight) * 1080f;
//                        x = (1920f - coverWidth) / 2;
//                        videoTrackClip.setX(x);
                }
                videoTrackClip.setAdaptMode(adaptMode);
                log.info("设置AdaptMode:" + adaptMode);
            }
            //电影感,上下黑边 ,输出视频是横屏时有效
            if (styleVideo.getMovieEffectFlag() && verticalType == 0) {


                //Cover：被替换的内容在保持其宽高比的同时填充整个目标区域。如果对象的宽高比与内容框不相匹配，该对象将被剪裁以适应目标区域。
//                (isUserVideo && isLandscape)

                if (!isUserVideo) {
                    //系统素材固定:通过设置输出位置实现上下黑边,和Cover模式
                    videoTrackClip.setX(0f);
                    videoTrackClip.setY(croppingUp);
                    videoTrackClip.setHeight(contentHeight);
                    videoTrackClip.setWidth(contentWidth);
                    videoTrackClip.setAdaptMode("Cover");
                } else {

                    // 2024-01-10 现在上下黑边通过使用全局图片实现 ,不需要再设置输出区域宽高

//                    //用户素材,使用设置的adaptMode
//
//
//
//                    //竖屏用户素材 和   横屏用户素材
//                    if ("Cover".equals(adaptMode) || "Fill".equals(adaptMode)) {
//                        videoTrackClip.setX(0f);
//                        videoTrackClip.setY(croppingUp);
//                        videoTrackClip.setHeight(contentHeight);
//                        videoTrackClip.setWidth(contentWidth);
//                        // videoTrackClip.setAdaptMode(adaptMode);
//                    } else {
//
//                        //Contain下,设置宽高,起始Y点 , 好像就会自动居中
//                        videoTrackClip.setY(croppingUp);
//                        videoTrackClip.setHeight(contentHeight);
//                        videoTrackClip.setWidth(contentWidth);
//
//                    }


                }

            }

            //设置素材对应时间线的位置,避免因为素材的某些计算出错,导致最终合成的视频的时长异常
            videoTrackClip.setTimelineIn(timelineIn);
            float timelineOut = timelineIn + length;
            videoTrackClip.setTimelineOut(timelineOut);
            timelineIn = timelineOut;

            videoTrackClipList.add(videoTrackClip);
        }

        return videoTracks(videoTrackClipList);
    }

    /**
     * 设置视频轨的长度
     *
     * @param videoTrackClip
     * @param videoDurationMs
     * @param timeLengthS
     */
    public static void handleVideoTrackClip(VideoTrackClip videoTrackClip, int videoDurationMs, float timeLengthS) {
        //视频
        // 后续会定一个方法，专门截取用户视频的in和out

        int timeLengthMs = (int) (timeLengthS * 1000);
        int diff = videoDurationMs - timeLengthMs;
        //视频比镜头长  从中间向两侧 截取
        //保留4位小数
        if (diff > 0) {
            float in = Float.valueOf(NumberUtil.roundStr(diff / 2000, 4));
            float out = timeLengthS + in;

            videoTrackClip.setIn(in);
            videoTrackClip.setOut(5.0f);
            // 设置默认速度值为1，避免序列化为0
            videoTrackClip.setSpeed(1.0f);
        } else if (diff < 0) {
            //时长不够,通过变速解决
            float speed = Float.valueOf(NumberUtil.roundStr(videoDurationMs * 1.0f / timeLengthMs, 4));
            log.info("变速:" + speed + ",videoDurationMs=" + videoDurationMs + ",timeLengthMs=" + timeLengthMs);
            log.info("变速后的长度:" + videoDurationMs * speed);
            videoTrackClip.setSpeed(speed);
            videoTrackClip.setDuration(timeLengthS);
            videoTrackClip.setOut(5.0f);
        } else {
            // 设置默认速度值为1，避免序列化为0
            videoTrackClip.setSpeed(1.0f);
            videoTrackClip.setIn(0F);
            videoTrackClip.setOut(5.0f);
        }
    }

    /**
     * 根据 List数组 组合视频的顺序，其中已包括素材
     *
     * @param list 视频数据的数组
     * @return 视频轨道
     */
    public static List<VideoTrack> getVideoTracksInOrder(List list, String styleId) {
        List<VideoTrackClip> videoTrackClipList = new ArrayList<>();

        for (Object o : list) {
            VideoTrackClip vtc = new VideoTrackClip();
            // 确保设置默认速度
            vtc.setSpeed(1.0f);
            HashMap<String, String> map = (HashMap<String, String>) o;

            vtc.setMediaId(map.get("videoId"));
            setVolumeEffect(vtc);

            // 视频的切入切出时间
            if (map.get(VIDEO_CUT_IN) != null)
                vtc.setIn(Float.parseFloat(map.get(VIDEO_CUT_IN)));
            vtc.setOut(5.0f);

            videoTrackClipList.add(vtc);
        }

        return videoTracks(videoTrackClipList);
    }

    /**
     * @param videoTrackClipList 视频轨道的片段
     * @return 视频轨道
     */
    private static List<VideoTrack> videoTracks(List<VideoTrackClip> videoTrackClipList) {
        VideoTrack videoTrack = new VideoTrack();
        videoTrack.setVideoTrackClips(videoTrackClipList);
        List<VideoTrack> videoTrackList = new ArrayList<>();
        videoTrackList.add(videoTrack);
        videoTrack.setTrackExpandMode("AutoSpeed");
        videoTrack.setTrackShortenMode("AutoSpeed");

        return videoTrackList;
    }

    /**
     * 根据 模板(StyleVideo) 获取 滤镜特效
     *
     * @param styleVideo 模板
     * @return 音轨
     */
    private static List<EffectTrack> getEffectTracksByStyle(VideoTemplate styleVideo) {

        List<Effect> effectTrackItems = new ArrayList<>();

        //滤镜
        if (StrUtil.isNotEmpty(styleVideo.getFilterEffect())) {

            Effect effect = EffectUtil.getFilter(styleVideo.getFilterEffect());
            effectTrackItems.add(effect);

        }
        //电影感特效
        if (styleVideo.getMovieEffectFlag()) {
//            Effect effect = EffectUtil.getVFXEffect("movie");
//            effectTrackItems.add(effect);

            //贴边特效
//            Effect effect = EffectUtil.getPadEffect(0.1f, 0.1f);
//            effectTrackItems.add(effect);

        }

        //特效不为空
        if (!effectTrackItems.isEmpty()) {
            List<EffectTrack> trackList = new ArrayList<>();
            EffectTrack effectTrack = new EffectTrack();
            effectTrack.setEffectTrackItems(effectTrackItems);
            trackList.add(effectTrack);
            return trackList;
        }


        return null;
    }

    /**
     * 根据 模板(StyleVideo) 获取音轨
     *
     * @param styleVideo 模板
     * @return 音轨
     */
    private static List<AudioTrack> getAudioTracksByStyle(VideoTemplate styleVideo, MaterialVideo music) {
        AudioTrackClip audioTrackClip = new AudioTrackClip();
        audioTrackClip.setMediaId(music.getVideoId());
        audioTrackClip.setOut(5.0f);
        audioTrackClip.setEffects(EffectUtil.volumeEffectForAudio());

        return audioTracks(audioTrackClip);
    }

    /**
     * 根据 音频Id 和 持续时长 获取音轨
     *
     * @param audioId 音频Id
     * @param cutOut  持续时长
     * @return 音轨
     */
    public static List<AudioTrack> getAudioTracksByIdAndDuration(String audioId, Float cutOut) {
        AudioTrackClip audioTrackClip = new AudioTrackClip();
        audioTrackClip.setMediaId(audioId);
        audioTrackClip.setOut(5.0f);
        audioTrackClip.setEffects(EffectUtil.volumeEffectForAudio());

        return audioTracks(audioTrackClip);
    }

    /**
     * @param audioTrackClip 音频的片段
     * @return 音轨
     */
    private static List<AudioTrack> audioTracks(AudioTrackClip audioTrackClip) {
        List<AudioTrackClip> audioTrackClipList = new ArrayList<>();
        AudioTrack audioTrack = new AudioTrack();
        audioTrack.setAudioTrackClips(audioTrackClipList);
        List<AudioTrack> audioTrackList = new ArrayList<>();
        audioTrackList.add(audioTrack);

        audioTrackClipList.add(audioTrackClip);
        return audioTrackList;
    }

    /**********************************
     * 特效函数
     *********************************************/

    /**
     * 给 用户视频 添加特效
     *
     * @param clip 视频片段
     */
    private static void setEffectsForSource(VideoTrackClip clip) {
        List<Effect> effects = new ArrayList<>();

        effects.add(EffectUtil.fadeEffect(FADE_OUT_EFFECT));
        effects.add(EffectUtil.volumeEffectForVideo());
        effects.add(EffectUtil.fontEffect("HelloWorld!"));

        clip.setEffects(effects);
    }

    /**
     * 给 素材视频 添加特效
     *
     * @param clip 视频片段
     */
    private static void setEffectsForMaterial(VideoTrackClip clip) {
        List<Effect> effects = new ArrayList<>();

//        effects.add(EffectUtil.fadeEffect(FADE_IN_EFFECT));
        effects.add(EffectUtil.volumeEffectForVideo());
//        effects.add(EffectUtil.fontEffect("@Kevin.Z"));

        clip.setEffects(effects);
    }

    /**
     * 给 视频 添加音量特效
     *
     * @param clip 视频片段
     */
    private static void setVolumeEffect(VideoTrackClip clip, String level) {
        List<Effect> effects = new ArrayList<>();
        effects.add(EffectUtil.audioLevel(level));
        clip.setEffects(effects);
    }

    /**
     * 给 视频 添加音量特效
     *
     * @param clip 视频片段
     */
    private static void setVolumeEffect(VideoTrackClip clip) {
        List<Effect> effects = new ArrayList<>();
        effects.add(EffectUtil.volumeEffectForVideo());
        clip.setEffects(effects);
    }

    private static void setEffectForConcurrency(VideoTrackClip clip, String printStr) {
        List<Effect> effects = new ArrayList<>();
        effects.add(EffectUtil.volumeEffectForVideo());

        effects.add(EffectUtil.fontEffectForLogo(printStr, 1920, 2, ProduceVideoEnum.MATERIAL_VIDEO_FLAG.getMessage()));
        effects.add(EffectUtil.fontEffectInBottom("厦门 19.Dec.2018", 1920, 2));

        clip.setEffects(effects);
    }

    /**
     * 根据传入的字符串的长度自动截取需要的字符串
     *
     * @param str 用户名称
     * @return
     */
    public static String getPrintStr(String str) {
        int i;
        double sum = 0;
        String chinese = "[\u4e00-\u9fa5]";
        for (i = 0; i < str.length(); i++) {
            if (sum > 40)
                break;
            String temp = str.substring(i, i + 1);
            if (temp.matches(chinese)) {
                sum += 10;
            } else {
                sum += 5.5;
            }
        }
        final String printStr;
        if (i == str.length()) {
            printStr = str;
        } else {
            printStr = str.substring(0, i - 1) + "..";
        }

        return printStr;
    }

    public static int getChineseCharacterLength(String str) {
        int n = 0;
        String chinese = "[\u4e00-\u9fa5]";
        for (int i = 0; i < str.length(); i++) {
            String temp = str.substring(i, i + 1);
            if (temp.matches(chinese))
                n++;
        }
        return n;
    }

    /***************** 以下几个方法为测试使用 ******************************************/

    public static String getTimelineJson(List<SourceVideo> sourceVideos, String audioId) {
        Timeline timeline = new Timeline();

        List<VideoTrack> videoTracks = getVideoTracksBySourceVideo(sourceVideos, "");
        timeline.setVideoTracks(videoTracks);

        if (audioId != null) {
            List<AudioTrack> audioTracks = getAudioTracksByIdAndDuration(audioId, 30F);
            timeline.setAudioTracks(audioTracks);
        }

        return JSON.toJSONString(timeline);
    }

    private static List<VideoTrack> getVideoTracksBySourceVideo(List<SourceVideo> sourceVideos, String printStr) {
        List<VideoTrackClip> videoTrackClipList = new ArrayList<>();
        VideoTrack videoTrack = new VideoTrack();
        videoTrack.setVideoTrackClips(videoTrackClipList);
        List<VideoTrack> videoTrackList = new ArrayList<>();
        videoTrackList.add(videoTrack);

        for (SourceVideo sv : sourceVideos) {
            VideoTrackClip videoTrackClip = new VideoTrackClip();
            // 确保设置默认速度
            videoTrackClip.setSpeed(1.0f);
            videoTrackClip.setMediaId(sv.getVideoId());
            videoTrackClip.setOut(2F);

            setEffectForConcurrency(videoTrackClip, printStr);

            videoTrackClipList.add(videoTrackClip);
        }

        return videoTrackList;
    }

    public static String timelineJsonVIM(List<SourceVideo> sourceVideos, String audioId, String username) {
        Timeline timeline = new Timeline();

        String printStr = getPrintStr(username);

        List<VideoTrack> videoTracks = getVideoTracksBySourceVideo(sourceVideos, printStr);
        timeline.setVideoTracks(videoTracks);

        List<AudioTrack> audioTracks = getAudioTracksByIdAndDuration(audioId, 6F);
        timeline.setAudioTracks(audioTracks);

//        List<ImageTrack> imageTracks = getImageTracks(1920, 4F, printStr);
//        timeline.setImageTracks(imageTracks);

        List<ImageInfo> imageInfos = new ArrayList<>();
        ImageInfo logo = new ImageInfo();
        logo.setImageId("9ef8fd1671684f2993dc8420b9e9f3a3");
        logo.setWidth(1243);
        logo.setHeight(398);

        ImageInfo qrCode = new ImageInfo();
        qrCode.setImageId("61af2034609e47d6a7186e120b0a674d");

        ImageInfo icon = new ImageInfo();
        icon.setImageId("1915128210624451a1ae6ca29b62a0f0");

        imageInfos.add(logo);
        imageInfos.add(qrCode);
        imageInfos.add(icon);

        List<ImageTrack> imageTracks1 = getImageTracks(imageInfos, 1920, 4F, printStr);
        timeline.setImageTracks(imageTracks1);

        return JSON.toJSONString(timeline);
    }

    /*
     * public static List<ImageTrack> getImageTracks(int width, float timelineIn,
     * String printStr) { List<ImageTrackClip> imageTrackClipList = new
     * ArrayList<>(); ImageTrack imageTrack = new ImageTrack();
     * imageTrack.setImageTrackClips(imageTrackClipList);
     *
     * List<ImageTrack> imageTrackList = new ArrayList<>();
     * imageTrackList.add(imageTrack);
     *
     * int logoWidth = 1243; int logoHeight = 398; ImageTrackClip clipLogo = new
     * ImageTrackClip(); clipLogo.setImageId("9ef8fd1671684f2993dc8420b9e9f3a3");
     * clipLogo.setWidth((float) (width * 0.618)); clipLogo.setHeight((float)
     * (logoHeight * width * 0.618 / logoWidth)); clipLogo.setX((float) (width -
     * width * 0.618) / 2); clipLogo.setY((float) (9 * width / 16 - logoHeight *
     * width * 0.618 / logoWidth) / 4); clipLogo.setTimelineIn(timelineIn);
     *
     * ImageTrackClip clipCode = new ImageTrackClip();
     * clipCode.setImageId("61af2034609e47d6a7186e120b0a674d");
     * clipCode.setWidth((float) (width / 10)); clipCode.setHeight((float) (width /
     * 10)); clipCode.setX((float) (width - width / 10 - 5)); clipCode.setY((float)
     * (width * 9 / 16 - width / 10 - 50)); clipCode.setTimelineIn(timelineIn);
     *
     *
     * ImageTrackClip clipIcon = new ImageTrackClip();
     * clipIcon.setImageId("1915128210624451a1ae6ca29b62a0f0"); // 头像的长度为 width/17
     * clipIcon.setWidth((float) width / 17); clipIcon.setHeight((float) width /
     * 17);
     *
     * // 动态调整图片的左边起始位置 X int n = getChineseCharacterLength(printStr); float beginX
     * = (float) (width / 2 + width / 50 - 0.309 * width + (0.309 * width - width /
     * 25 - width / 17 - width / 50 - width * n / 25 - (printStr.length() - n) *
     * width / 45) / 2); System.err.println(beginX + "_"); clipIcon.setX(beginX);
     *
     * clipIcon.setY((float) (width * 0.133)); clipIcon.setTimelineIn(timelineIn);
     *
     * imageTrackClipList.add(clipLogo); imageTrackClipList.add(clipCode);
     * imageTrackClipList.add(clipIcon);
     *
     * return imageTrackList; }
     */

    /**
     * 图片的宽度是以视频中最大的分辨率为标准，即每次传入的宽度都应该取所有视频的最大值。
     * <p>
     * 调整 logo 的宽：logoWidth = width * 0.618; logo 的高(logoHeight)为等比例缩放。 logo 的
     * X：(width - width * 0.618) / 2; 即 logo 居中显示 logo 的 Y：(9 * width /16 -
     * logoHeight) / 4; 即偏向上方显示。
     * <p>
     * 调整 QRCode 的宽：QRCodeWidth = width / 10; QRCode 的高为等比例缩放（因为为正方形，所以也是 width/10);
     * QRCode 的 X：width - QRCodeWidth - 5; QRCode 的 Y：9 * width / 16 - QRCodeWidth -
     * width / 40; 即右下角显示
     * <p>
     * 调整 icon 的宽：IconWidth = width / 17; icon 的高为等比例缩放。目前从微信上获取的头像是正方形，而且展示在 logo
     * 上的也应该是正方形。
     *
     * @param images     图片信息的数组，第一个是logo，第二个是qrCode，第三个是 icon。 logo需要图片的宽高
     * @param width      视频宽度
     * @param timelineIn 图片切入的时间点
     * @param printStr   用户名称（需要根据用户名称的长度来决定 头像与用户名称 的显示位置）
     * @return
     */
    public static List<ImageTrack> getImageTracks(List<ImageInfo> images, int width, float timelineIn,
                                                  String printStr) {
        ImageInfo logo = images.get(0);
        ImageTrackClip clipLogo = new ImageTrackClip();
        clipLogo.setImageId(logo.getImageId());
        clipLogo.setWidth((float) (width * 0.618));
        clipLogo.setHeight((float) (logo.getHeight() * width * 0.618 / logo.getWidth()));
        clipLogo.setX((float) (width - width * 0.618) / 2);
        clipLogo.setY((float) (9 * width / 16 - logo.getHeight() * width * 0.618 / logo.getWidth()) / 4);
        clipLogo.setTimelineIn(timelineIn);

        ImageInfo qrcode = images.get(1);
        ImageTrackClip clipQrcode = new ImageTrackClip();
        clipQrcode.setImageId(qrcode.getImageId());
        clipQrcode.setWidth((float) (width / 10));
        clipQrcode.setHeight((float) (width / 10));
        clipQrcode.setX((float) (width - width / 10 - 5));
        clipQrcode.setY((float) (9 * width / 16 - width / 10 - width / 40));
        clipQrcode.setTimelineIn(timelineIn);

        ImageInfo icon = images.get(2);
        if (StringUtils.isEmpty(icon.getImageId())) {
            icon.setImageId(DEFAULT_ICON);
        }
        ImageTrackClip clipIcon = new ImageTrackClip();
        clipIcon.setImageId(icon.getImageId());
        clipIcon.setWidth((float) (width / 17));
        clipIcon.setHeight((float) (width / 17));
        int n = getChineseCharacterLength(printStr);
        float beginX = (float) (width / 2 + width / 50 - 0.309 * width + (0.309 * width - width / 25 - width / 17
                - width / 50 - width * n / 25 - (printStr.length() - n) * width / 45) / 2);
        clipIcon.setX(beginX);
        clipIcon.setY((float) ((9 * width / 16 - logo.getHeight() * width * 0.618 / logo.getWidth()) / 4
                + 3 * (logo.getHeight() * width * 0.618 / logo.getWidth()) / 16));
        clipIcon.setTimelineIn(timelineIn);

        List<ImageTrackClip> imageTrackClipList = new ArrayList<>();
        ImageTrack imageTrack = new ImageTrack();
        imageTrack.setImageTrackClips(imageTrackClipList);
        List<ImageTrack> imageTrackList = new ArrayList<>();
        imageTrackList.add(imageTrack);

        imageTrackClipList.add(clipLogo);
        imageTrackClipList.add(clipQrcode);
        imageTrackClipList.add(clipIcon);

        return imageTrackList;
    }

    public static List<ImageTrack> getImageTracksForFashionWeek(List<ImageInfo> images, int width, float timelineIn) {
        ImageInfo qrcode = images.get(0);
        ImageTrackClip clipQrcode = new ImageTrackClip();
        clipQrcode.setImageId(qrcode.getImageId());
        clipQrcode.setWidth((float) (width / 5));
        clipQrcode.setHeight((float) (width / 12.67));
        clipQrcode.setX((float) (width - width / 4));
        clipQrcode.setY((float) (9 * width / 16 - width / 9));
        clipQrcode.setTimelineIn(timelineIn);

        List<ImageTrackClip> imageTrackClipList = new ArrayList<>();
        ImageTrack imageTrack = new ImageTrack();
        imageTrack.setImageTrackClips(imageTrackClipList);
        List<ImageTrack> imageTrackList = new ArrayList<>();
        imageTrackList.add(imageTrack);

        imageTrackClipList.add(clipQrcode);

        return imageTrackList;
    }

    public static List<ImageTrack> getImageTracksForOther(List<ImageInfo> images, int width, float timelineIn) {
        ImageInfo qrcode = images.get(0);
        ImageTrackClip clipQrcode = new ImageTrackClip();
        clipQrcode.setImageId(qrcode.getImageId());
        clipQrcode.setWidth((float) (width / 5));
        clipQrcode.setHeight((float) (width / 20));
        clipQrcode.setX((float) (width - width / 4));
        clipQrcode.setY((float) (9 * width / 16 - width / 2 - width / 64));
        clipQrcode.setTimelineIn(timelineIn);

        List<ImageTrackClip> imageTrackClipList = new ArrayList<>();
        ImageTrack imageTrack = new ImageTrack();
        imageTrack.setImageTrackClips(imageTrackClipList);
        List<ImageTrack> imageTrackList = new ArrayList<>();
        imageTrackList.add(imageTrack);

        imageTrackClipList.add(clipQrcode);

        return imageTrackList;
    }
}
