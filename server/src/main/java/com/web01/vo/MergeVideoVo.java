package com.web01.vo;

import com.web01.entity.MergeVideo;
import com.web01.entity.MergeVideoInfo;
import com.web01.entity.VideoTemplate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author hzg
 * @since 2023-02-09
 */
@Data

@ApiModel(value = "MergeVideo对象Vo", description = "合成视频")
public class MergeVideoVo extends MergeVideo {


    @ApiModelProperty(value = "筛选:id,多个,分隔")
    private String ids;

    @ApiModelProperty(value = "筛选:用户名称")
    private String userName;

    @ApiModelProperty(value = "筛选:用户昵称")
    private String userNickName;

    @ApiModelProperty(value = "筛选:用户手机")
    private String userPhone;

    @ApiModelProperty(value = "筛选:用户编号")
    private String userNo;

    @ApiModelProperty(value = "关联的模版")
    private VideoTemplate videoTemplate;

    @ApiModelProperty(value = "关联的模版名称")
    private String templateName;

    @ApiModelProperty(value = "模版类型:0: 景点模版 1:品牌模版 2:广告模版 ")
    private Integer templateType;


    @ApiModelProperty(value = "关联的景点名称")
    private String sightsName;

    @ApiModelProperty(value = "关联的品牌名称")
    private String brandName;


    @ApiModelProperty(value = "合成视频的信息")
    private List<MergeVideoInfo> mergeVideoInfoList;
}
