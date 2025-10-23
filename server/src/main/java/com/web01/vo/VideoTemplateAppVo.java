package com.web01.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.web01.vo.TimeLineData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@ApiModel("app模版组装数据")
@Data
public class VideoTemplateAppVo {

    @ApiModelProperty(value = "模版id")
    private Long id;

    @ApiModelProperty(value = "模版名称")
    private String templateName;

    @ApiModelProperty(value = "模版类型:0: 景点模版 1:品牌模版 2:广告模版 ")
    private Integer templateType;

    @ApiModelProperty(value = "模版视频方向 0 横屏 1 竖屏")
    private Integer verticalType;

    @ApiModelProperty(value = "镜头总长(ms)")
    private Integer timeLineMs;

    @ApiModelProperty(value = "用户视频数量")
    private Integer userVideoCount;

    @ApiModelProperty(value = "素材视频数量")
    private Integer sysVideoCount;

    @ApiModelProperty(value = "模版使用量")
    private Integer useCount;

    @ApiModelProperty(value = "模版排序")
    private Integer sortIndex;

    @ApiModelProperty(value = "景点名称")
    private String sightsName;
    @ApiModelProperty(value = "景点id")
    private Long sightsId;

    @ApiModelProperty(value = "品牌id")
    private Long brandId;
    @ApiModelProperty(value = "品牌名称")
    private String brandName;


    @ApiModelProperty(value = "预览视频Id")
    private Long previewVideoId;
    @ApiModelProperty(value = "预览视频名称")
    private String previewName;
    @ApiModelProperty(value = "预览视频封面")
    private String previewVideoCover;
    @ApiModelProperty(value = "预览视频url")
    private String previewVideoUrl;
    @ApiModelProperty(value = "预览视频的观看次数")
    private Integer viewCount;

    @ApiModelProperty(value = "城市,景区所属城市")
    private String city;


    @ApiModelProperty(value = "用户镜头列表")
    private List<TimeLineData> userTimeLines;

    @ApiModelProperty(value = "个性化设置: 1 B端  2 C端  3 B,C端")
    private Integer advancedType = 1;


    @ApiModelProperty(value = "景点地址")
    private String sightsAddress;

    @ApiModelProperty(value = "景点经度")
    private String sightsLongitude;

    @ApiModelProperty(value = "景点纬度")
    private String sightsLatitude;

    @ApiModelProperty(value = "距离(米)")
    private double distance = 0;


}
