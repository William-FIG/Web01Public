package com.web01.mapper;

import com.web01.entity.Visitor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* <p>
* 用户的游客 Mapper 接口
* </p>
*
* @author hzg
* @since 2023-08-24
*/
@Mapper
public interface VisitorMapper extends BaseMapper<Visitor> {

}
