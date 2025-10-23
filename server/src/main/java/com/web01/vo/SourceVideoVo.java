package com.web01.vo;

import com.web01.entity.SourceVideo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 素材视频
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data

@ApiModel(value = "SourceVideoVo对象Vo", description = "用户视频")
public class SourceVideoVo extends SourceVideo {


    @ApiModelProperty(value = "筛选:用户昵称")
    private String userNickName;

    @ApiModelProperty(value = "筛选:用户手机")
    private String userPhone;


    @ApiModelProperty(value = "筛选:用户编号")
    private String userNo;
}
