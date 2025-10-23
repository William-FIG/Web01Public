package com.web01.task;

import cn.hutool.core.util.ObjectUtil;
import com.web01.task.VodVideoMergeAsync;
import com.web01.task.MergeJob;
import com.web01.security.RedisKey;
import com.web01.utils.RedisUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description:
 * @author: hzg
 * @time 2023/2/7
 */
@Component("VodMergeTask")
@Log4j2
public class VodMergeTask {

    @Autowired
    private VodVideoMergeAsync vodVideoMergeAsync;

    private boolean isAliyunRunning = false;

    /**
     * 处理redis中保存的vod合成任务
     *
     * @param limit 处理多少条消息
     */
    public void handleMergeTask(String limit) {

        try {
            if (isAliyunRunning) {
                // log.info("handleMergeTask:之前未执行完成,返回");
                return;
            }

            isAliyunRunning = true;
            int limitS = Integer.parseInt(limit);
            long count = RedisUtil.llen(RedisKey.VOD_MERGE_JOB);
            long size = limitS < count ? limitS : count;
            if (count > 0) {
                log.info("handleMergeTask:最多处理多少条" + limit);
            }
            for (int i = 0; i < size; i++) {
                MergeJob mergeJob = RedisUtil.rightPopObject(RedisKey.VOD_MERGE_JOB, MergeJob.class);
                if (ObjectUtil.isNotEmpty(mergeJob)) {
                    // 检查重试次数，如果超过3次则跳过
                    if (mergeJob.getRetryCount() != null && mergeJob.getRetryCount() >= 3) {
                        log.warn("任务重试次数超过3次，跳过处理: {}", mergeJob);
                        continue;
                    }
                    vodVideoMergeAsync.videoMerge(mergeJob);
                }

            }

            isAliyunRunning = false;
            if (count > 0) {
                log.info("handleMergeTask:执行完成");
            }

        } catch (Exception e) {
            log.error("处理vod合成任务出错");
            isAliyunRunning = false;
            //e.printStackTrace();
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


}