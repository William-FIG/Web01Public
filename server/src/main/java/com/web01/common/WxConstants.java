package com.web01.common;

/**
 * @Author: hzg
 * @Date: 2023/8/25 10:03 上午
 * 微信一些常量
 */
public class WxConstants {


    //用户推广二维码 对应的小程序路径
    public static final String PAGE_USER_QR = "pages/qr/user";

    //品牌推广二维码 对应的小程序路径
    public static final String PAGE_BRAND_QR = "pages/qr/brand";


    //小程序二维码 打开的小程序版本 正式版为 "release"，体验版为 "trial"，开发版为 "develop"。默认是正式版
    public static  String LITE_ENV_VERSION = "release";

    //默认是true，检查page 是否存在，为 true 时 page 必须是已经发布的小程序存在的页面（否则报错）；为 false 时允许小程序未发布或者 page 不存在， 但page 有数量上限（60000个）请勿滥用。
    public static final boolean LITE_QR_CHECK_PATH= false;
}
