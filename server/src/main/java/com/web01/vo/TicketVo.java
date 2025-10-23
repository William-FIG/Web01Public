package com.web01.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.web01.entity.Ticket;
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
@ApiModel(value="门票分页对象", description="门票")
public class TicketVo extends Ticket {

    @ApiModelProperty(value = "景点名称")
    private String sightsName;

}
