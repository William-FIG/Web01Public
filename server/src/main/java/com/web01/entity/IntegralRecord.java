package com.web01.entity;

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
 * 用户积分记录
 * </p>
 *
 * @author hzg
 * @since 2023-08-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("integral_record")
@ApiModel(value = "IntegralRecord对象", description = "用户积分记录")
public class IntegralRecord implements Serializable {

    private static final long serialVersionUID = 1L;
    //积分收入
    public static final int TYPE_IN = 1;
    //积分购买门票
    public static final int TYPE_PAY = 2;
    //积分退款
    public static final int TYPE_REFUND = 3;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "关联的用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "关联的订单")
    @TableField("order_id")
    private Long orderId;

    @ApiModelProperty(value = "类型: 1. 积分收入 2.积分购买门票 3 积分退款")
    @TableField("type")
    private Integer type;

    @ApiModelProperty(value = "积分改变数值")
    @TableField("change_num")
    private Integer changeNum;

    @ApiModelProperty(value = "原积分")
    @TableField("ori_integral")
    private Integer oriIntegral;

    @ApiModelProperty(value = "现积分(积分变更后的积分)")
    @TableField("after_integral")
    private Integer afterIntegral;

    @ApiModelProperty(value = "备注")
    @TableField("remarks")
    private String remarks;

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
