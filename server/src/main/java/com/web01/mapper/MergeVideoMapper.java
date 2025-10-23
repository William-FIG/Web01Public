package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.vo.CityFootprintItem;
import com.web01.vo.CityFootprintResult;
import com.web01.entity.MergeVideo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* <p>
* 合成视频 Mapper 接口
* </p>
*
* @author hzg
* @since 2023-02-01
*/
@Mapper
public interface MergeVideoMapper extends BaseMapper<MergeVideo> {

   List<CityFootprintItem> getUserCityFootprint(Long userId, @Param("list") List<Long> sightsIds);
}
