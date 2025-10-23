package com.web01.config;


import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Author:hzg
 * @Date:Created in 14:03 2020/5/28
 * @Description: 阿里云oss
 */
@Component
@Data
public class AliyunOssConfig {
    @Value("${oss.bucketName}")
    private String bucketName;

    @Value("${oss.bucketUrl}")
    private String bucketUrl;
    @Value("${oss.bucketUrl_internal}")
    private String bucketUrlInternal;

    @Value("${oss.endPoint}")
    private String endPoint;
    @Value("${oss.endPoint_internal}")
    private String endPointInternal;


    @Value("${oss.ram.accessKeyId}")
    private String ramAccessKeyId;

    @Value("${oss.ram.accessKeySecret}")
    private String ramAccessKeySecret;


    @Value("${oss.sts.endpoint}")
    private String stsEndpoint;

    @Value("${oss.sts.roleArn}")
    private String roleArn;
    @Value("${oss.sts.roleSessionName}")
    private String roleSessionName;


    //是否使用oss 内网
    @Value("${oss.useInternal}")
    private boolean useInternal;
}
