package com.web01.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel("简单的景点信息")
@Data
public class SimpleSights {

    @ApiModelProperty(value = "景点id")
    private Long id;

    @ApiModelProperty(value = "景点名称")
    private String sightsName;
    @ApiModelProperty(value = "景点地址")
    private String address;
    @ApiModelProperty(value = "城市")
    private String city;
    @ApiModelProperty(value = "景点经度")
    private String longitude;

    @ApiModelProperty(value = "景点纬度")
    private String latitude;

    @ApiModelProperty(value = "距离(米)", hidden = false)
    private double distance = 0;
}
