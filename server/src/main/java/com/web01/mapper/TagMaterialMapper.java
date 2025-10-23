package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.TagMaterial;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 素材-标签关联 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface TagMaterialMapper extends BaseMapper<TagMaterial> {
    /**
     * 批量添加
     *
     * @param list
     * @return
     */
    int insertList(List<TagMaterial> list);

    /**
     * 批量添加/修改
     *
     * @param list
     * @return
     */
    int insertOrUpdateList(List<TagMaterial> list);
}
