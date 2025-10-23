package com.web01.service;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleRequest;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.web01.config.AliyunOssConfig;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

/**
 * @Author:hzg
 * @Date:Created in 14:05 2020/5/28
 * @Description:
 */
@Log4j2
@Component
public class StsService {
    @Autowired
    private AliyunOssConfig aliyunConfig;

    @Value("classpath:sts.json")
    private Resource stsRes;

    private JSONObject json = null;

    public JSONObject getJson() {
        if (!ObjectUtils.isEmpty(json)) {
            return json;
        }
        BufferedReader br;
        try {
            System.out.println(stsRes.getURI().getPath());
            br = new BufferedReader(new InputStreamReader(stsRes.getInputStream(), Charset.forName("UTF-8")));
            StringBuffer message = new StringBuffer();
            String line = null;
            while ((line = br.readLine()) != null) {
                message.append(line);
            }
            String defaultString = message.toString();
            String result = defaultString.replace("\r\n", "").replaceAll(" +", "");
            json = JSONObject.parseObject(result);
            log.info("sts.json文件加载成功");
            return json;
        } catch (IOException e) {
            log.error("加载sts.json文件失败", e);
            return null;
        }
    }

    public AssumeRoleResponse getStsToken() {
        String endpoint = aliyunConfig.getStsEndpoint();
        String accessKeyId = aliyunConfig.getRamAccessKeyId();
        String accessKeySecret = aliyunConfig.getRamAccessKeySecret();
        String roleArn = aliyunConfig.getRoleArn();
        String roleSessionName = aliyunConfig.getRoleSessionName();
        String policy = getJson().getString("policy");
        try {
            // 添加endpoint（直接使用STS endpoint，前两个参数留空，无需添加region ID）
            DefaultProfile.addEndpoint("", "Sts", endpoint);

            // 构造default profile（参数留空，无需添加region ID）
            IClientProfile profile = DefaultProfile.getProfile("", accessKeyId, accessKeySecret);
            // 用profile构造client
            DefaultAcsClient client = new DefaultAcsClient(profile);
            final AssumeRoleRequest request = new AssumeRoleRequest();
            request.setSysEndpoint(endpoint);
            request.setSysMethod(MethodType.POST);
            request.setRoleArn(roleArn);
            request.setRoleSessionName(roleSessionName);
            request.setPolicy(policy); // Optional

            final AssumeRoleResponse response = client.getAcsResponse(request);

            System.out.println("Expiration: " + response.getCredentials().getExpiration());
            System.out.println("Access Key Id: " + response.getCredentials().getAccessKeyId());
            System.out.println("Access Key Secret: " + response.getCredentials().getAccessKeySecret());
            System.out.println("Security Token: " + response.getCredentials().getSecurityToken());
            System.out.println("RequestId: " + response.getRequestId());

            return response;
        } catch (ClientException e) {
            System.out.println("Failed：");
            System.out.println("Error code: " + e.getErrCode());
            System.out.println("Error message: " + e.getErrMsg());
            System.out.println("RequestId: " + e.getRequestId());
            log.error("异常:",e);
            //e.printStackTrace();
        }
        return null;
    }

    //sts有效时间3600秒
    //缓存3000秒
//    @EnableCacheService(keyPrefix = "Cache_STS::", expireTime = 3000, fieldKey = "#policy", cacheOperation = EnableCacheService.CacheOperation.QUERY)
    public AssumeRoleResponse getStsTokenByPolicy(int policy) {
        log.info("开始获取STS Token，policy: {}", policy);
        log.info("配置信息: {}", aliyunConfig);
        String endpoint = aliyunConfig.getStsEndpoint();
        
        // 确保endpoint格式正确
        log.info("STS endpoint: {}", endpoint);
        
        try {

            DefaultProfile.addEndpoint("", "Sts", endpoint);

            IClientProfile profile = DefaultProfile.getProfile("", aliyunConfig.getRamAccessKeyId(),
                    aliyunConfig.getRamAccessKeySecret());
            DefaultAcsClient client = new DefaultAcsClient(profile);
            final AssumeRoleRequest request = new AssumeRoleRequest();
            request.setSysEndpoint(endpoint);
            request.setSysMethod(MethodType.POST);
            request.setRoleArn(aliyunConfig.getRoleArn());
            request.setRoleSessionName(aliyunConfig.getRoleSessionName());

            JSONObject json = getJson();
            String policyString = null;

            if (policy == 1) // upload
                policyString = json.getString("uploadPolicy");
            else if (policy == 2) // produce video
                policyString = json.getString("defaultPolicy");
            else if (policy == 4)
                policyString = json.getString("ossFullPolicy");
            else if (policy == 5)
                policyString = json.getString("all");
            else if (policy == 6)
                policyString = json.getString("fullOssVod");
            else if (policy == 11)
                policyString = json.getString("vodReadOnlyAccessPolicy");

            log.info("使用的策略: {}", policyString);
            request.setPolicy(policyString);

            log.info("发送STS请求，RoleArn: {}, RoleSessionName: {}", aliyunConfig.getRoleArn(), aliyunConfig.getRoleSessionName());
            AssumeRoleResponse response = client.getAcsResponse(request);
            log.info("STS Token获取成功");
            return response;
        } catch (ClientException e) {
            log.error("STS Token获取失败");
            log.error("错误代码: {}", e.getErrCode());
            log.error("错误信息: {}", e.getErrMsg());
            log.error("请求ID: {}", e.getRequestId());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            log.error("STS Token获取时发生未知错误", e);
            return null;
        }
    }




}
