package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.VideoTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 视频模板 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface VideoTemplateMapper extends BaseMapper<VideoTemplate> {

    /**
     * 根据模板ID列表获取预览视频ID列表
     * @param templateIds 模板ID列表
     * @return 预览视频ID列表
     */
    List<Long> getPreviewListFormTemplate(@Param("templateIds") List<Long> templateIds);
    
    /**
     * 测试查询
     * @return 预览视频ID列表
     */
    List<Long> testQuery();

    /**
     * 查找哪些模版(time_line字段)使用了 这个标签id
     *
     * @param tagId
     * @return
     */
    List<VideoTemplate> findTemplateForTagIdUsed(@Param("tagId") String tagId);
}
