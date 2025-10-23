package com.web01.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@RestController
public class ProxyController {  // 代理图片，用于在网页中显示图片
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    @GetMapping("/api/proxy")
    public void proxyImage(@RequestParam("url") String url, @RequestHeader("Authorization") String token, HttpServletResponse response) {
        // 验证token
        if (token == null || token.isEmpty()) {
            response.setStatus(403);
            return;
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            response.setStatus(403);
            return;
        }
        
        try {
            URL imgUrl = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) imgUrl.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            // 针对防盗链图片，强烈建议加上 Referer
            conn.setRequestProperty("Referer", "https://files.2bulu.com/");

            // 设置 Content-Type
            String contentType = conn.getContentType();
            if (contentType != null) {
                // 去掉 charset
                int idx = contentType.indexOf(";");
                if (idx != -1) {
                    contentType = contentType.substring(0, idx);
                }
                response.setContentType(contentType.trim());
            } else {
                response.setContentType("application/octet-stream");
            }

            try (InputStream in = conn.getInputStream(); OutputStream out = response.getOutputStream()) {
                byte[] buf = new byte[4096];
                int len;
                while ((len = in.read(buf)) != -1) {
                    out.write(buf, 0, len);
                }
            }
        } catch (Exception e) {
            response.setStatus(404);
            response.setContentType("text/plain;charset=UTF-8");
            try {
                response.getWriter().write("图片代理失败：" + e.getMessage());
            } catch (Exception ignored) {}
        }
    }
} 