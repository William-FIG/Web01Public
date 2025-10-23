package com.web01.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 门票订单项
 * </p>
 *
 * @author hzg
 * @since 2023-08-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ticket_order_item")
@ApiModel(value = "TicketOrderItem对象", description = "门票订单项")
public class TicketOrderItem implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int STATUS_WAIT = 0;
    public static final int STATUS_FINISH = 1;
    public static final int STATUS_EXPIRY = 2;


    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "关联订单id")
    @TableField("order_id")
    private Long orderId;

    @ApiModelProperty(value = "门票id")
    @TableField("ticket_id")
    private Long ticketId;

    @ApiModelProperty(value = "价格")
    @TableField("amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "门票状态:0待使用，1已核销，2:失效(过期或退款)")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "预订日期")
    @TableField("book_date")
    private String bookDate;

    @ApiModelProperty(value = "门票二维码(核销用)")
    @TableField("qr_code")
    private String qrCode;

    @ApiModelProperty(value = "失效时间=预订日期+门票有效期;")
    @TableField("expiry_time")
    private LocalDateTime expiryTime;

    @ApiModelProperty(value = "核销时间:核销时记录日期")
    @TableField("verify_time")
    private LocalDateTime verifyTime;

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
