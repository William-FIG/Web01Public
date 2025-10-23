package com.web01.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author:hzg 2
 * @Date:Created in 11:41 2023/2/13
 * @Description:
 */
@Data
@ApiModel("上传凭证")
public class UploadAuthData {

    @ApiModelProperty("类型: 0 视频 1 图片")
    private String type;

    @ApiModelProperty("请求id")
    private String requestId;


    @ApiModelProperty("视频Id或图片id")
    private String videoId;

    @ApiModelProperty("上传凭证")
    private String uploadAuth;

    @ApiModelProperty("上传地址")
    private String uploadAddress;


    @ApiModelProperty("图片地址:获取图片上传凭证,图片的地址就是该地址")
    private String imageURL;


}
