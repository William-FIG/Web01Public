package com.web01.utils;

import com.web01.exception.AppRunTimeException;
import com.web01.entity.LoginAppUser;
import com.web01.entity.LoginSysUser;
import com.web01.entity.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * @Author:hzg 2
 * @Date:Created in 13:56 2022/4/18
 * @Description:
 */
public class SecurityUtils {

    /**
     * 获取用户ID
     **/
    public static Long getUserId() {

        try {
            if (getAuthentication().getPrincipal() instanceof LoginSysUser) {
                return getLoginSysUser().getId();
            }
            if (getAuthentication().getPrincipal() instanceof LoginAppUser) {
                return getLoginAppUser().getId();
            }

            return null;
        } catch (Exception e) {
            throw new AppRunTimeException("获取用户ID异常");
        }
    }

    /**
     * 获取管理后台:登录用户
     **/
    public static LoginSysUser getLoginSysUser() {
        try {
            return (LoginSysUser) getAuthentication().getPrincipal();
        } catch (Exception e) {
            throw new AppRunTimeException("获取登录用户信息异常");
        }

    }

    /**
     * 获取app登录用户
     **/
    public static LoginAppUser getLoginAppUser() {
        try {
            return (LoginAppUser) getAuthentication().getPrincipal();
        } catch (Exception e) {
            throw new AppRunTimeException("获取登录用户信息异常");
        }

    }

    /**
     * 获取app登录用户
     **/
    public static LoginUser getLoginUser() {
        try {
            return (LoginUser) getAuthentication().getPrincipal();
        } catch (Exception e) {
            throw new AppRunTimeException("获取登录用户信息异常");
        }

    }

    /**
     * 获取Authentication
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }


}
