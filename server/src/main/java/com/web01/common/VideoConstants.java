package com.web01.common;

/**
 * @Author: hzg
 * @Date: 2023/2/8 10:03 上午
 * 视频的一些常量
 */
public class VideoConstants {
    //回调接口地址基址
    public static final String BASE_URL = "http://8.148.213.205";

    //http域名
    public static final String VOD_DOMAIN_NAME_HTTP = "http://vod.llx1888.com";
    //https域名
    public static final String VOD_DOMAIN_NAME_HTTPS = "https://vod.llx1888.com";

    public static final String FILE_SUFFIX_MP4 = ".mp4";

    //分类ID:素材视频
    public static final long CATEID_MATERIAL = 7924; // 暂时使用用户视频的分类ID
    //分类ID:素材音频
    public static final long CATEID_AUDIO = 7925; // 暂时使用用户视频的分类ID
    //分类ID:用户视频
    public static final long CATEID_USER = 7926;
    //分类ID:合成视频
    public static final long CATEID_MERGE = 7928; // 暂时使用用户视频的分类ID
    //分类ID:预览视频
    public static final long CATEID_PREVIEW = 7927; // 暂时使用用户视频的分类ID

    //水印图片 144*144
//    public static final String VIDEO_WATERMARK_VIDEO_ID = "9cd711b03da671ee898d4710b4ab0101";
    public static final String VIDEO_WATERMARK_VIDEO_ID = "118649b05b8771ee85994710b4ab0101";

    //黑边图片 130px
    public static final String VIDEO_BLACK_BG_VIDEO_ID_130PX = "7b9b7e903c1271ee99af4710b4aa0101";

    //黑边图片 100px
    public static final String VIDEO_BLACK_BG_VIDEO_ID_100PX = "7eed8050a62c71eeb48d4710b4ab0101";

    //黑边图片 200px
    public static final String VIDEO_BLACK_BG_VIDEO_ID_200PX = "7edb7ef0a62c71ee9f3e4710b4aa0101";

    //水印转码模版id
//    public static final String WATERMARK_TRANSCODE_TEMPLATE_ID = "33bc95f070310f26f0361d0329800848";
    public static final String WATERMARK_TRANSCODE_TEMPLATE_ID = "VOD_NO_TRANSCODE"; //不需要转码

    //vod存储地址
    public static final String STORAGE_LOCATION = "outin-9f7c1c27a55c11ef8e5700163e14b095.oss-cn-shanghai.aliyuncs.com";

    //默认的地区
    public static final String REGION_ID = "cn-shanghai";


    //合成视频默认宽
    public static final int DEFAULT_WIDTH = 1920;
    //合成视频默认高
    public static final int DEFAULT_HEIGHT = 1080;


}
