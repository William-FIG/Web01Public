package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.vo.FeedbackVo;
import com.web01.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户反馈 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {

    IPage<FeedbackVo> selectPageVoList(Page pageInfo, @Param("param") FeedbackVo param);
}
