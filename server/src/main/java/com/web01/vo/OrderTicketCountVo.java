package com.web01.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author DeityHzl
 * @create 2023-08-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "订单门票数量")
public class OrderTicketCountVo {

    @ApiModelProperty(value = "门票id")
    private Long ticketId;

    @ApiModelProperty(value = "门票数量")
    private Long ticketCount;
}
