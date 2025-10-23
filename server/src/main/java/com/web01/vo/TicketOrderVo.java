package com.web01.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.web01.entity.OrderVisitor;
import com.web01.entity.Ticket;
import com.web01.entity.TicketOrder;
import com.web01.entity.TicketOrderItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@ApiModel("门票订单详情组装")
@Data
public class TicketOrderVo extends TicketOrder {

    @ApiModelProperty("订单项列表; 详情接口才会有数据")
    private List<TicketOrderItem> orderItemList;

    @ApiModelProperty("订单游客列表; 详情接口才会有数据")
    private List<OrderVisitor> visitorList;

    @ApiModelProperty("订单景点信息")
    private SightsInfo sightsInfo;

    @ApiModelProperty("门票信息")
    private Ticket ticketInfo;

//    @ApiModelProperty("门票数量")
//    private Integer ticketCount;

    @ApiModelProperty("已支付订单能否退款")
    private Boolean canRefund = false;

    @ApiModel("订单中的景点信息")
    @Data
    public static class SightsInfo {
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

        @ApiModelProperty(value = "评分值")
        private String score;

        @ApiModelProperty(value = "景区星级:例如4A")
        private String sightsStar;


        @ApiModelProperty(value = "景点轮播图,多个用英文逗号分隔")
        private String sightsImgs;
    }

}
