package com.web01.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel("视频上传凭证参数")
@Data
public class VideoUploadAuthParam {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "文件类型: 0:视频 1:图片", required = true)
    private Integer fileType = 0;

    //    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "上传类型: 0:上传用户视频  1:上传合成视频  2:上传素材视频 3:上传预览视频 4:上传素材音频", hidden = true)
    private String uploadType;

    @ApiModelProperty(value = "用户Id,不需要手动填,服务端根据token获取", hidden = true)
    private Long userId;


//    @ApiModelProperty(value = "标题")
//    private String title;
//
//    @ApiModelProperty(value = "文件名称")
//    private String fileName;


    @ApiModelProperty(value = "文件标签:多个用,分隔", hidden = true)
    private String tags;

    @ApiModelProperty(value = "自定义参数json,后续可能需要更多的自定义信息,例如地点等;目前暂时不用", hidden = true)
    private String userData;


}
