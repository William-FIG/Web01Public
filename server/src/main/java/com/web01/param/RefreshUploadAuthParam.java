package com.web01.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel("刷新视频上传凭证参数")
@Data
public class RefreshUploadAuthParam {


    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "videoId")
    private String videoId;


}
