package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("oss上传签名请求参数")
public class OssSignatureParam implements Serializable {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "上传的文件在oss上的key(即位置)")
    private String key;


}
