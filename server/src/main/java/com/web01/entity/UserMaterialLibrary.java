package  com.web01.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* <p>
* 用户素材库
* </p>
*
* @author hzg
* @since 2024-02-23
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user_material_library")
@ApiModel(value="UserMaterialLibrary对象", description="用户素材库")
public class UserMaterialLibrary implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "关联用户视频id")
    @TableField("source_video_id")
    private Long sourceVideoId;

    @ApiModelProperty(value = "视频id (vod)")
    @TableField("video_id")
    private String videoId;

    @ApiModelProperty(value = "自定义素材名称")
    @TableField("name")
    private String name;

    @ApiModelProperty(value = "是否置顶 1:是 0:否")
    @TableField("top_flag")
    private Boolean topFlag;

    @ApiModelProperty(value = "过期时间")
    @TableField("expire_time")
    private LocalDateTime expireTime;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
