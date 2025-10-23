package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.param.RecommendTemplateListParam;
import com.web01.param.TemplateDetailParam;
import com.web01.param.TemplateListParam;
import com.web01.vo.SuperSpeedResultVo;
import com.web01.vo.VideoTemplateAppVo;
import com.web01.entity.VideoTemplate;
import com.web01.param.SearchNamesParam;
import com.web01.param.TemplateFindParam;

import java.util.List;

/**
 * <p>
 * 视频模版 服务类
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */

public interface IVideoTemplateService extends IService<VideoTemplate> {
    IPage selectPageVo(Page<VideoTemplate> page, TemplateFindParam videoTemplate);

    IPage<VideoTemplateAppVo> selectPageVoApp(Page<VideoTemplate> page, TemplateListParam param);

    SuperSpeedResultVo getSuperSpeedResult(TemplateListParam param);

    List<VideoTemplateAppVo> getTemplateListByRecommend(RecommendTemplateListParam param);


    VideoTemplateAppVo getDetailApp(TemplateDetailParam param);

    VideoTemplate selectOne(VideoTemplate videoTemplate);

    int create(VideoTemplate videoTemplate);

    int update(VideoTemplate videoTemplate);

    int delete(String id);


    int forceDelete(String id);

    List<Long> getPreviewListFormTemplate(List<Long> templateIds);

    /**
     * 检查模版名称重复
     *
     * @param param
     * @return 返回已有的模版名称
     */
    String searchNames(SearchNamesParam param);

    int batchCreate(List<VideoTemplate> list);


}
