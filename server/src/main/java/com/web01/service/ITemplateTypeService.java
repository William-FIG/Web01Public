package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.entity.TemplateType;
import com.web01.param.TemplateTypeTagsParam;
import com.web01.vo.TemplateTypeVo;
import org.springframework.transaction.annotation.Transactional;

/**
* <p>
* 模版类型 服务类
* </p>
*
* @author hzg
* @since 2023-02-24
*/

public interface ITemplateTypeService extends IService<TemplateType> {
    IPage selectPageVo(Page<TemplateType> page, TemplateTypeVo templateType);

    TemplateTypeVo selectOne(TemplateTypeVo templateType);

    int create(TemplateTypeVo templateType);

    int update(TemplateTypeVo templateType);

    int delete(String id);

    int setTags(TemplateTypeTagsParam param);


    int removeTags(TemplateTypeTagsParam param);
}
