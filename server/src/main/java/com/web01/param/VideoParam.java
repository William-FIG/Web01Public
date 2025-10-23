package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("创建上传用户视频参数")
public class VideoParam implements Serializable {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "视频id (vod)", required = true)
    private String videoId;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "视频url", required = true)
    private String videoUrl;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "文件类型: 0 视频 1图片", required = true)
    private Integer fileType;

    @ApiModelProperty(value = "视频方向 0 横屏 1 竖屏")
    private Integer verticalType;

    @ApiModelProperty(value = "视频时长(ms)", required = true)
    private Integer durationMs;


    @ApiModelProperty(value = "视频宽")
    private String width;

    @ApiModelProperty(value = "视频高")
    private String height;



    @ApiModelProperty(value = "视频名称(在素材库的名称,不填默认使用vod的id)", required = false)
    private String videoName;

    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;


}
