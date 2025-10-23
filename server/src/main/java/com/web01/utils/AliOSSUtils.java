package com.web01.utils;

import com.alibaba.fastjson.JSON;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.MatchMode;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PolicyConditions;
import com.aliyun.oss.model.PutObjectResult;
import com.web01.config.AliyunOssConfig;
import com.web01.vo.OssSignatureVo;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.io.InputStream;
import java.util.Date;

/**
 * @Description:
 * @Author: liuweicheng
 * @Date: 2019-09-13 16:20
 */
@SuppressWarnings("all")

@Component
@Log4j2
public class AliOSSUtils {

    private static AliyunOssConfig aliyunConfig;

    public static String USER_QR_TMP = "landscape/qrcode/user/";
    public static String ORDER_QR_TMP = "landscape/qrcode/order/";
    public static String BRAND_QR_TMP = "landscape/qrcode/brand/";
    public static String TICKET_QR_TMP = "landscape/qrcode/ticket/";

    private static String OSS_URL = "";


    private static OSS ossClient = null;

    @Autowired
    public void setAliyunConfig(AliyunOssConfig aliyunConfig) {
        AliOSSUtils.aliyunConfig = aliyunConfig;
        log.info("oss是否使用内网:" + aliyunConfig.isUseInternal());
        OSS_URL = aliyunConfig.getBucketUrl();
    }

    public static OSS getOssClient() {
        if (ossClient == null) {
            synchronized (AliOSSUtils.class) {
                if (ossClient == null) {
                    //是否使用内网
                    String endPoint = aliyunConfig.isUseInternal() ? aliyunConfig.getEndPointInternal() : aliyunConfig.getEndPoint();
                    ossClient = new OSSClientBuilder().build(endPoint, aliyunConfig.getRamAccessKeyId(), aliyunConfig.getRamAccessKeySecret());
                }
            }
        }
        return ossClient;
    }


    public static String uploadImageToOss(InputStream inputStream, String contentType, String key) {

        OSS ossClient = getOssClient();
        long t1 = System.currentTimeMillis();
        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentType(contentType);
        PutObjectResult result = ossClient.putObject(aliyunConfig.getBucketName(), key, inputStream, meta);
        long t2 = System.currentTimeMillis();
        log.info("原文件上传到云结果{}：耗时={}ms", JSON.toJSONString(result), (t2 - t1));
        return OSS_URL + '/' + key;

    }


    /**
     * 获取oss 直传签名
     *
     * @param key 上传文件的位置
     * @return
     */
    public static OssSignatureVo getSignature(String key) {
        OSS ossClient = getOssClient();
        // 指定过期时间，单位为毫秒。本示例以设置过期时间为30分钟为例。
        long expireTime = 30;
        long expireEndTime = System.currentTimeMillis() + expireTime * 1000;
        Date expiration = new Date(expireEndTime);
        PolicyConditions policyConds = new PolicyConditions();
        //限制大小10m
        policyConds.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, 1048576000);
        policyConds.addConditionItem(MatchMode.StartWith, PolicyConditions.COND_KEY, key);
        String postPolicy = ossClient.generatePostPolicy(expiration, policyConds);
        OssSignatureVo signatureVo = new OssSignatureVo();
        String encodedPolicy = BinaryUtil.toBase64String(postPolicy.getBytes());
        String postSignature = ossClient.calculatePostSignature(postPolicy);

        signatureVo.setAccessId(aliyunConfig.getRamAccessKeyId());
        signatureVo.setPolicy(encodedPolicy);
        signatureVo.setSignature(postSignature);
        signatureVo.setServerUrl(aliyunConfig.getBucketUrl());
        signatureVo.setKey(key);
        return signatureVo;

    }
}
