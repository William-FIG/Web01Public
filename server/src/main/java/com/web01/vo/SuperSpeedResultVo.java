package com.web01.vo;

import com.web01.entity.UserMaterialLibrary;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author hzg
 * @since 2024-02-23
 */
@Data

@ApiModel(value = "极速模式模版结果数据", description = "")
public class SuperSpeedResultVo  implements Serializable {


    @ApiModelProperty(value = "横屏模版数据")
    private List<VideoTemplateAppVo> landscapeList;

    @ApiModelProperty(value = "竖屏模版数据")
    private List<VideoTemplateAppVo> portraitList;

}
