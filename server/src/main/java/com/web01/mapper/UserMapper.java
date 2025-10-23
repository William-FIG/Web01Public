package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    List<User> selectAll();
} 