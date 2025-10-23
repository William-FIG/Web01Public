package com.web01.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@ApiModel("修改用户信息参数")
@Data
@Getter
@Setter
public class UpdateUserParam {
    @ApiModelProperty(value = "微信昵称")
    private String userName;

    @ApiModelProperty(value = "微信头像")
    private String avatarUrl;


    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;

}
