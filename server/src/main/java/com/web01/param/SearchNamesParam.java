package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@ApiModel("查询名称重复参数")
public class SearchNamesParam implements Serializable {
    @ApiModelProperty(value = "筛选:名称,多个,分隔")
    private String searchNames;
}
