package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("合成视频参数")
public class MergeVideoParam implements Serializable {
    public static final int MERGE_MODE_SINGLE = 0;
    public static final int MERGE_MODE_SELECTION = 1;
    public static final int MERGE_MODE_SUPER_SPEED = 2;
    public static final int MERGE_MODE_20240827 = 3;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "用户上传的视频 videoId 列表", required = true)
    private List<String> userVideoIdList;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "视频模版id", required = true)
    private Long videoTemplateId;


    @ApiModelProperty(value = "预览视频id;合成同款时使用", required = false)
    private Long previewVideoId;


    @ApiModelProperty(value = "用户上传的视频的音量: 0: 静音 1:原声 ; ")
    private List<String> userVideoVolumeList;

    @ApiModelProperty(value = "用户id")
    private Long userId;


    @ApiModelProperty(value = "合成模式: 0; 单条视频模式  1精选模式 2推荐模式  3 新模式(2024-08-27)",required = true)
    private int mergeMode = 0;


    @ApiModelProperty(value = "其它平台的用户openid")
    private String platformOpenid;

    @ApiModelProperty(value = "选中的音频素材ID")
    private String selectedAudioId;

}
