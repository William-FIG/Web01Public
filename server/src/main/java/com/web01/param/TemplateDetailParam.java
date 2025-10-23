package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("模版详情参数")
public class TemplateDetailParam implements Serializable {

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "模版id",required = true)
    private String id;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "预览视频Id",required = true)
    private Long previewVideoId;

    @ApiModelProperty(value = "用户当前定位的经纬度坐标,用,分隔;纬度在前,经度在后;例如23.05335,113.406186")
    private String coordinate;
}
