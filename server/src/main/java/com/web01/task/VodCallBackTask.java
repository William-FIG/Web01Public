package com.web01.task;

import cn.hutool.core.util.ObjectUtil;
import com.web01.task.AliyunVideoCallBackAsync;
import com.web01.security.RedisKey;
import com.web01.utils.RedisUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @description:
 * @author: hzg
 * @time 2023/2/7
 */
@Component("VodCallBackTask")
@Log4j2
public class VodCallBackTask {

    @Autowired
    private AliyunVideoCallBackAsync aliyunVideoCallBackAysnc;

    private boolean isAliyunRunning = false;

    /**
     * 处理redis中保存的vod回调`
     *
     * @param limit 处理多少条消息
     */
    public void handleCallbackTask(String limit) {

        try {
            if (isAliyunRunning) {
                // log.info("handleCallbackTask:之前未执行完成,返回");
                return;
            }

            isAliyunRunning = true;
            int limitS = Integer.parseInt(limit);
            long count = RedisUtil.llen(RedisKey.VOD_CALLBACK);
            long size = limitS < count ? limitS : count;
            if (count > 0) {
                log.info("handleCallbackTask:最多处理多少条" + limit);
            }
            for (int i = 0; i < size; i++) {
                Map msgMap = RedisUtil.rightPopObject(RedisKey.VOD_CALLBACK, Map.class);
                if (ObjectUtil.isNotEmpty(msgMap)) {
                    aliyunVideoCallBackAysnc.videoCallback(msgMap);
                }

            }
//            testVodCallback();
            isAliyunRunning = false;
            if (count > 0) {
                log.info("handleCallbackTask:执行完成");
            }

        } catch (Exception e) {
            log.error("处理vod回调出错");
            isAliyunRunning = false;
            // e.printStackTrace();
            log.error("异常:", e);

        }

    }

    /**
     * 重新设置isAliyunRunning =false 避免
     * handleCallbackTask一直不执行
     */
    public void resetAliyunRunning() {
        this.isAliyunRunning = false;
    }

    private void testVodCallback() {
        Map msgMap = new HashMap();
        msgMap.put("Status", "success");
        msgMap.put("VideoId", "aadbe4c0a5fd71edbfec4701b5bb0102");
        msgMap.put("EventType", "SnapshotComplete");
        msgMap.put("CoverUrl", "http://outin-9b4541dca3a211ed8fa100163e10fc78.oss-cn-shanghai.aliyuncs.com/10a73e90a5d071eda2257621a7ac0102/snapshots/735424cdc1ee40db9f2d8096a13d657c-00002.jpg?Expires=1675658465&OSSAccessKeyId=LTAI4FocoL6tuCdYhuvug6Ee&Signature=vf5PGYGWSgEBvvYhQ27pyioPkpo%3D");
        msgMap.put("Extend", "");

        for (int i = 0; i < 1; i++) {
            if (ObjectUtil.isNotEmpty(msgMap)) {
                aliyunVideoCallBackAysnc.videoCallback(msgMap);
            }

        }
    }
}