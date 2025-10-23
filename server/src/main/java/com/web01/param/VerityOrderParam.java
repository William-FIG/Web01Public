package com.web01.param;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel("核销订单参数")
public class VerityOrderParam implements Serializable {

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "订单id",required = true)
    private Long orderId;

    @NotNull(message = "参数不能为空")
    @ApiModelProperty(value = "订单用户id",required = true)
    private Long userId;

    @ApiModelProperty(value = "核销用户id", hidden = true)
    private Long verityUserId;
}
