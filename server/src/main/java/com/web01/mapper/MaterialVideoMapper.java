package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.MaterialVideo;
import com.web01.vo.MaterialVideoVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 素材视频 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface MaterialVideoMapper extends BaseMapper<MaterialVideo> {

    /**
     * 批量添加
     *
     * @param list
     * @return
     */
    int insertList(List<MaterialVideo> list);

    /**
     * 查找匹配的素材
     *
     * @param param
     * @return
     */
    List<MaterialVideoVo> findMatchList(@Param("param") MaterialVideoVo param);
}
