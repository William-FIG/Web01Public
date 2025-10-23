package  com.web01.entity;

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
* 门票
* </p>
*
* @author hzg
* @since 2023-08-17
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ticket")
@ApiModel(value="Ticket对象", description="门票")
public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "门票名称")
    @TableField("ticket_name")
    private String ticketName;

    @ApiModelProperty(value = "所属景点id")
    @TableField("sights_id")
    private Long sightsId;

    @ApiModelProperty(value = "现在价格")
    @TableField("price")
    private BigDecimal price;

    @ApiModelProperty(value = "原价")
    @TableField("ori_price")
    private BigDecimal oriPrice;

    @ApiModelProperty(value = "订票须知")
    @TableField("book_instructions")
    private String bookInstructions;

    @ApiModelProperty(value = "门票有效期(天数)")
    @TableField("valid_days")
    private Integer validDays;

    @ApiModelProperty(value = "门票销售量(真实数据)")
    @TableField("sold")
    private Integer sold;

    @ApiModelProperty(value = "门票销售量(后台编辑)")
    @TableField("sold_str")
    private String soldStr;

    @ApiModelProperty(value = "是否允许退款: 1 是 0否")
    @TableField("refund_flag")
    private Boolean refundFlag;

    @ApiModelProperty(value = "是否启用 1:是 0:否")
    @TableField("enable_flag")
    private Boolean enableFlag;

    @ApiModelProperty(value = "排序")
    @TableField("sort_index")
    private Integer sortIndex;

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
