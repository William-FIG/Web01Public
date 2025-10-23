package com.web01.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel("下级用户参数")
@Data
public class DownUserParam {

    @ApiModelProperty(value = "搜索文本,同时查找ID和昵称的模糊匹配")
    private String text;

    @ApiModelProperty(value = "用户ID精准匹配")
    private String userNo;

    @ApiModelProperty(value = "昵称模糊匹配")
    private String nickname;

    @ApiModelProperty(value = "昵称模糊匹配",hidden = true)
    private Long userId;
}
