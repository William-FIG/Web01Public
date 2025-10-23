package com.web01.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.web01.entity.User;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel("app用户信息Vo(第三方平台登录)")
@Data
public class ThirdUserVo extends User {


    @ApiModelProperty(value = "平台名称")
    private String platformName;

    @ApiModelProperty(value = "是否启用")
    private Boolean enableFlag;

    @ApiModelProperty(value = "密码")
    @JsonIgnore
    private String password;


}
