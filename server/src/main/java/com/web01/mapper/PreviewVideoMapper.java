package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.PreviewVideo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 预览视频 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface PreviewVideoMapper extends BaseMapper<PreviewVideo> {

    @Select("SELECT video_template_id FROM preview_video WHERE enable_flag= 1 and del_flag = 0")
    List<Long> getTemplateIds();
}
