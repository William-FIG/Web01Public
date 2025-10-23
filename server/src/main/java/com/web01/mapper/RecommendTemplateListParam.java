package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@ApiModel("模版列表参数(推荐模式)")
public class RecommendTemplateListParam implements Serializable {

    @ApiModelProperty(value = "城市名称,传此参数会返回该城市的所有景点模板")
    private String city;

    @ApiModelProperty(value = "景点id; 当景点id,品牌id,和city为空时返回广告视频模版")
    private String sightsId;

    @ApiModelProperty(value = "品牌id,品牌用户需要传该参数")
    private String brandId;


    @ApiModelProperty(value = "用户当前定位的经纬度坐标,用,分隔;纬度在前,经度在后;例如23.05335,113.406186")
    private String coordinate;


}
