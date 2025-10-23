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
@ApiModel("app登录用户")
@Data
public class LoginAppUser extends LoginUser {
    @ApiModelProperty("用户类型: app :app用户 admin:后台用户  third:第三方平台")
    private String userType = "app";
    @ApiModelProperty("登录方式: password :密码登录 sms:验证码登录 wx:微信登录 ")
    private String loginType = "wx";

    @ApiModelProperty("第三方平台名称 ")
    private String platformName;
    @ApiModelProperty("第三方平台id ")
    private Long platformId;
}
