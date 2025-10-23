package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("视频xx+1参数")
public class VideoCountParam implements Serializable {

    public static final int TYPE_PREVIEW = 0;
    public static final int TYPE_MERGE = 1;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "根据 type 填写相应的 id,例如 type=0 填上模版中的预览视频id",required = true)
    private String id;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "0: 模版视频的预览视频 1:合成记录的视频",required = true)
    private Integer type;


}
