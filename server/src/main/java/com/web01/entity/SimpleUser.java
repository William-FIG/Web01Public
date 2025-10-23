package com.web01.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel("简单的用户信息")
@Data
public class SimpleUser {

    @ApiModelProperty(value = "用户id")
    private Long id;

    @ApiModelProperty(value = "用户ID,编号")
    private String userNo;

    @ApiModelProperty(value = "昵称,默认使用微信昵称")
    private String nickName;

    @ApiModelProperty(value = "头像,默认使用微信头像")
    private String avatarUrl;

    @ApiModelProperty(value = "用户类型: 0:个人用户 1:品牌用户")
    private Integer userType;


}
