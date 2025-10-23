package com.web01.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author:hzg 2
 * @Date:Created in 11:41 2023/2/13
 * @Description:
 */
@Data
@ApiModel("智能媒体-合成视频信息")
public class IceMergeInfo {


    @ApiModelProperty("用户Id")
    private Long userId;
    @ApiModelProperty("合成视频记录id")
    private Long mergeVideoId;
    @ApiModelProperty("智能媒体中的videoId")
    private String iceVideoId;
    @ApiModelProperty("vode中的videoId")
    private String vodVideoId;


}
