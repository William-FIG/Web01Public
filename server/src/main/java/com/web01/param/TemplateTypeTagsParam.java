package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("模版类型设置可用标签参数")
public class TemplateTypeTagsParam implements Serializable {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "模板类型id")
    private Long templateTypeId;


    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "标签id列表", required = true)
    private List<Long> tagsIds;


}
