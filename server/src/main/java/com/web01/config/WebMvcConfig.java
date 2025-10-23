package com.web01.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
   
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // 注释掉这个配置，让WebSocket路径正常工作
        // configurer.addPathPrefix("/ws/chat", path -> false);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        System.out.println("addResourceHandlers成功");
        
        // 使用配置文件中的路径，确保路径正确
        String fileUploadPath = "file:" + uploadPath;
        System.out.println("配置的上传路径: " + fileUploadPath);
        
        // 配置根目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(fileUploadPath)
                .setCachePeriod(3600)
                .resourceChain(true);
        
        // 配置 routes 子目录
        String routesPath = "file:" + uploadPath + "routes/";
        registry.addResourceHandler("/uploads/routes/**")
                .addResourceLocations(routesPath)
                .setCachePeriod(3600)
                .resourceChain(true);
                
        // 添加调试信息
        System.out.println("静态资源处理器已配置: /uploads/** -> " + fileUploadPath);
        System.out.println("静态资源处理器已配置: /uploads/routes/** -> " + routesPath);
    }
} 