package com.web01.param;


import com.web01.entity.VideoTemplate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel("模版查询参数")
public class TemplateFindParam extends VideoTemplate {

    public static final int ORDER_BY_SORT_ASC = 1;
    public static final int ORDER_BY_TIME_DESC = 2;


    @ApiModelProperty(value = "排序规则:1 : 按照排序字段 升序  2. 按照创建时间 降序")
    private int sortType = 1;

    @ApiModelProperty(value = "筛选: 查询城市所有景点的模版")
    private String city;

    @ApiModelProperty(value = "筛选: 查询省份所有景点的模版")
    private String province;

}
