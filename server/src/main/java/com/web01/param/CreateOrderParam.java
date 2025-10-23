package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


@Data
@ApiModel("创建订单参数")
public class CreateOrderParam implements Serializable {


    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "门票id", required = true)
    private Long ticketId;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "门票数量", required = true)
    private Integer ticketCount;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "预订日期,格式yyyy-MM-dd  例如2023-08-20", required = true)
    private String bookDate;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "游客的id列表;(购买多少张门票就需要多少个游客)", required = true)
    private List<Long> visitorIdList;

    @NotNull(message = "不能为空")
    @ApiModelProperty(value = "订单联系方式:手机号", required = true)
    private String phone;

    @ApiModelProperty(value = "订单手机号区号,例如86", required = true)
    @NotNull(message = "不能为空")
    private String countryCode;

    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;

}
