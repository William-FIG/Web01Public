package com.web01.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;


@ApiModel("下级用户信息")
@Data
public class DownUser extends SimpleUser {

    @ApiModelProperty(value = "设置推荐人时间")
    private LocalDateTime setUpUserTime;


}
