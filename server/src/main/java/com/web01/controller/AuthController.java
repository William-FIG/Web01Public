package com.web01.controller;

import com.web01.common.R;
import com.web01.entity.User;
import com.web01.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public R register(@RequestBody User user) {
        System.out.println("=== AuthController.register() 被调用 ===");
        System.out.println("接收到的用户数据: " + user);
        
        if (user.getUsername() == null || user.getPassword() == null) {
            System.out.println("注册失败：用户名或密码为空");
            return R.error("用户名和密码不能为空");
        }
        
        System.out.println("尝试注册用户: " + user.getUsername());
        if (userService.register(user)) {
            System.out.println("注册成功: " + user.getUsername());
            return R.ok("注册成功");
        } else {
            System.out.println("注册失败：用户名已存在");
            return R.error("用户名已存在");
        }
    }
    
    /**
     * 测试方法
     */
    @GetMapping("/test")
    public R test() {
        System.out.println("=== AuthController.test() 被调用 ===");
        return R.ok("AuthController正常工作");
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R login(@RequestBody Map<String, String> loginForm) {
        System.out.println("收到登录请求: " + loginForm);
        
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        
        if (username == null || password == null) {
            System.out.println("登录失败：用户名或密码为空");
            return R.error("用户名和密码不能为空");
        }
        
        System.out.println("尝试登录用户: " + username);
        User user = userService.loginAndGetUser(username, password);
        if (user == null) {
            System.out.println("登录失败：用户名或密码错误");
            return R.error("用户名或密码错误");
        }

        // 生成 token
        String token = UUID.randomUUID().toString();
        System.out.println("写入Redis: login:token:" + token + " -> " + user.getId());
        redisTemplate.opsForValue().set("login:token:" + token, String.valueOf(user.getId()), 1, TimeUnit.HOURS);
        System.out.println("写入完成");

        // 返回用户和 token
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("username", user.getUsername());
        userData.put("role", user.getRole());

        System.out.println("登录成功，返回token: " + token);
        return R.ok("登录成功")
            .put("token", token)
            .put("user", userData);
    }
} 