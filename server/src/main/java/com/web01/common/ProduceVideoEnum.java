package com.web01.common;

/**
 * 视频合成枚举
 *
 * @author freshbin
 * @date 2018-10-30 11:00:38
 */
public enum ProduceVideoEnum {

    /**
     * 默认省
     */
    DEFAULT_PROVINCE("福建省"),

    /**
     * 默认市
     */
    DEFAULT_CITY("厦门市"),

    /**
     * 默认区
     */
    DEFAULT_LOCATION("湖里区"),

    /**
     * 默认天气
     */
    weather("多云"),

    /**
     * 早上
     */
    morning("早上"),

    /**
     * 定义早上的开始时间
     */
    morningStart("4"),

    /**
     * 定义早上的结束时间
     */
    morningEnd("12"),

    /**
     * 下午
     */
    afternoon("下午"),

    /**
     * 定义下午的开始时间
     */
    afternoonStart("12"),

    /**
     * 定义下午的结束时间
     */
    afternoonEnd("18"),

    /**
     * 晚上
     */
    night("晚上"),

    /**
     * 定义晚上的开始时间
     */
    nightStart("18"),

    /**
     * 定义下午的结束时间
     */
    nightEnd("24"),

    /**
     * 凌晨
     */
    beforeDawn("凌晨"),

    /**
     * 定义凌晨的开始时间
     */
    beforeDawnStart("0"),

    /**
     * 定义下午的结束时间
     */
    beforeDawnEnd("4"),

    /**
     * 时间标签 日
     */
    TAG_TIME_DAY("日"),

    /**
     * 时间标签 夜
     */
    TAG_TIME_NIGHT("夜"),

    /**
     * 默认素材数量
     */
    defaultMaterialVideoCount("5"),

    /**
     * 默认用户视频数量
     */
    defaultSourceVideoCount("5"),

    /**
     * 用户视频个数
     */
    sourceVideoCount("sourceVideoCount"),

    /**
     * 群组还是个人标识
     */
    groupOrUserFlag("flag"),

    /**
     * 群组标识
     */
    groupFlag("1"),

    /**
     * 个人标识
     */
    personFlag("0"),

    /**
     * groupId
     */
    groupId("groupId"),

    /**
     * userId
     */
    userId("userId"),

    /**
     * tid
     */
    tid("tid"),

    /**
     * accid
     */
    accid("accid"),

    /**
     * sourceVideoId
     */
    SOURCE_VIDEO_ID("sourceVideoId"),

    /**
     * 用户视频 1
     */
    SOURCE_VIDEO_FLAG("1"),

    /**
     * 个人素材库 1
     */
    IS_PERSON_MATERIAL("1"),

    /**
     * 用户视频的宽
     */
    SOURCE_VIDEO_WIDTH("sourceVideoWidth"),

    /**
     * 素材 0
     */
    MATERIAL_VIDEO_FLAG("0"),

    /**
     * 标签id
     */
    tagIds("tagIds"),

    /**
     * 标签类型
     */
    tagType("tagType"),

    /**
     * 标签类型为填充类型 ： 3
     */
    supplementaryType("3"),

    /**
     * materialVideoId
     */
    materialVideoId("materialVideoId"),

    /**
     * 模板集合
     */
    styleVideos("styleVideos"),

    /**
     * 模板
     */
    styleVideo("styleVideo"),

    /**
     * indirectVideoId
     */
    indirectVideoId("indirectVideoId"),

    /**
     * indirectVideoId_ticketIds
     */
    indirectVideoId_ticketIds("indirectVideoId_ticketIds"),

    /**
     * videoId_indirectVideoId
     */
    videoId_indirectVideoId("videoId_indirectVideoId"),

    /**
     * 模板id
     */
    styleVideoId("styleVideoId"),

    /**
     * 模板类别id
     */
    styleTypeId("styleTypeId"),

    /**
     * 该段长度timeLength
     */
    timeLength("timeLength"),

    /**
     * 视频类型，0素材，1用户视频videoType
     */
    videoType("videoType"),

    /**
     * 系统素材
     */
    sysVideo("0"),

    /**
     * 用户视频
     */
    uVideo("1"),

    /**
     * 封面截图
     */
    coverUrl("coverUrl"),

    /**
     * 返回客户端的数据结构
     */
    project("project"),

    /**
     * 合成视频的videoId
     */
    projectId("projectId"),

    /**
     * videoId
     */
    videoId("videoId"),

    /**
     * highVideoId
     */
    highVideoId("highVideoId"),

    /**
     * 合成视频的projectUrl
     */
    projectUrl("projectUrl"),

    /**
     * videoUrl
     */
    videoUrl("videoUrl"),

    /**
     * highVideoUrl
     */
    highVideoUrl("highVideoUrl"),

    /**
     * 初次合成视频的默认合成视频
     */
    defaultTimeLine("defaultTimeLine"),

    /**
     * 1920尺寸的视频的二十分之一大小
     */
    DEFAULT_TEXT_SIZE("96"),

    /**
     * 1920
     */
    DEFAULT_WIDTH("1920"),

    /**
     * 1280
     */
    DEFAULT_WIDTH_1280("1280"),

    /**
     * 1080
     */
    DEFAULT_HEIGHT("1080"),

    /**
     * 720
     */
    DEFAULT_HEIGHT_720("720"),

    /**
     * 480
     */
    LITTLE_WX_WIDTH("480"),

    /**
     * 360
     */
    LITTLE_WX__IOS_HEIGHT("360"),

    /**
     * 270
     */
    LITTLE_WX_HEIGHT("270"),

    /**
     * 小程序480尺寸的视频的二十分之一大小
     */
    LITTLE_WX_TEXT_SIZE("24"),

    /**
     * 素材文字水平偏移
     */
    DEFAULT_TEXT_X("0.35"),

    /**
     * 素材文字垂直偏移
     */
    DEFAULT_TEXT_Y("0.45"),

    /**
     * 用户视频文字水平偏移
     */
    SOURCE_VIDEO_TEXT_X("0.6"),

    /**
     * 用户视频文字垂直偏移
     */
    SOURCE_VIDEO_TEXT_Y("0.85"),

    /**
     * 合成视频默认展示文字
     */
    DEFAULT_SHOW_CITY("厦门"),

    /**
     * 合成视频默认结束文字
     */
    DEFAULT_LAST_TEXT("谢谢观看"),

    /**
     * styleList模板集合
     */
    styleList("styleList"),

    /**
     * sourceVideoList用户视频集合
     */
    sourceVideoList("sourceVideoList"),

    /**
     * musicList音乐集合
     */
    MUSIC_LIST("musicList"),

    /**
     * 填充用户视频
     */
    FILL_SOURCE_VIDEO("fillSourceVideo"),

    /**
     * materialVideoList素材集合
     */
    materialVideoList("materialVideoList"),

    /**
     * 个人素材库
     */
    PERSON_MATERIAL_LIST("personMaterialList"),

    /**
     * 即时合成视频
     */
    immediateMerge("1"),

    /**
     * 定时合成视频
     */
    ontimeMerge("0"),

    /**
     * 是否可以编辑合成视频，1则可以编辑，0则不可以编辑
     */
    editMergeVideo("editMergeVideoFlag"),

    /**
     * 是否可以编辑合成视频，1则可以编辑
     */
    canEditMergeVideo("1"),

    /**
     * 是否可以编辑合成视频，0则不可以编辑
     */
    cannotEditMergeVideo("0"),

    /**
     * timeline
     */
    timeline("timeline"),

    /**
     * redis中的key前缀
     */
    timeLineKey("timeLineKey"),

    /**
     * 视频来源value
     */
    pupServer("pupServer"),

    /**
     * 视频来源key
     */
    videoFrom("videoFrom"),

    /**
     * app点击立即合成
     * 正在合成视频，请稍后查看!
     */
    produceVideoIng("正在合成视频，请稍后查看!"),

    /**
     * 服务器域名
     */
    oursDomainName("https://api.act-u.cn"),

    /**
     * 阿里巴巴视频上传回调域名
     */
    alibabaDomainName("http://outin-e8df549fc9d411e8a08a00163e1c35d5.oss-cn-shanghai.aliyuncs.com"),

    /**
     * 该用户最长的一段视频的ms
     */
    maxSourceVideoMs("maxSourceVideoMs"),

    /**
     * 模板集合中用户片段最长时间
     */
    MAX_SOURCE_VIDEO_MS_IN_STYLE("maxSourceVideoMsInStyles"),

    /**
     * 时长
     */
    durationMs("durationMs"),

    /**
     * id
     */
    id("id"),

    /**
     * 店铺storeCode
     */
    storeCode("storeCode"),

    /**
     * 是否含有优惠券
     */
    ticketFlag("ticketFlag"),

    /**
     * 横竖屏标志
     */
    verticalType("verticalType"),

    /**
     * limit 10
     */
    limit10("10"),

    /**
     * 合成视频的位置
     */
    TAG_LOCATION("location"),

    /**
     * 默认显示城市
     */
    DEFAULT_TAG_LOCATION("厦门"),

    /**
     * 1 群组合成视频
     */
    GROUP_FLAG("1"),

    /**
     * 0 个人合成视频
     */
    PERSON_FLAG("0"),

    //start 查找素材的条件
    /**
     * province
     */
    PROVINCE("province"),
    /**
     * city
     */
    CITY("city"),
    /**
     * 区 location
     */
    LOCATION("location"),
    /**
     * 地理位置
     */
    POSITION("position"),
    /**
     * 景点scenicSpot
     */
    SCENIC_SPOT("scenicSpot"),
    /**
     * weather
     */
    WEATHER("weather"),
    /**
     * tagTime
     */
    TAG_TIME("tagTime"),
    /**
     * 模板类别
     */
    STYLE_TYPE("styleType"),

    /**
     * 普通模板
     */
    NORMAL_STYLE_PURPOSE("1"),

    /**
     * 特定模板
     */
    SPECIAL_STYLE_PURPOSE("0"),

    /**
     * 模板缩略名
     */
    LITTLE_TITLE("littleTitle"),
    /**
     * timeLine的素材类别materialType
     */
    MATERIAL_TYPE("materialType"),
    /**
     * 素材在timeLine的位置
     */
    TIMELINE_INDEX("timeLineIndex"),
    //end 查找素材的条件

    /**
     * 人文
     */
    HUMANITY("humanity"),

    /**
     * 合成视频片段音量
     */
    VOLUME_LEVEL("volume"),

    /**
     * 素材对应用户视频位置
     */
    TARGET_INDEX("targetIndex"),

    /**
     * 返回的最大补位素材数量
     */
    MAX_FILL_COUNT("50"),

    /**
     * 一天最多合成次数
     */
    MAX_MERGE_VIDEO_FREQUENCY("100"),

    /**
     * 没有剩余合成次数
     */
    MIX_MERGE_VIDEO_FREQUENCY("0"),

    /**
     * 剩余合成视频次数redisKey前缀
     */
    PREFIX_LEAVE_MERGE_VIDEO("prefixLeaveMergeVideo_"),

    /**
     * 用户信息 key 前缀
     */
    PREFIX_USER_INFO("userInfo_"),

    /**
     * 合成视频封面
     */
    PREFIX_MERGE_VIDEO_COVER("megerVideoCover_"),

    MERGE_VIDEO_COVER_VALUE("mergeVideoCoverValue"),

    /**
     * 用户拍摄视频的景点位置
     * key变量值 accid_position_userScenicSpot
     */
    CACHE_USER_SCENICSPOT_SUFFIX("userScenicSpot"),

    /**
     * 用户拍摄视频的地理位置
     * key变量值 accid_userPosition
     */
    CACHE_USER_POSITION_SUFFIX("userPosition"),

    /**
     * 经纬度前缀
     */
    CACHE_LNG_LAT_SUFFIX("cacheLngLatSuffix_"),

    /**
     * longitude
     */
    LONGITUDE("longitude"),

    /**
     * latitude
     */
    LATITUDE("latitude"),

    /**
     * publicFlag
     */
    MERGE_VIDEO_PUBLIC_FLAG("publicFlag"),

    /**
     * 公开合成视频
     */
    MERGE_VIDEO_PUBLIC("1"),

    /**
     * 不公开合成视频
     */
    MERGE_VIDEO_NO_PUBLIC("0"),

    /**
     * extendMap的值
     */
    EXTENDMAP_PRE_KEY("pre_extend_key_");

    private String message;

    ProduceVideoEnum(String message) {

        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
