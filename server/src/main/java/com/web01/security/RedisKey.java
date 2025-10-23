package com.web01.security;

/**
 * @Author: 杨雄杰
 * @Date: 2021/8/9 10:03 上午
 */
public class RedisKey {
    public static final String ADMIN_TOKEN = "ADMIN_TOKEN:";
    public static final String APP_TOKEN = "APP_TOKEN:";
    public static final String APP_THIRD_TOKEN = "APP_THIRD_TOKEN:";
    public static final String ADMIN_INFO = "ADMIN_INFO:";
    public static final String ADMIN_ID = "ADMIN_ID:";

    public static final String APP_TOKEN_USERID = "APP_TOKEN_USERID:";
    public static final String APP_USERID_TOKEN = "APP_USERID_TOKEN:";

    public static final String SMS_CODE = "app-SMS_CODE:";

    public static final String IMG_CODE = "admin-IMG_CODE:"; //管理后台图片验证码

    public static String SMS_CODE(String type, String phone) {
        return "app-SMS_CODE:" + type + ";" + phone;
    }

    public static final String WX_ACCESS_TOKEN = "wx_accessToken";

    //阿里云 vod 回调
    public static final String VOD_CALLBACK = "vod_callback";

    //阿里云 vod 处理失败的 回调
    public static final String VOD_CALLBACK_ERROR = "vod_callback_error";

    //阿里云 vod 视频信息
    public static final String VOD_VIDEO_INFO = "vod_video_info:";

    //阿里云 vod 合成视频-自定义信息数据
    public static final String VOD_MERGE_VIDEO_INFO = "vod_merge_video_info:";


    //阿里云 vod 回调
    public static final String VOD_MERGE_JOB = "vod_merge_job";

    //阿里云 ice 智能媒体  合成视频 信息
    public static final String ICE_MERGE_INFO = "ice_merge_info:";


    //用户当天的已使用的合成次数
    public static final String USER_MERGE_COUNT = "user_merge_count:";

}
