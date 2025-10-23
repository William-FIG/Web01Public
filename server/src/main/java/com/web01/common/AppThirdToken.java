package com.web01.common;

import com.web01.entity.LoginAppUser;
import lombok.Data;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * @Author:hzg 第三方平台登录
 * @Date:Created in 14:41 2024/4/22
 * @Description:
 */
@Data
public class AppThirdToken extends AbstractAuthenticationToken {
    //自定义属性
    private Long id;
    private String platformName;
    private String username;
    private String password;
    private LoginAppUser info;


    public AppThirdToken(String platformName, String password) {
        super(null);
        this.platformName = platformName;
        this.password = password;
    }


    public AppThirdToken(Long id, LoginAppUser info, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.id = id;
        this.info = info;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return info;
    }
}
