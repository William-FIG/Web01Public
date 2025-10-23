package com.web01.entity;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * @Author:hzg 2
 * @Date:Created in 13:45 2022/4/18
 * @Description:
 */
@ApiModel("通用的登录用户")
@Data
public class LoginUser implements UserDetails {
    public static final String USER_TYPE_ADMIN = "admin";
    public static final String USER_TYPE_APP = "app";
    public static final String USER_TYPE_THIRD = "third";

    /**
     * 用户ID
     */
    private Long id;

    private boolean enabled;

    @ApiModelProperty("权限")
    private Collection<SysGrantedAuthority> authorities;
    @ApiModelProperty("角色")
    private Collection<String> roles;

    private String password;

    private String userName;
    private String nickName;
    private String avatarUrl;
    private String phone;
    private String userNo;



    @ApiModelProperty("用户类型: app :app用户 admin:后台用户 ")
    private String userType;
    @ApiModelProperty("登录方式: password :密码登录 sms:验证码登录 wx:微信登录 ")
    private String loginType;

    private String token;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    public void setUsername(String username) {
        this.userName = username;
    }

    @Override
    public String getUsername() {
        return this.userName;
    }

    public String getNickName() {
        return this.nickName;
    }

    public String getPhone() {
        return this.phone;
    }
    public String getAvatarUrl() {
        return this.avatarUrl;
    }
    public String getUserNO() {
        return this.userNo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public Long getId() {
        return this.id;
    }
}
