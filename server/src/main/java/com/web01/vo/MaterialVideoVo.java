package com.web01.vo;   

import com.web01.entity.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 素材视频
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data

@ApiModel(value = "MaterialVideo对象Vo", description = "素材视频")
public class MaterialVideoVo extends MaterialVideo {

    @ApiModelProperty(value = "关联标签ids,多个,分隔")
    private String tagIds;

    @ApiModelProperty(value = "关联主题ids,多个,分隔")
    private String sightsIds;

    @ApiModelProperty(value = "关联品牌ids,多个,分隔")
    private String brandIds;


    @ApiModelProperty(value = "筛选:素材名称,多个,分隔")
    private String searchNames;

    @ApiModelProperty(value = "筛选:id,多个,分隔")
    private String ids;

    @ApiModelProperty(value = "组装结果:关联标签列表")
    private List<TagMaterial> tagMaterialList;


    @ApiModelProperty(value = "组装结果:关联景点列表")
    private List<SightsMaterial> sightsMaterialList;


    @ApiModelProperty(value = "组装结果:关联品牌列表")
    private List<BrandMaterial> brandMaterialList;



    @ApiModelProperty(value = "关联标签id列表")
    private List<Long> tagIdList;

    @ApiModelProperty(value = "关联品牌id")
    private List<Long> brandIdList;

    @ApiModelProperty(value = "关联景点id")
    private List<Long> sightsIdList;

    @ApiModelProperty(value = "关联主题id列表")
    private List<Long> subjectIdList;
}
