package com.web01.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
public class StaticResourceController {
    
    @Value("${file.upload-path}")
    private String uploadBasePath;
    
    @GetMapping("/uploads/**")
    public ResponseEntity<Resource> serveFile(HttpServletRequest request) {
        try {
            // 从请求URI中提取文件路径
            String requestURI = request.getRequestURI();
            String filePath = requestURI.substring(requestURI.indexOf("/uploads/") + 9); // 去掉 "/uploads/" 前缀
            
            // 构建完整的文件路径
            String fullPath = uploadBasePath + filePath;
            System.out.println("StaticResourceController: 请求路径 = " + requestURI);
            System.out.println("StaticResourceController: 文件路径 = " + filePath);
            System.out.println("StaticResourceController: 完整路径 = " + fullPath);
            
            Path fileSystemPath = Paths.get(fullPath);
            Resource resource = new UrlResource(fileSystemPath.toUri());
            
            // 如果文件不存在，尝试在 routes 子目录中查找
            if (!resource.exists() || !resource.isReadable()) {
                String routesPath = uploadBasePath + "routes/" + filePath;
                System.out.println("StaticResourceController: 尝试 routes 路径: " + routesPath);
                Path routesFilePath = Paths.get(routesPath);
                resource = new UrlResource(routesFilePath.toUri());
            }
            
            if (resource.exists() && resource.isReadable()) {
                // 根据文件扩展名设置Content-Type
                String contentType = determineContentType(String.valueOf(fullPath));
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                System.out.println("StaticResourceController: 文件不存在或不可读: " + fullPath);
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            System.out.println("StaticResourceController: MalformedURLException: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    private String determineContentType(String path) {
        if (path.endsWith(".kml")) {
            return "application/vnd.google-earth.kml+xml";
        } else if (path.endsWith(".mp4")) {
            return "video/mp4";
        } else if (path.endsWith(".jpg") || path.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (path.endsWith(".png")) {
            return "image/png";
        } else {
            return "application/octet-stream";
        }
    }
} 