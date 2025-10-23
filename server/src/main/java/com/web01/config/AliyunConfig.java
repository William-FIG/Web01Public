package com.web01.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云配置类
 */
@Data
@Component
@ConfigurationProperties(prefix = "aliyun")
public class AliyunConfig {
    
    /**
     * AccessKey配置
     */
    private AccessKey accessKey = new AccessKey();
    
    /**
     * VOD配置
     */
    private Vod vod = new Vod();
    
    /**
     * ICE配置
     */
    private Ice ice = new Ice();
    
    /**
     * 回调配置
     */
    private Callback callback = new Callback();
    
    @Data
    public static class AccessKey {
        private String accessKeyId;
        private String accessKeySecret;
    }
    
    @Data
    public static class Vod {
        private String regionId;
        private String endpoint;
        private String appId;
    }
    
    @Data
    public static class Ice {
        private String regionId;
        private String endpoint;
    }
    
    @Data
    public static class Callback {
        private String baseUrl;
        private String vodCallbackUrl;
        private String iceCallbackUrl;
    }
} 