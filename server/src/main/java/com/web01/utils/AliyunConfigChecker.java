package com.web01.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.web01.config.AliyunConfig;
import lombok.extern.slf4j.Slf4j;

/**
 * 阿里云配置检查器
 */
@Slf4j
@Component
public class AliyunConfigChecker {

    @Autowired
    private AliyunConfig aliyunConfig;

    /**
     * 检查阿里云配置
     */
    public void checkAliyunConfig() {
        log.info("开始检查阿里云配置...");
        
        try {
            // 检查基本配置
            if (aliyunConfig == null) {
                log.error("阿里云配置对象为空");
                return;
            }

            // 检查VOD配置
            if (aliyunConfig.getVod() != null) {
                log.info("VOD配置检查通过");
            } else {
                log.warn("VOD配置未找到");
            }

            // 检查AccessKey配置
            if (aliyunConfig.getAccessKey() != null) {
                log.info("AccessKey配置检查通过");
            } else {
                log.warn("AccessKey配置未找到");
            }

            // 检查ICE配置
            if (aliyunConfig.getIce() != null) {
                log.info("ICE配置检查通过");
            } else {
                log.warn("ICE配置未找到");
            }

            log.info("阿里云配置检查完成");
        } catch (Exception e) {
            log.error("检查阿里云配置时发生错误: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取配置建议
     */
    public void getConfigSuggestions() {
        log.info("获取阿里云配置建议...");
        
        try {
            StringBuilder suggestions = new StringBuilder();
            suggestions.append("阿里云配置建议:\n");
            
            // 检查必要的配置项
            if (aliyunConfig.getVod() == null) {
                suggestions.append("- 建议配置VOD相关参数\n");
            }
            
            if (aliyunConfig.getAccessKey() == null) {
                suggestions.append("- 建议配置AccessKey相关参数\n");
            }
            
            if (aliyunConfig.getIce() == null) {
                suggestions.append("- 建议配置ICE相关参数\n");
            }
            
            log.info(suggestions.toString());
        } catch (Exception e) {
            log.error("获取配置建议时发生错误: {}", e.getMessage(), e);
        }
    }
} 