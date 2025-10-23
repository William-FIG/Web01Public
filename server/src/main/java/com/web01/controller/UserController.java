package com.web01.controller;

import com.web01.common.R;
import com.web01.entity.User;
import com.web01.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public R profile(@RequestHeader("Authorization") String token) {
        if (token == null || token.isEmpty()) {
            return R.error("未提供token");
        }
        
        // 从Redis获取用户ID
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        Long userId = Long.parseLong(userIdStr);
        User user = userService.getById(userId);
        if (user == null) {
            return R.error("用户不存在");
        }
        
        // 不返回密码
        user.setPassword(null);
        return R.ok().put("user", user);
    }
    
    /**
     * 获取指定用户信息
     */
    @GetMapping("/{id}")
    public R getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return R.error("用户不存在");
        }
        
        // 不返回密码
        user.setPassword(null);
        return R.ok().put("user", user);
    }
    
    /**
     * 获取所有用户列表（管理员功能）
     */
    @GetMapping("")
    public R getAllUsers() {
        List<User> users = userService.list();
        
        // 不返回密码
        users.forEach(user -> user.setPassword(null));
        
        return R.ok().put("data", users);
    }
} 