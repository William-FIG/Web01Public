package com.web01.common;

/**
 * 视频回调信息
 *
 * @author freshbin
 * @date 2018-10-19 17:16:42
 */
public enum VideoCallBackEnum {

    /**
     * 视频合成回调状态
     */
    Status("Status"),

    /**
     * 视频合成回调状态success
     */
    success("success"),

    /**
     * 视频合成回调状态
     */
    fail("fail"),

    /**
     * Extend
     */
    Extend("Extend"),

    /**
     * VideoId
     */
    VideoId("VideoId"),

    /**
     * FileUrl
     */
    FileUrl("FileUrl"),

    /**
     * accid
     */
    accid("accid"),

    /**
     * country
     */
    country("country"),

    /**
     * province
     */
    province("province"),

    /**
     *
     */
    city("city"),

    /**
     * weather
     */
    weather("weather"),

    /**
     * location,区
     */
    location("location"),

    /**
     * tid
     */
    tid("tid"),

    /**
     * 时间标签
     */
    tagTime("tagTime"),

    /**
     * 回调事件
     */
    EventType("EventType"),

    /**
     * 视频上传完成回调
     */
    FileUploadComplete("FileUploadComplete"),

    /**
     * 视频剪辑合成
     */
    ProduceMediaComplete("ProduceMediaComplete"),

    /**
     * 视频截图完成
     */
    SnapshotComplete("SnapshotComplete"),

    /**
     * 视频单个清晰度转码完成
     */
    StreamTranscodeComplete("StreamTranscodeComplete"),

    /**
     * 图片文件上传成功
     */
    ImageUploadComplete("ImageUploadComplete"),

    /**
     * '0:系统合并，1即时合并',
     */
    mergeType("mergeType"),

    /**
     * 0:系统合并，1即时合并
     */
    SYS_MERGE_VIDEO("0"),

    /**
     * 0:系统合并，1即时合并
     */
    APP_MERGE_VIDEO("1"),

    /**
     * 视频videoid
     */
    MediaId("MediaId"),

    /**
     * 视频封面图
     */
    CoverUrl("CoverUrl"),


    /**
     * 0横屏，1竖屏
     */
    VerticalType("verticalType"),

    /**
     * 景点
     */
    scenicSpot("scenicSpot"),

    /**
     * redis中的key前缀
     * 自定义消息值
     */
    extendMapParam("extendMapParam"),

    /**
     * app用户Id
     */
    USER_ID("userId"),

    /**
     * 合成视频记录Id
     */
    MERGE_VIDEO_ID("mergeVideoId"),

    /**
     * 合成视频记录 信息类型   0 无水印 1 有水印
     */
    MERGE_VIDEO_INFO_TYPE("mergeVideoInfoType"),

    /**
     * 上传视频的类型
     */
    VIDEO_UPLOAD_TYPE("videoUploadType"),

    /**
     * 自定义参数: 上传用户视频，类型 ： 0
     */
    SOURCE_VIDEO("0"),

    /**
     * 上传合成视频， 类型 ：1
     */
    MERGE_VIDEO("1"),

    /**
     * 上传素材视频， 类型 ：2
     */
    MATERIAL_VIDEO("2"),

    /**
     * 上传预览视频， 类型 ：3
     */
    PREVIEW_VIDEO("3"),

    /**
     * 上传素材音频， 类型 ：4
     */
    MATERIAL_AUDIO("4"),

    /**
     * 合成视频时长
     */
    MERGE_VIDEO_MS("mergeVideoMs");


    private String message;

    VideoCallBackEnum(String message) {

        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
