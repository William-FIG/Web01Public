package com.web01.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Collections;
import java.util.List;


@ApiModel("城市足迹结果")
@Data
public class CityFootprintResult {


    @ApiModelProperty(value = "城市")
    private String city;

    @ApiModelProperty(value = "景点数据列表")
    private List<CityFootprintItem> sightsList= Collections.emptyList();


}
