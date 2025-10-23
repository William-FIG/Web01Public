package com.web01.task;

import com.web01.security.RedisKey;
import com.web01.common.VideoCallBackEnum;
import com.web01.utils.RedisUtil;
import com.web01.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service(value = "AliyunVideoCallBackAysnc")
public class AliyunVideoCallBackAsync {
    private static final Logger logger = LoggerFactory.getLogger(AliyunVideoCallBackAsync.class);

    @Autowired
    private IVideoCallbackService videoCallbackService;

    @Async("vodCallbackExecutor")
    public void videoCallback(Map<String, Object> callbackMap) {
        logger.info("videoCallback:开始");

        try {
            if (callbackMap.get("MessageBody") != null) {
                logger.info("智能媒体-回调");
                if (VideoCallBackEnum.ProduceMediaComplete.getMessage().equals(callbackMap.get(VideoCallBackEnum.EventType.getMessage()))) {
                    logger.info("智能媒体-视频合成回调");
                    videoCallbackService.IceProduceMediaCompleteCallback(callbackMap);
                }
            } else if (VideoCallBackEnum.FileUploadComplete.getMessage()
                    .equals(callbackMap.get(VideoCallBackEnum.EventType.getMessage()))) {
                // 视频上传完成回调
                logger.info("视频上传完成阿里云回调");
                videoCallbackService.FileUploadCompleteCallback(callbackMap);
            }
//            else if (VideoCallBackEnum.ProduceMediaComplete.getMessage()
//                    .equals(callbackMap.get(VideoCallBackEnum.EventType.getMessage()))) {
//                // 视频合成操作
//                logger.info("视频合成完成阿里云回调");
//                videoCallbackService.ProduceMediaCompleteCallback(callbackMap);
//            }

            else if (VideoCallBackEnum.SnapshotComplete.getMessage()
                    .equals(callbackMap.get(VideoCallBackEnum.EventType.getMessage()))) {
                // 视频合成之后截图操作
                logger.info("视频截图阿里云回调");
                videoCallbackService.SnapshotCompleteCallback(callbackMap);
            }
            else if (VideoCallBackEnum.StreamTranscodeComplete.getMessage()
                    .equals(callbackMap.get(VideoCallBackEnum.EventType.getMessage()))) {
                logger.info("视频转码完成阿里云回调");
                videoCallbackService.StreamTranscodeCompleteCallback(callbackMap);
            }
            else if (VideoCallBackEnum.ImageUploadComplete.getMessage()
                    .equals(callbackMap.get(VideoCallBackEnum.EventType.getMessage()))) {
                logger.info("图片上传完成阿里云回调");
                videoCallbackService.ImageUploadCompleteCallback(callbackMap);
            }


        } catch (Exception e) {
            // e.printStackTrace();
            logger.error("异常", e);
            int error_count = (int) callbackMap.getOrDefault("my_vod_error_count", 0);
            logger.info("错误次数:"+error_count);
            if (error_count > 5) {
                logger.info("回调处理失败超过5次,把回调放进错误队列中,停止处理");
                RedisUtil.leftPushObject(RedisKey.VOD_CALLBACK_ERROR, callbackMap);
            } else {
                logger.info("回调处理失败,把回调重新放进redis,错误次数+1");
                error_count++;
                callbackMap.put("my_vod_error_count", error_count);
                RedisUtil.leftPushObject(RedisKey.VOD_CALLBACK, callbackMap);
            }


        }

    }
}
