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
 * 合成视频
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("merge_video")
@ApiModel(value = "MergeVideo对象", description = "合成视频")
public class MergeVideo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "品牌id")
    @TableField("brand_id")
    private Long brandId;

    @ApiModelProperty(value = "景点id")
    @TableField("sights_id")
    private Long sightsId;

    @ApiModelProperty(value = "使用的模版id")
    @TableField("video_template_id")
    private Long videoTemplateId;

    @ApiModelProperty(value = "使用的预览视频id,合成同款用到")
    @TableField("preview_video_id")
    private Long previewVideoId;

    @ApiModelProperty(value = "合成视频数据(json),使用了哪些视频")
    @TableField("merge_data")
    private String mergeData;

    @ApiModelProperty(value = "合成状态 1:成功 0:失败")
    @TableField("merge_status")
    private Integer mergeStatus;


    @ApiModelProperty(value = "合成耗时(两条视频完成的时间),单位ms")
    @TableField("merge_exec_ms")
    private String mergeExecMs;

    @ApiModelProperty(value = "合成编号:用户点击一次合成 可能会生成多个视频, 这几个合成视频的合成编号相同")
    @TableField("merge_no")
    private String mergeNo;

    @ApiModelProperty(value = "合成模式: 0 单个视频 1 精选模式 2极速模式")
    @TableField("merge_mode")
    private Integer mergeMode;

    @ApiModelProperty(value = "合成视频名称,用户可编辑")
    @TableField("merge_name")
    private String mergeName;


    @ApiModelProperty(value = "视频方向 0 横屏 1 竖屏")
    @TableField("vertical_type")
    private Integer verticalType;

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


    @ApiModelProperty(value = "其它平台的用户openid")
    @TableField("platform_openid")
    private String platformOpenid;

    @ApiModelProperty(value = "来源类型: 1 本平台  2 其它平台")
    @TableField("form_type")
    private Integer formType;

}
