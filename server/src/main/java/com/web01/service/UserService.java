package com.web01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.entity.User;

/**
 * 用户Service接口
 */
public interface UserService extends IService<User> {
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);
    
    /**
     * 用户注册
     */
    boolean register(User user);
    
    /**
     * 用户登录
     */
    String login(String username, String password);
    
    /**
     * 用户登录并返回用户信息
     */
    User loginAndGetUser(String username, String password);
} 