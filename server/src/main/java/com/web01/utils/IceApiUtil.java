package com.web01.utils;

import com.aliyun.ice20201109.Client;
import com.aliyun.ice20201109.models.GetMediaProducingJobRequest;
import com.aliyun.ice20201109.models.GetMediaProducingJobResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * ICE API工具类
 * 用于调用阿里云ICE智能媒体服务API
 */
@Component
@Log4j2
public class IceApiUtil {

    @Value("${aliyun.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.ice.regionId:cn-shanghai}")
    private String regionId;

    @Value("${aliyun.ice.endpoint:ice.cn-shanghai.aliyuncs.com}")
    private String endpoint;

    private Client iceClient;

    /**
     * 获取ICE客户端
     */
    private Client getIceClient() throws Exception {
        if (iceClient == null) {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret)
                    .setRegionId(regionId)
                    .setEndpoint(endpoint);
            iceClient = new Client(config);
        }
        return iceClient;
    }

    /**
     * 获取媒体制作任务详情
     * @param jobId 任务ID
     * @return 任务详情响应
     */
    public GetMediaProducingJobResponse getMediaProducingJob(String jobId) throws Exception {
        try {
            Client client = getIceClient();
            GetMediaProducingJobRequest request = new GetMediaProducingJobRequest()
                    .setJobId(jobId);
            
            GetMediaProducingJobResponse response = client.getMediaProducingJob(request);
            log.info("ICE API调用成功，JobId: {}, 响应: {}", jobId, response.getBody());
            return response;
        } catch (Exception e) {
            log.error("ICE API调用失败，JobId: {}, 错误: {}", jobId, e.getMessage());
            throw e;
        }
    }

    /**
     * 从任务详情中提取MediaId
     * @param jobId 任务ID
     * @return MediaId，如果获取失败返回null
     */
    public String getMediaIdFromJob(String jobId) {
        try {
            GetMediaProducingJobResponse response = getMediaProducingJob(jobId);
            if (response != null && response.getBody() != null) {
                String mediaId = response.getBody().getMediaProducingJob().mediaId;
                log.info("从ICE任务中获取到MediaId: JobId={}, MediaId={}", jobId, mediaId);
                return mediaId;
            }
        } catch (Exception e) {
            log.error("获取ICE MediaId失败: JobId={}, 错误: {}", jobId, e.getMessage());
        }
        return null;
    }
}
