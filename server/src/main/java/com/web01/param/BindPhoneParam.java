package com.web01.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel("绑定手机号参数")
@Data
public class BindPhoneParam {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "小程序获取的手机号授权code", required = true)
    private String phoneCode;


    @ApiModelProperty(value = "微信昵称")
    private String nickName;


    @ApiModelProperty(value = "微信头像")
    private String avatarUrl;

    @ApiModelProperty(value = "手机号", hidden = true)
    private String phone;
    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;

}
