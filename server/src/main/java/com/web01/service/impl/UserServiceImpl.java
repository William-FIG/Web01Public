package com.web01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.User;
import com.web01.mapper.UserMapper;
import com.web01.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户Service实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User findByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return getOne(queryWrapper);
    }

    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (findByUsername(user.getUsername()) != null) {
            return false;
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        
        return save(user);
    }

    @Override
    public String login(String username, String password) {
        User user = findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        
        // 生成token
        String token = UUID.randomUUID().toString();
        // 将用户ID存储到Redis，设置过期时间为1天
        redisTemplate.opsForValue().set("login:token:" + token, user.getId().toString(), 1, TimeUnit.DAYS);
        
        return token;
    }

    @Override
    public User loginAndGetUser(String username, String password) {
        User user = findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        
        // 生成token
        String token = UUID.randomUUID().toString();
        // 将用户ID存储到Redis，设置过期时间为1天
        redisTemplate.opsForValue().set("login:token:" + token, user.getId().toString(), 1, TimeUnit.DAYS);
        
        // 设置token到用户对象
        user.setToken(token);
        
        // 返回一个新的User对象，避免暴露敏感字段
        User responseUser = new User();
        responseUser.setId(user.getId());
        responseUser.setUsername(user.getUsername());
        responseUser.setRole(user.getRole());
        responseUser.setToken(token);
        
        return responseUser;
    }
}
