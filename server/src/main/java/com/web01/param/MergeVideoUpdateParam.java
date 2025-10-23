package com.web01.param;


import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("合成视频-修改参数")
public class MergeVideoUpdateParam implements Serializable {


    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "合成视频id", required = true)
    private Long id;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "合成视频名称", required = true)
    private String mergeName;

    @ApiModelProperty(value = "用户id")
    @JsonIgnore
    private Long userId;


}
