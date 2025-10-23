package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("门票订单发起支付参数")
public class TicketOrderPayParam implements Serializable {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "订单id",required = true)
    private Long orderId;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "支付类型: 0:微信支付 1:积分支付",required = true)
    private Integer payType;

    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;


}
