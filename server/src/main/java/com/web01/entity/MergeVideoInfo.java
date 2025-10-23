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
 * 合成视频的信息(例如无水印,有水印视频的信息)
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("merge_video_info")
@ApiModel(value = "MergeVideoInfo对象", description = "合成视频的信息(例如无水印,有水印视频的信息)")
public class MergeVideoInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "关联合成视频id")
    @TableField("merge_video_id")
    private Long mergeVideoId;

    @ApiModelProperty(value = "类型 : 0 无水印 1 有水印")
    @TableField("type")
    private Integer type;

    @ApiModelProperty(value = "媒体名称(vod回调)")
    @TableField("media_title")
    private String mediaTitle;

    @ApiModelProperty(value = "媒体id(vod回调)")
    @TableField("media_id")
    private String mediaId;

    @ApiModelProperty(value = "ice媒体id(智能媒体)")
    @TableField("ice_media_id")
    private String iceMediaId;

    @ApiModelProperty(value = "媒体地址(vod回调)")
    @TableField("video_url")
    private String videoUrl;

    @ApiModelProperty(value = "媒体缩略图(vod回调)")
    @TableField("video_cover")
    private String videoCover;

    @ApiModelProperty(value = "媒体时长(vod回调)")
    @TableField("video_ms")
    private String videoMs;

    @ApiModelProperty(value = "媒体大小(vod回调)")
    @TableField("video_size")
    private Integer videoSize;

    @ApiModelProperty(value = "合成状态 1:成功 0:失败")
    @TableField("merge_status")
    private Integer mergeStatus;

    @ApiModelProperty(value = "观看次数")
    @TableField("view_count")
    private Integer viewCount;

    @ApiModelProperty(value = "分享次数")
    @TableField("share_count")
    private Integer shareCount;

    @ApiModelProperty(value = "下载次数")
    @TableField("download_count")
    private Integer downloadCount;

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


}
