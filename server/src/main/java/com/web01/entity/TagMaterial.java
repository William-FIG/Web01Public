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

/**
* <p>
* 素材-标签关联
* </p>
*
* @author hzg
* @since 2023-02-01
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("tag_material")
@ApiModel(value="TagMaterial对象", description="素材-标签关联")
public class TagMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "标签id")
    @TableField("tag_id")
    private Long tagId;

    @ApiModelProperty(value = "素材id")
    @TableField("material_id")
    private Long materialId;


}
