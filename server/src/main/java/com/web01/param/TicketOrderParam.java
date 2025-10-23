package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("订单参数")
public class TicketOrderParam implements Serializable {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "订单id",required = true)
    private Long orderId;


    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;


}
