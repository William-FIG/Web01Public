package com.web01.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.web01.entity.LoginUser;
import com.web01.security.RedisKey;
import com.web01.utils.RedisUtil;
import com.web01.entity.LoginAppUser;
import com.web01.entity.LoginSysUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * @Author:hzg 2
 * @Date:Created in 14:01 2022/4/18
 * @Description:
 */
@Component
@Slf4j
public class TokenService {
    // 令牌自定义标识
    private String header = "token";

    // 令牌秘钥
    private String secret = "xxx";

    // 令牌有效期（1天）
    private long expireTime = SECONDS_HOUR * 24 * 30;

    protected static final long SECONDS_MINUTE = 60;
    protected static final long SECONDS_HOUR = SECONDS_MINUTE * 60;

    //如果token有前缀
    private String TOKEN_PREFIX = "Bearer ";

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginSysUser getLoginSysUser(HttpServletRequest request) {
        // 获取请求携带的令牌
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token, LoginUser.USER_TYPE_ADMIN);
            // RedisUtil.

            LoginSysUser user = JSON.parseObject(RedisUtil.get(userKey), LoginSysUser.class);
            return user;
        }
        return null;
    }


    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginAppUser getLoginAppUser(HttpServletRequest request) {
        // 获取请求携带的令牌
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token, LoginUser.USER_TYPE_APP);
            String data = RedisUtil.get(userKey);


            if (StrUtil.isEmpty(data)) {
                userKey = getTokenKey(token, LoginUser.USER_TYPE_THIRD);
                data = RedisUtil.get(userKey);
            }

            LoginAppUser user = JSON.parseObject(data, LoginAppUser.class);
            log.info("user token: --->" + token);
            return user;
        }
        return null;
    }

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginSysUser getLoginUserByToken(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token, LoginUser.USER_TYPE_ADMIN);
            // RedisUtil.
            LoginSysUser user = RedisUtil.get(userKey);
            return user;
        }
        return null;
    }

    /**
     * 设置用户身份信息
     */
    public void setLoginUser(LoginSysUser loginUser) {
        if (loginUser != null && StringUtils.isNotEmpty(loginUser.getToken())) {
            refreshToken(loginUser);
        }
    }

    /**
     * 删除用户身份信息
     */
    public void delLoginUser(String token, String type) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token, type);
            RedisUtil.del(userKey);
        }
    }

    /**
     * 创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser) {
        String token = IdUtil.fastUUID();
        loginUser.setToken(token);
        refreshToken(loginUser);

        return token;
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     *
     * @param loginUser 登录用户
     * @return 令牌
     */
    public void verifyToken(LoginUser loginUser) {
        // 获取令牌过期时间
//        long expireTime = loginUser.getExpireTime();
//        long currentTime = System.currentTimeMillis();
//        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
//            refreshToken(loginUser);
//        }

        refreshToken(loginUser);
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser) {
//        loginUser.setLoginTime(System.currentTimeMillis());
//        loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken(), loginUser.getUserType());
        RedisUtil.set(userKey, JSON.toJSONString(loginUser), expireTime);
    }


    /**
     * 获取请求token
     *
     * @param request
     * @return token
     */
    private String getToken(HttpServletRequest request) {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(TOKEN_PREFIX)) {
            token = token.replace(TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid, String userType) {
        if ("admin".equals(userType)) {
            return RedisKey.ADMIN_TOKEN + uuid;
        } else if ("app".equals(userType)) {
            return RedisKey.APP_TOKEN + uuid;
        } else if ("third".equals(userType)) {
            return RedisKey.APP_THIRD_TOKEN + uuid;
        } else {
            return RedisKey.ADMIN_TOKEN + uuid;
        }

    }


}
