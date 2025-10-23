package com.web01.param;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;


@ApiModel("城市足迹参数")
@Data
public class CityFootprintParam {

    @NotEmpty(message = "不能为空")
    @ApiModelProperty(value = "城市")
    private String city;

    @ApiModelProperty(value = "用户id", hidden = true)
    @JsonIgnore
    private Long userId;
}
