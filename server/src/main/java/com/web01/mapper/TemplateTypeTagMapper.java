package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.TemplateTypeTag;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 模版类型-标签关联 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-24
 */
@Mapper
public interface TemplateTypeTagMapper extends BaseMapper<TemplateTypeTag> {

    /**
     * 批量添加/修改
     *
     * @param list
     * @return
     */
    int insertOrUpdateList(List<TemplateTypeTag> list);
}
