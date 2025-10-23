package com.web01.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.web01.entity.WXGetOpenIdRes;
import com.web01.entity.WXGetPhoneRes;
import com.web01.entity.WXPhoneInfo;
import com.web01.entity.WXTokenRes;
import com.web01.security.RedisKey;
import com.web01.common.WxConstants;
import com.web01.utils.AliOSSUtils;
import com.web01.utils.RedisUtil;
import lombok.extern.log4j.Log4j2;
//import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Log4j2
@Component
@PropertySource("classpath:application.yml")
public class WXUtils {
   @Value("${wechat.appId}")
   private String appId;

   @Value("${wechat.secret}")
   private String secret;

   public static final String WeChatBaseUrl = "https://api.weixin.qq.com";
   public static final String Access_TokenUrl = WeChatBaseUrl + "/cgi-bin/token?";
   public static final String GetOpenIdUrl = WeChatBaseUrl + "/sns/jscode2session?";
   public static final String GetUserPhoneNumberUrl = WeChatBaseUrl + "/wxa/business/getuserphonenumber?";
   // 获取小程序二维码 接口B：适用于需要的码数量极多的业务场景
   public static final String WXACODE_UNLIMIT = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=%s";

   public String getOpenId(String code) {
       String url = GetOpenIdUrl + "appid=" + appId +
               "&secret=" + secret +
               "&js_code=" + code +
               "&grant_type=authorization_code";

       String result = OkHttpUtils.get(url);
       if (StringUtils.isEmpty(result)) {
           return null;
       }
       WXGetOpenIdRes res = JSON.parseObject(result, WXGetOpenIdRes.class);
       log.info("openId response:" + res);
       return res.getOpenid();
   }


   public String getAccessToken() {
       String accessToken = RedisUtil.get(RedisKey.WX_ACCESS_TOKEN);
       if (!StringUtils.isEmpty(accessToken)) {
           log.info("wechat access_token_redis :" + accessToken);
           return accessToken;
       }

       String url = Access_TokenUrl + "appid=" + appId +
               "&secret=" + secret +
               "&grant_type=client_credential";

       String result = OkHttpUtils.get(url);
       if (StringUtils.isEmpty(result)) {
           return null;
       }

       WXTokenRes res = JSON.parseObject(result, WXTokenRes.class);
       log.info(" wechat access_token response:" + res);
       if (!StringUtils.isEmpty(res.getAccess_token())) {
           RedisUtil.set(RedisKey.WX_ACCESS_TOKEN, res.getAccess_token(), res.getExpires_in());
       }
       return res.getAccess_token();
   }


   public String getPhoneNumber(String code) {
       String accessToken = getAccessToken();
       if (StringUtils.isEmpty(accessToken)) {
           return null;
       }

       String url = GetUserPhoneNumberUrl + "access_token=" + accessToken;
       Map<String, String> parm = new HashMap<>();
       parm.put("code", code);
       String jsonString = JSON.toJSONString(parm);

       String result = OkHttpUtils.post(url, jsonString);
       if (StringUtils.isEmpty(result)) {
           return null;
       }
       WXGetPhoneRes res = JSON.parseObject(result, WXGetPhoneRes.class);
       log.info("wechat getPhoneNumber response:" + res);
       if (res.getPhone_info() != null) {
           WXPhoneInfo phoneInfo = res.getPhone_info();
           return phoneInfo.getPurePhoneNumber();
       }
       return null;
   }


   /**
    * 获取小程序二维码
    *
    * @param page  小程序页面路径
    * @param scene 参数
    */
   public String getWxacodeUrl(String page, String scene, String ossKey) {
       String accessToken = getAccessToken();
       if (StringUtils.isEmpty(accessToken)) {
           return null;
       }
       // 定义返回值
       String result = null;

       JSONObject data = new JSONObject();
       data.put("width", 800); // 二维码的宽度
       data.put("auto_color", false); // 自动配置线条颜色，如果颜色依然是黑色，则说明不建议配置主色调

       Map<String, Object> line_color = new HashMap<>(); // auto_color 为 false 时生效，使用 rgb 设置颜色 例如 {"r":"xxx","g":"xxx","b":"xxx"} 十进制表示
       line_color.put("r", 0);
       line_color.put("g", 0);
       line_color.put("b", 0);
       data.put("line_color", line_color);

       data.put("is_hyaline", false); // 是否需要透明底色,is_hyaline 为true时，生成透明底色的小程序码
       if (StrUtil.isNotEmpty(scene)) {
           data.put("scene", scene); // 场景值 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，其它字符请自行编码为合法字符（因不支持%，中文无法使用 urlencode 处理，请使用其他编码方式）
       }
       if (StrUtil.isNotEmpty(page)) {
           data.put("page", page);// 必须是已经发布的小程序存在的页面（否则报错），例如 "pages/index/index" ,根路径前不要填加'/',不能携带参数（参数请放在scene字段里），如果不填写这个字段，默认跳主页面
       }
       //默认是true，检查page 是否存在，为 true 时 page 必须是已经发布的小程序存在的页面（否则报错）；为 false 时允许小程序未发布或者 page 不存在， 但page 有数量上限（60000个）请勿滥用。
       data.put("check_path", WxConstants.LITE_QR_CHECK_PATH);
       //要打开的小程序版本。正式版为 "release"，体验版为 "trial"，开发版为 "develop"。默认是正式版。
       data.put("env_version", WxConstants.LITE_ENV_VERSION);

       HttpHeaders headers = new HttpHeaders();
       InputStream inputStream = null;
       long length = 0;
       try {
           RestTemplate restTemplate = new RestTemplate();
           HttpEntity<String> httpEntity = new HttpEntity<>(data.toJSONString(), headers);
           ResponseEntity<byte[]> response = restTemplate.exchange(String.format(WXACODE_UNLIMIT, accessToken), HttpMethod.POST, httpEntity, byte[].class);
           HttpHeaders httpHeaders = response.getHeaders();
           List<String> contentTypeList = httpHeaders.get(HttpHeaders.CONTENT_TYPE);
           length = httpHeaders.getContentLength();

           if (contentTypeList != null && contentTypeList.size() > 0 && contentTypeList.contains("image/jpeg")) {
               log.info("小程序码:返回的是图片");

               inputStream = new ByteArrayInputStream(response.getBody());

               result = AliOSSUtils.uploadImageToOss(inputStream, contentTypeList.get(0), ossKey);

               log.info(result);
           } else {
               Base64.Encoder encoder = Base64.getEncoder();
               String jsonString = encoder.encodeToString(response.getBody());
               try {

                   log.error("小程序码:返回的是json信息: " + cn.hutool.core.codec.Base64.decodeStr(jsonString));
               } catch (Exception e) {
                   log.error("小程序码:json解析失败:" + jsonString);
               }
           }
       } catch (Exception e) {
           e.printStackTrace();
           result = "";
       } finally {
           if (inputStream != null) {
               try {
                   inputStream.close();
               } catch (Exception e) {
                   log.error("关闭输入流失败", e);
               }
           }
       }

       return result;
   }


}
