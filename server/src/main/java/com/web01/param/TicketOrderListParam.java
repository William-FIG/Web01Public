package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@ApiModel("门票订单列表参数")
public class TicketOrderListParam implements Serializable {

    @ApiModelProperty(value = "订单状态 0待支付，1已支付，2已完成 3:其他状态包括（退款，超时，取消，过期）; 不传查全部")
    private String status;

    @ApiModelProperty(value = "订单号精准匹配")
    private String orderNo;

    @ApiModelProperty(value = "景区名称模糊匹配")
    private String sightsName;

    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;
}
