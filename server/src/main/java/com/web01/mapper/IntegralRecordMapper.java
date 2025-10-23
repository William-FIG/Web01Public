package com.web01.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.web01.entity.IntegralRecord;
import com.web01.vo.AdminIntegralRecordVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户积分记录 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-08-24
 */
@Mapper
public interface IntegralRecordMapper extends BaseMapper<IntegralRecord> {


    IPage<AdminIntegralRecordVo> selectPageAdmin(IPage page,  @Param(Constants.WRAPPER) Wrapper<IntegralRecord> userWrapper);
}
