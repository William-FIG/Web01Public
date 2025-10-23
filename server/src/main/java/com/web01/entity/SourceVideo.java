package com.web01.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户上传的视频
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("source_video")
@ApiModel(value = "SourceVideo对象", description = "用户上传的视频")
public class SourceVideo implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final  int FROM_TYPE_SELF=1;//本平台
    public static final  int FROM_TYPE_PLATFORM=2;//其它平台

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "视频id (vod)")
    @TableField("video_id")
    private String videoId;

    @ApiModelProperty(value = "视频url")
    @TableField("video_url")
    private String videoUrl;

    @ApiModelProperty(value = "视频封面")
    @TableField("video_cover")
    private String videoCover;

    @ApiModelProperty(value = "文件类型  0 视频 1 音频")
    @TableField("file_type")
    private Integer fileType;

    @ApiModelProperty(value = "视频方向 0 横屏 1 竖屏")
    @TableField("vertical_type")
    private Integer verticalType;

    @ApiModelProperty(value = "视频时长(ms)")
    @TableField("duration_ms")
    private Integer durationMs;

    @ApiModelProperty(value = "视频宽")
    @TableField("width")
    private String width;

    @ApiModelProperty(value = "视频高")
    @TableField("height")
    private String height;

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

    /************下面不是表的字段****************/
    @ApiModelProperty(value = "合成辅助字段,音量 0-1")
    @TableField(exist = false)
    @JsonIgnore
    private String volume = "0";

    @ApiModelProperty(value = "视频名称,添加到素材库时的名称")
    @TableField(exist = false)
    @JsonIgnore
    private String videoName = "";
}
