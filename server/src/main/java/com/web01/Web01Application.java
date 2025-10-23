package com.web01;

import com.web01.utils.AliyunConfigChecker;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.web01.config.FileProperties;
import com.web01.ws.ChatWebSocketHandler;

import java.util.concurrent.Executor;

/**
 * Spring Boot主启动类
 */
@SpringBootApplication
@MapperScan("com.web01.mapper")
@EnableConfigurationProperties(FileProperties.class)
@EnableWebSocket
@EnableScheduling
@EnableAsync
public class Web01Application implements WebSocketConfigurer, CommandLineRunner {
    
    public static void main(String[] args) {
        SpringApplication.run(Web01Application.class, args);
    }
    
    @Autowired
    private AliyunConfigChecker aliyunConfigChecker;

    @Bean
    @Primary
    public ChatWebSocketHandler chatWebSocketHandler() {
        System.out.println("创建ChatWebSocketHandler Bean");
        return new ChatWebSocketHandler();
    }

    /**
     * 视频回调处理线程池
     */
    @Bean("vodCallbackExecutor")
    public Executor vodCallbackExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("vod-callback-");
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 视频合成处理线程池
     */
    @Bean("vodMergeExecutor")
    public Executor vodMergeExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("vod-merge-");
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Override
    public void run(String... args) throws Exception {
        // 应用启动时检查阿里云配置
        aliyunConfigChecker.checkAliyunConfig();
        aliyunConfigChecker.getConfigSuggestions();
    }
    
    @Override

    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        System.out.println("=== 在主应用类中注册WebSocket处理器 ===");
        System.out.println("当前应用类: " + this.getClass().getName());
        
        // 原生WebSocket支持
        registry.addHandler(chatWebSocketHandler(), "/ws/chat/*")
                .setAllowedOrigins("http://localhost:3000", "http://localhost:5173", "http://127.0.0.1:3000", "http://127.0.0.1:5173");
        
        System.out.println("WebSocket处理器注册完成: /ws/chat/*");
        System.out.println("=== WebSocket配置完成 ===");
    }
    
    /**
     * 测试控制器
     */
    @RestController
    public static class TestController {
        @GetMapping("/test")
        public String test() {
            System.out.println("=== 主应用类中的TestController被调用 ===");
            return "主应用类中的控制器正常工作";
        }
    }
}