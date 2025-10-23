package com.web01.controller;

import com.web01.common.R;
import com.web01.entity.Route;
import com.web01.service.RouteService;
import com.web01.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import com.web01.config.FileProperties;
import com.web01.entity.User;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/api/route")
@CrossOrigin(origins = "*")
public class RouteController {
    @Autowired
    private RouteService routeService;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private FileProperties fileProperties;
    @Autowired
    private UserService userService;

    @PostMapping("/upload")
    public R uploadRoute(@RequestHeader("Authorization") String token,
                        @RequestParam("file") MultipartFile file,
                        @RequestParam(value = "displayName", required = false) String displayName,
                        @RequestParam(value = "city", required = false) String city,
                        @RequestParam(value = "difficulty", required = false) String difficulty,
                        @RequestParam(value = "length", required = false) String lengthStr,
                        @RequestParam(value = "season", required = false) String season,
                        @RequestParam(value = "tags", required = false) String tags,
                        @RequestParam(value = "description", required = false) String description,
                        @RequestParam(value = "thumbnailUrl", required = false) String thumbnailUrl) throws IOException {
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        Long userId = Long.parseLong(userIdStr);

        // 保存文件到本地，允许.kml文件
        String uploadDir = fileProperties.getUploadPath();
        // 在这里加日志
        System.out.println("当前上传路径: " + uploadDir);
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs(); // 自动创建目录
        }

        // 文件名处理
        String originalFileName = file.getOriginalFilename();
        String ext = "";
        int dotIdx = originalFileName.lastIndexOf('.');
        if (dotIdx != -1) {
            ext = originalFileName.substring(dotIdx);
        }
        String safeFileName = System.currentTimeMillis() + "_" + java.util.UUID.randomUUID().toString().replace("-", "") + ext;
        String filePath = uploadDir + safeFileName;
        file.transferTo(new File(filePath));

        // 暂时禁用KML简化处理
        /*
        String simpleKmlPath = filePath.replace(".kml", "_simple.kml");
        String cmd = String.format("python simplify_kml.py \"%s\" \"%s\"", 
            filePath.replace("\\", "\\\\"), 
            simpleKmlPath.replace("\\", "\\\\"));
        
        try {
            Process process = Runtime.getRuntime().exec(cmd);
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                // 用简化后的KML替换原文件
                Files.move(Paths.get(simpleKmlPath), Paths.get(filePath), 
                    StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("KML处理失败");
        }
        */

        // 解析kml获取路线名（这里只取文件名，实际可解析kml内容）
        String routeName = file.getOriginalFilename();

        // 保存到数据库
        Route route = new Route();
        route.setName(safeFileName);         // 供访问
        route.setDisplayName(originalFileName); // 供展示
        route.setXmlPath(filePath); // 字段名可保留，实际存kml路径
        route.setUserId(userId);
        route.setUploadTime(LocalDateTime.now());
        
        // 新增：存储用户名
        String username = "";
        User user = userService.getById(userId);
        if (user != null) {
            username = user.getUsername();
        }
        route.setUsername(username);
        
        // 处理新增的路线信息字段
        if (displayName != null && !displayName.trim().isEmpty()) {
            route.setDisplayName(displayName);
        }
        
        if (city != null) {
            route.setCity(city);
        }
        
        if (difficulty != null) {
            route.setDifficulty(difficulty);
        }
        
        if (lengthStr != null && !lengthStr.trim().isEmpty()) {
            try {
                route.setLength(Double.parseDouble(lengthStr));
            } catch (NumberFormatException e) {
                route.setLength(0.0);
            }
        }
        
        if (season != null) {
            route.setSeason(season);
        }
        
        if (tags != null) {
            route.setTags(tags);
        }
        
        if (description != null) {
            route.setDescription(description);
        }
        
        if (thumbnailUrl != null) {
            route.setThumbnailUrl(thumbnailUrl);
        }
        
        // 设置默认值
        route.setRating(5.0);
        route.setViewCount(0);
        route.setRecommendFlag(false);
        route.setEnableFlag(true);
        route.setReviewStatus("reviewing"); // 新上传的路线默认为审核中状态
        
        routeService.save(route);

        return R.ok("上传成功");
    }

    /**
     * 查询所有路线或按关键字搜索
     * GET /api/route/list?keyword=xxx
     */
    @GetMapping("/list")
    public R listRoutes(@RequestParam(value = "keyword", required = false) String keyword, 
                       @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        List<Route> routes;
        if (keyword == null || keyword.isEmpty()) {
            routes = routeService.list();
        } else {
            routes = routeService.lambdaQuery()
                    .like(Route::getName, keyword)
                    .list();
        }
        return R.ok().put("data", routes);
    }

    /**
     * 按用户ID查询该用户上传的所有路线
     * GET /api/route/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public R listRoutesByUser(@PathVariable Long userId, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        List<Route> routes = routeService.lambdaQuery()
                .eq(Route::getUserId, userId)
                .list();
        return R.ok().put("data", routes);
    }

    /**
     * 按用户名查询该用户上传的所有路线
     * GET /api/route/username/{username}
     */
    @GetMapping("/username/{username}")
    public R listRoutesByUsername(@PathVariable String username, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        // 假设有 userService 支持按用户名查用户
        User user = userService.lambdaQuery().eq(User::getUsername, username).one();
        if (user == null) {
            return R.ok().put("data", java.util.Collections.emptyList());
        }
        List<Route> routes = routeService.lambdaQuery()
                .eq(Route::getUserId, user.getId())
                .list();
        return R.ok().put("data", routes);
    }

    /**
     * 获取所有路线
     * GET /api/route/all
     */
    @GetMapping("/all")
    public R getAllRoutes(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            List<Route> routes = routeService.list();
            // 为每个路线添加用户名信息
            for (Route route : routes) {
                if (route.getUserId() != null) {
                    User user = userService.getById(route.getUserId());
                    if (user != null) {
                        route.setUsername(user.getUsername());
                    }
                }
            }
            return R.ok().put("data", routes);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取所有路线失败");
        }
    }

    /**
     * 获取推荐路线
     * GET /api/route/recommend
     */
    @GetMapping("/recommend")
    public R getRecommendRoutes(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            // 获取推荐的路线（启用、推荐且审核通过的路线）
            List<Route> routes = routeService.lambdaQuery()
                    .eq(Route::getEnableFlag, true)
                    .eq(Route::getRecommendFlag, true)
                    .eq(Route::getReviewStatus, "approved") // 只显示审核通过的路线
                    .orderByDesc(Route::getViewCount)
                    .orderByDesc(Route::getRating)
                    .last("LIMIT 8") // 限制返回8条推荐路线
                    .list();
            
            // 为每个路线添加用户名信息
            for (Route route : routes) {
                if (route.getUserId() != null) {
                    User user = userService.getById(route.getUserId());
                    if (user != null) {
                        route.setUsername(user.getUsername());
                    }
                }
            }
            return R.ok().put("data", routes);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取推荐路线失败");
        }
    }

    /**
     * 获取单条路线详情，返回kml文件路径
     * GET /api/route/detail/{id}
     */
    @GetMapping("/detail/{id}")
    public R getRouteDetail(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        Route route = routeService.getById(id);
        if (route == null) {
            return R.error("未找到该路线");
        }
        // 获取用户信息
        String absPath = route.getXmlPath();
        String kmlPath = absPath;
        int idx = absPath.lastIndexOf("/uploads/");
        if (idx != -1) {
            kmlPath = absPath.substring(idx);
        }
        // 查询用户名
        String username = "";
        if (route.getUserId() != null) {
            // 假设有 userService
            User user = userService.getById(route.getUserId());
            if (user != null) {
                username = user.getUsername();
            }
        }
        
        // 返回完整的路线信息
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("id", route.getId());
        data.put("name", route.getName());
        data.put("displayName", route.getDisplayName());
        data.put("kmlPath", kmlPath);
        data.put("userId", route.getUserId());
        data.put("username", username);
        data.put("uploadTime", route.getUploadTime());
        return R.ok().put("data", data);
    }

    /**
     * 删除轨迹，仅允许上传者本人删除
     */
    @DeleteMapping("/delete/{id}")
    public R deleteRoute(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        Long userId = Long.parseLong(userIdStr);
        Route route = routeService.getById(id);
        if (route == null) {
            return R.error("轨迹不存在");
        }
        if (!userId.equals(route.getUserId())) {
            return R.error("无权删除他人轨迹");
        }
        // 删除KML文件
        String kmlPath = route.getXmlPath();
        if (kmlPath != null) {
            try {
                java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(kmlPath));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // 删除数据库记录
        routeService.removeById(id);
        return R.ok("删除成功");
    }

    /**
     * 批量清理数据库中无效的路线（文件已被删除）
     * POST /api/route/cleanup
     */
    @PostMapping("/cleanup")
    public R cleanupInvalidRoutes(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        List<Route> routes = routeService.list();
        int count = 0;
        for (Route route : routes) {
            String xmlPath = route.getXmlPath();
            if (xmlPath != null && !new java.io.File(xmlPath).exists()) {
                routeService.removeById(route.getId());
                count++;
            }
        }
        return R.ok("清理完成，删除无效路线数：" + count);
    }

    /**
     * 审核通过路线
     * POST /api/route/approve/{id}
     */
    @PostMapping("/approve/{id}")
    public R approveRoute(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        Route route = routeService.getById(id);
        if (route == null) {
            return R.error("路线不存在");
        }
        
        route.setReviewStatus("approved");
        route.setRecommendFlag(true); // 审核通过的路线自动设置为推荐
        routeService.updateById(route);
        
        return R.ok("路线审核通过成功");
    }

    /**
     * 获取已审核通过的路线列表（用于活动创建时选择）
     * GET /api/route/approved
     */
    @GetMapping("/approved")
    public R getApprovedRoutes(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        List<Route> routes = routeService.lambdaQuery()
                .eq(Route::getReviewStatus, "approved")
                .eq(Route::getEnableFlag, true)
                .list();
        
        return R.ok().put("data", routes);
    }
    
    /**
     * 修复已审核通过但未设置推荐标志的路线
     * POST /api/route/fix-recommend-flag
     */
    @PostMapping("/fix-recommend-flag")
    public R fixRecommendFlag(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            // 查找已审核通过但未设置推荐标志的路线
            List<Route> routes = routeService.lambdaQuery()
                    .eq(Route::getReviewStatus, "approved")
                    .eq(Route::getEnableFlag, true)
                    .eq(Route::getRecommendFlag, false)
                    .list();
            
            int count = 0;
            for (Route route : routes) {
                route.setRecommendFlag(true);
                routeService.updateById(route);
                count++;
            }
            
            return R.ok("修复完成，更新了 " + count + " 条路线的推荐标志");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("修复推荐标志失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取用户收藏的路线
     * GET /api/route/favorites/{username}
     */
    @GetMapping("/favorites/{username}")
    public R getUserFavorites(@PathVariable String username, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            // 这里应该从数据库查询用户的收藏路线
            // 暂时返回空列表，因为还没有实现收藏功能
            return R.ok().put("data", new java.util.ArrayList<>());
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取收藏路线失败：" + e.getMessage());
        }
    }
    
    /**
     * 添加收藏路线
     * POST /api/route/favorite/{routeId}
     */
    @PostMapping("/favorite/{routeId}")
    public R addFavorite(@PathVariable Long routeId, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            // 这里应该将路线添加到用户的收藏中
            // 暂时返回成功，因为还没有实现收藏功能
            return R.ok("收藏成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("收藏失败：" + e.getMessage());
        }
    }
    
    /**
     * 取消收藏路线
     * DELETE /api/route/favorite/{routeId}
     */
    @DeleteMapping("/favorite/{routeId}")
    public R removeFavorite(@PathVariable Long routeId, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            // 这里应该从用户的收藏中移除路线
            // 暂时返回成功，因为还没有实现收藏功能
            return R.ok("取消收藏成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("取消收藏失败：" + e.getMessage());
        }
    }
} 