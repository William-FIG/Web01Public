package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@ApiModel("合成视频查找参数")
public class MergeVideoFindParam implements Serializable {

    @ApiModelProperty(value = "用户id;不需要手动传")
    private Long userId;
    @ApiModelProperty(value = "视频模版id")
    private Long videoTemplateId;

    @ApiModelProperty(value = "描点:合成视频id,如果有该参数,则查找该id之后的数据(不包括该id)")
    private Long anchorId;
    @ApiModelProperty(value = "时间排序: asc 升序 desc 倒序")
    private String timeOrder = "desc";

    @ApiModelProperty(value = "合成状态 1:成功 0:失败 -1:合成中", required = true)
    private Integer mergeStatus;

    @ApiModelProperty(value = "景点id")
    private Long sightsId;

    @ApiModelProperty(value = "品牌id")
    private Long brandId;

    @ApiModelProperty(value = "其它平台的用户openid")
    private String platformOpenid;

}
