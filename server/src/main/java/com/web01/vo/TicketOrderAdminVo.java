package com.web01.vo;

import com.web01.entity.SimpleUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel("门票订单详情组装")
@Data
public class TicketOrderAdminVo extends TicketOrderVo {

    @ApiModelProperty("用户信息")
    private SimpleUser userInfo;

    @ApiModelProperty("筛选:用户编号")
    private String userNo;

    @ApiModelProperty("筛选:用户手机")
    private String userPhone;


}
