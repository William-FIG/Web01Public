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
* 景点
* </p>
*
* @author hzg
* @since 2023-08-17
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sights")
@ApiModel(value="Sights对象", description="景点")
public class Sights implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "景点名称")
    @TableField("sights_name")
    private String sightsName;

    @ApiModelProperty(value = "景点轮播图,多个用英文逗号分隔")
    @TableField("sights_imgs")
    private String sightsImgs;

    @ApiModelProperty(value = "景点详情图,多个用英文逗号分隔")
    @TableField("detail_imgs")
    private String detailImgs;

    @ApiModelProperty(value = "景点视频")
    @TableField("video_url")
    private String videoUrl;

    @ApiModelProperty(value = "景点视频封面")
    @TableField("video_cover")
    private String videoCover;

    @ApiModelProperty(value = "评分值")
    @TableField("score")
    private String score;

    @ApiModelProperty(value = "景区星级:例如4A")
    @TableField("sights_star")
    private String sightsStar;

    @ApiModelProperty(value = "景点简介")
    @TableField("short_desc")
    private String shortDesc;

    @ApiModelProperty(value = "景点详情文本(富文本)")
    @TableField("detail_desc")
    private String detailDesc;

    @ApiModelProperty(value = "景点公告标题")
    @TableField("notice_title")
    private String noticeTitle;

    @ApiModelProperty(value = "景点公告详情(富文本)")
    @TableField("notice_detail")
    private String noticeDetail;

    @ApiModelProperty(value = "景点开放时间(文本)")
    @TableField("open_time")
    private String openTime;

    @ApiModelProperty(value = "景点门票的预售天数(从当天开始计算,例如3天,则可以购买今日,明日,后日的门票)")
    @TableField("pre_sale_days")
    private Integer preSaleDays;

    @ApiModelProperty(value = "景点所属城市")
    @TableField("city")
    private String city;

    @ApiModelProperty(value = "景点所属省份")
    @TableField("province")
    private String province;

    @ApiModelProperty(value = "景点详情地址")
    @TableField("address")
    private String address;

    @ApiModelProperty(value = "景点经度")
    @TableField("longitude")
    private String longitude;

    @ApiModelProperty(value = "景点纬度")
    @TableField("latitude")
    private String latitude;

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
