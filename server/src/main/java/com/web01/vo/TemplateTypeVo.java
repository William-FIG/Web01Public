package com.web01.vo;

import com.web01.entity.Tag;
import com.web01.entity.TemplateType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 模版类型
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data

@ApiModel(value = "TemplateTypeVo对象Vo", description = "模版类型")
public class TemplateTypeVo extends TemplateType {

    @ApiModelProperty(value = "关联标签ids,多个,分隔")
    private String tagIds;


    @ApiModelProperty(value = "筛选:id,多个,分隔")
    private String ids;

    @ApiModelProperty(value = "关联标签列表")
    private List<Tag> tagList;


}
