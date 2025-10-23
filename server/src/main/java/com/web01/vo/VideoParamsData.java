package com.web01.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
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

@ApiModel(value = "合成视频辅助参数", description = "合成视频辅助参数")
public class VideoParamsData {

    @ApiModelProperty(value = "视频尺寸自适应模式类型")
    @JsonAlias({"AdaptMode"})
    private String adaptMode = "Contain";


    @ApiModelProperty(value = "黑边高度")
    private int croppingHeight = 130;


}
