package com.web01.param;


import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("批量创建上传用户参数")
public class VideoListParam implements Serializable {


    @NotEmpty(message = "参数不能为空")
    @ApiModelProperty(value = "文件列表", required = true)
    private List<VideoParam> videoList;


    @ApiModelProperty(value = "用户id")
    @JsonIgnore
    private Long userId;

    @ApiModelProperty(value = "其它平台的用户openid")
//    @NotEmpty(message = "参数不能为空")
    private String platformOpenid;

}
