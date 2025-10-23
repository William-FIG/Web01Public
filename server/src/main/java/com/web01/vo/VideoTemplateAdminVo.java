package com.web01.vo;

import com.web01.entity.PreviewVideo;
import com.web01.entity.VideoTemplate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 用户积分记录
 * </p>
 *
 * @author hzg
 * @since 2023-08-24
 */
@ApiModel("模版管理后台数据组装")
@Data
public class VideoTemplateAdminVo extends VideoTemplate implements Serializable {

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "关联的预览视频")
    private List<PreviewVideo> previewVideoList;


}
