package com.web01.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("第三方登录参数")
public class ThirdLoginParam {


    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "平台名称")
    private String name;


    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "密码;请使用md5加密  (32位小)")
    private String password;


}
