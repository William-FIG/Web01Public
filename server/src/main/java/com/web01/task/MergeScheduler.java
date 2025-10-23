package com.web01.task;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 视频合成定时任务
 */
@Component
@Log4j2
public class MergeScheduler {

    @Autowired
    private VodMergeTask vodMergeTask;

    @Autowired
    private VodCallBackTask vodCallBackTask;

    /**
     * 每5秒处理一次合成队列
     */
    @Scheduled(fixedRate = 5000) // 每5秒执行一次
    public void processMergeQueue() {
        try {
            log.info("开始处理视频合成队列...");
            vodMergeTask.handleMergeTask("10"); // 每次最多处理10个任务
        } catch (Exception e) {
            log.error("处理视频合成队列时发生错误", e);
            // 如果连续失败，可以考虑暂停一段时间
        }
    }

    /**
     * 每3秒处理一次回调队列
     */
    @Scheduled(fixedRate = 3000)
    public void processCallbackQueue() {
        try {
            log.info("开始处理视频回调队列...");
            vodCallBackTask.handleCallbackTask("10"); // 每次最多处理10个回调
        } catch (Exception e) {
            log.error("处理视频回调队列时出错:", e);
        }
    }

    /**
     * 每分钟重置运行状态，防止任务卡死
     */
    @Scheduled(fixedRate = 60000)
    public void resetTaskStatus() {
        try {
            vodMergeTask.resetAliyunRunning();
            vodCallBackTask.resetAliyunRunning();
            log.debug("重置任务状态");
        } catch (Exception e) {
            log.error("重置任务状态时出错:", e);
        }
    }
} 