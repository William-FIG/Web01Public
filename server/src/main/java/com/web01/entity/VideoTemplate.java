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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 视频模版
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("video_template")
@ApiModel(value = "VideoTemplate对象", description = "视频模版")
public class VideoTemplate implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int TYPE_SIGHTS = 0; //景区模版
    public static final int TYPE_BRAND = 1; //品牌模版
    public static final int TYPE_AD = 2; //广告模版

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "关联品牌id")
    @TableField("brand_id")
    private Long brandId;

    @ApiModelProperty(value = "关联景区id")
    @TableField("sights_id")
    private Long sightsId;

    @ApiModelProperty(value = "模版名称")
    @TableField("template_name")
    private String templateName;

    @ApiModelProperty(value = "模版类型:0: 景点模版 1:品牌模版 2:广告模版 ")
    @TableField("template_type")
    private Integer templateType;

    @ApiModelProperty(value = "模版视频方向 0 横屏 1 竖屏")
    @TableField("vertical_type")
    private Integer verticalType;

    @ApiModelProperty(value = "镜头数据json")
    @TableField("time_line")
    private String timeLine;

    @ApiModelProperty(value = "视频合成参数,json数据;例如控制素材的视频尺寸自适应模式类型AdaptMode")
    @TableField("video_params")
    private String videoParams;

    @ApiModelProperty(value = "滤镜数据,目前只要填上阿里云内置的subType,例如90s现代胶片-富贵,只需要填m1")
    @TableField("filter_effect")
    private String filterEffect;

    @ApiModelProperty(value = "是否使用特效:电影感 1:是 0:否")
    @TableField("movie_effect_flag")
    private Boolean movieEffectFlag;


    @ApiModelProperty(value = "音频 所属的标签 id")
    @TableField("music_tag_id")
    private String musicTagId;

    @ApiModelProperty(value = "购买价格")
//    @TableField("price")
    @TableField(exist = false)
    private BigDecimal price;


    @ApiModelProperty(value = "镜头总长(ms)")
    @TableField("time_line_ms")
    private Integer timeLineMs;

    @ApiModelProperty(value = "用户视频数量")
    @TableField("user_video_count")
    private Integer userVideoCount;

    @ApiModelProperty(value = "素材视频数量")
    @TableField("sys_video_count")
    private Integer sysVideoCount;

    @ApiModelProperty(value = "模版使用量")
    @TableField("use_count")
    private Integer useCount;

    @ApiModelProperty(value = "排序")
    @TableField("sort_index")
    private Integer sortIndex;

    @ApiModelProperty(value = "个性化设置: 1 B端  2 C端  3 B,C端")
    @TableField("advanced_type")
    private Integer advancedType;

    @ApiModelProperty(value = "备注")
    @TableField("remarks")
    private String remarks;

    @ApiModelProperty(value = "是否推荐 1:是 0:否")
    @TableField("recommend_flag")
    private Boolean recommendFlag;


    @ApiModelProperty(value = "是否公共模版 1:是 0:否")
    @TableField("public_flag")
    private Boolean publicFlag;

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


}
