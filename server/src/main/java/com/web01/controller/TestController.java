package com.web01.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
public class TestController {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    @GetMapping("/test/file/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return ResponseEntity.status(403).build();
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return ResponseEntity.status(403).build();
        }
        
        try {
            // 构建文件路径
            String uploadDir = uploadPath + "routes/";
            Path filePath = Paths.get(uploadDir).resolve(filename);
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/test/check")
    public String checkFile(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return "未登录或token无效";
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return "token已过期或无效";
        }
        
        String uploadDir = uploadPath + "routes/";
        File dir = new File(uploadDir);
        if (dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) {
                return "目录存在，文件数量: " + files.length + 
                       ", 第一个文件: " + (files.length > 0 ? files[0].getName() : "无");
            }
        }
        return "目录不存在或无法访问";
    }
} 