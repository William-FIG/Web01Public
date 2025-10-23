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
 * 模版类型-标签关联
 * </p>
 *
 * @author hzg
 * @since 2023-02-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("template_type_tag")
@ApiModel(value = "TemplateTypeTag对象", description = "模版类型-标签关联")
public class TemplateTypeTag implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "模版类型id")
    @TableField("template_type_id")
    private Long templateTypeId;

    @ApiModelProperty(value = "标签id")
    @TableField("tag_id")
    private Long tagId;


}
