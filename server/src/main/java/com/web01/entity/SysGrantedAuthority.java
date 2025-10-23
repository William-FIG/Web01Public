package com.web01.entity;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;

/**
 * @Author:hzg
 * @Date:Created in 13:33 2021/8/20
 * @Description:
 */
@Data
@ApiModel(description = "sys权限")
public class SysGrantedAuthority implements GrantedAuthority {
    private String perms;

    @Override
    public String getAuthority() {
        return perms;
    }
}
