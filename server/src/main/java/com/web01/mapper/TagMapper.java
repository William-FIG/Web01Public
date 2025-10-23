package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 标签 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    /**
     * 批量添加
     *
     * @param list
     * @return
     */
    int insertList(List<Tag> list);
}
