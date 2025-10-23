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
 * 预览视频
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("preview_video")
@ApiModel(value = "PreviewVideo对象", description = "预览视频")
public class PreviewVideo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "预览视频名称")
    @TableField("preview_name")
    private String previewName;

    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "关联模版id")
    @TableField("video_template_id")
    private Long videoTemplateId;

    @ApiModelProperty(value = "视频方向 0 横屏 1 竖屏")
    @TableField("vertical_type")
    private Integer verticalType;

    @ApiModelProperty(value = "视频id (vod)")
    @TableField("video_id")
    private String videoId;

    @ApiModelProperty(value = "视频url")
    @TableField("video_url")
    private String videoUrl;

    @ApiModelProperty(value = "视频封面")
    @TableField("video_cover")
    private String videoCover;

    @ApiModelProperty(value = "视频时长(ms)")
    @TableField("duration_ms")
    private Integer durationMs;

    @ApiModelProperty(value = "视频宽")
    @TableField("width")
    private String width;

    @ApiModelProperty(value = "视频高")
    @TableField("height")
    private String height;

    @ApiModelProperty(value = "对应的模版合成数据(json),可以知道哪个镜头使用了哪个素材")
    @TableField("merge_data")
    private String mergeData;

    @ApiModelProperty(value = "排序")
    @TableField("sort_index")
    private Integer sortIndex;

    @ApiModelProperty(value = "观看次数")
    @TableField("view_count")
    private Integer viewCount;

    @ApiModelProperty(value = "是否启用 1:是 0:否")
    @TableField("enable_flag")
    private Boolean enableFlag;

    @ApiModelProperty(value = "是否删除 1:是 0:否")
    @TableField("del_flag")
    private Boolean delFlag;

    @ApiModelProperty(value = "备注")
    @TableField("remarks")
    private String remarks;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
