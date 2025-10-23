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
import java.time.LocalDateTime;

/**
 * <p>
 * 用户反馈
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("feedback")
@ApiModel(value = "Feedback对象", description = "用户反馈")
public class Feedback implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "类型: 0 求助 1建议 2爆料")
    @TableField("type")
    private Integer type;

    @ApiModelProperty(value = "反馈内容")
    @TableField("content")
    private String content;

    @ApiModelProperty(value = "反馈图片")
    @TableField("imgs")
    private String imgs;

    @ApiModelProperty(value = "联系方式邮件/手机号")
    @TableField("contact")
    private String contact;

    @ApiModelProperty(value = "状态:0 待处理，1已处理")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "回复内容")
    @TableField("reply")
    private String reply;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
