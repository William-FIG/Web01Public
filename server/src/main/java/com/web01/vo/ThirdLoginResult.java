package com.web01.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("第三方平台登录结果")
@Data
public class ThirdLoginResult {


    @ApiModelProperty(value = "token")
    private String token;


}
