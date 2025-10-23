package com.web01.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 门票订单
 * </p>
 *
 * @author hzg
 * @since 2023-08-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ticket_order")
@ApiModel(value = "TicketOrder对象", description = "门票订单")
public class TicketOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int PAY_TYPE_WX = 0;
    public static final int PAY_TYPE_INTEGRAL = 1;

    //待支付
    public static final int STATUS_WAIT = 0;
    //已支付
    public static final int STATUS_PAID = 1;
    //已完成
    public static final int STATUS_FINISH = 2;
    //退款
    public static final int STATUS_REFUND = 3;
    public static final int STATUS_OUT_TIME = 4;    //超时
    public static final int STATUS_CANCEL = 5;    //取消
    public static final int STATUS_EXPIRE = 6;    //过期

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "景区id")
    @TableField("sights_id")
    private Long sightsId;

    @ApiModelProperty(value = "门票id")
    @TableField("ticket_id")
    private Long ticketId;

    @ApiModelProperty(value = "订单号")
    @TableField("order_no")
    private String orderNo;

    @ApiModelProperty(value = "订单手机号")
    @TableField("phone")
    private String phone;

    @ApiModelProperty(value = "订单手机号区号,例如86")
    @TableField("country_code")
    private String countryCode;

    @ApiModelProperty(value = "支付金额")
    @TableField("amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "订单状态:0待支付，1已支付，2已完成 3:退款，4:超时，5:取消  6过期")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "预订日期")
    @TableField("book_date")
    private String bookDate;

    @ApiModelProperty(value = "门票数量")
    @TableField("ticket_count")
    private Integer ticketCount;

    @ApiModelProperty(value = "订单二维码(核销用)")
    @TableField("qr_code")
    private String qrCode;

    @ApiModelProperty(value = "支付类型:0 微信支付 1:积分支付")
    @TableField("pay_type")
    private Integer payType;

    @ApiModelProperty(value = "支付单号(微信)")
    @TableField("out_trade_no")
    private String outTradeNo;

    @ApiModelProperty(value = "支付时间")
    @TableField("pay_time")
    private LocalDateTime payTime;

    @ApiModelProperty(value = "退款单号(微信)")
    @TableField("refund_no")
    private String refundNo;

    @ApiModelProperty(value = "退款时间")
    @TableField("refund_time")
    private LocalDateTime refundTime;

    @ApiModelProperty(value = "创建订单时记录:过期时间=预订日期+门票有效期;")
    @TableField("expire_time")
    private LocalDateTime expireTime;

    @ApiModelProperty(value = "订单完成时间:订单核销后或所有门票核销后,订单状态变成已完成,记录该时间")
    @TableField("finish_time")
    private LocalDateTime finishTime;

    @ApiModelProperty(value = "是否启用 1:是 0:否")
    @TableField("enable_flag")
    private Boolean enableFlag;

    @ApiModelProperty(value = "是否删除 1:是 0:否")
    @TableField("del_flag")
    private Boolean delFlag;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
