package com.web01.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 模版镜头数据
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data

@ApiModel(value = "模版镜头数据", description = "模版镜头数据")
public class TimeLineData {

    @ApiModelProperty(value = "镜头位置,从0开始")
    private Integer index;
    @ApiModelProperty(value = "镜头时长,两位小数")
    private Float timeLength;
    @ApiModelProperty(value = "音量:0-1 , 0表示 音量0%, 1表示100%")
    private Float volume;
    @ApiModelProperty(value = "视频类型: 0 素材视频 ,1:用户视频")
    private Integer videoType;
    @ApiModelProperty(value = "素材标签ids: 如果是素材视频,需要填写")
    private String materialType;
    @ApiModelProperty(value = "提示语: 如果是用户视频,需要填写")
    private String tips;
}
