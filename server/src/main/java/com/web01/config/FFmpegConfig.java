package com.web01.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ffmpeg")
public class FFmpegConfig {
    private String path = "ffmpeg"; // 默认值

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
} 