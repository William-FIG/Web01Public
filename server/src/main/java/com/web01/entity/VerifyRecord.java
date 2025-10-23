package  com.web01.entity;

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
* 核销记录
* </p>
*
* @author hzg
* @since 2023-08-17
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("verify_record")
@ApiModel(value="VerifyRecord对象", description="核销记录")
public class VerifyRecord implements Serializable {

    private static final long serialVersionUID = 1L;

   public  static  final int TYPE_ORDER=1;
   public  static  final int TYPE_TICKET=2;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "核销方式: 1 核销订单 2核销门票| 是通过什么方式核销的")
    @TableField("type")
    private Integer type;

    @ApiModelProperty(value = "核销人员id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "关联订单id")
    @TableField("order_id")
    private Long orderId;

    @ApiModelProperty(value = "门票id")
    @TableField("ticket_id")
    private Long ticketId;

    @ApiModelProperty(value = "核销时间:核销时记录日期")
    @TableField("verify_time")
    private LocalDateTime verifyTime;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
