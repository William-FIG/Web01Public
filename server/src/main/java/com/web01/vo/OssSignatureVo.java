package com.web01.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "oss签名结果", description = "小程序上传文件使用")
public class OssSignatureVo {
    @ApiModelProperty("上传的文件路径")
    private String key;
    @ApiModelProperty("oss accessId")
    private String accessId;
    @ApiModelProperty("base64编码")
    private String policy;
    @ApiModelProperty("签名信息")
    private String signature;
    @ApiModelProperty("oss地址")
    private String serverUrl;
}
