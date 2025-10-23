package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.MergeVideoInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 合成视频的信息(例如无水印,有水印视频的信息) Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Mapper
public interface MergeVideoInfoMapper extends BaseMapper<MergeVideoInfo> {

}
