package com.web01.entity;

import com.web01.entity.LoginUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author:hzg 2
 * @Date:Created in 13:45 2022/4/18
 * @Description:
 */
@ApiModel("管理后台登录用户")
@Data
public class LoginSysUser extends LoginUser {


    @ApiModelProperty("用户类型: app :app用户 admin:后台用户 ")
    private String userType = "admin";
    @ApiModelProperty("登录方式: password :密码登录 sms:验证码登录 wx:微信登录 ")
    private String loginType = "password";
}
