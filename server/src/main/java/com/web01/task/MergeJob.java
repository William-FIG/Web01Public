package com.web01.task;

import com.web01.entity.MergeVideo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Author:hzg 2
 * @Date:Created in 11:41 2023/2/13
 * @Description:
 */
@Data
@ApiModel("合成视频任务")
public class MergeJob {

    @ApiModelProperty("vod 合成 自定义 参数")
    private Map<String, Object> extendMap;
    @ApiModelProperty("用户Id")
    private Long userId;
    @ApiModelProperty("vod 合成 参数:timelineJson")
    private String timelineJson;

    @ApiModelProperty("合成视频数据")
    private MergeVideo mergeVideo;

    @ApiModelProperty("重试次数")
    private Integer retryCount = 0;
}
