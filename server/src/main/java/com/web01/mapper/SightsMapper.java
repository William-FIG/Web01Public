package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.Sights;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 景点 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-08-17
 */
@Mapper
public interface SightsMapper extends BaseMapper<Sights> {

    @Select("SELECT city FROM sights where enable_flag=1  group by city ORDER BY (city = '厦门') DESC, city;")
    List<String> cityList();


    /**
     * 查询门票的可预售天数
     *
     * @param id
     * @return
     */
    @Select("SELECT pre_sale_days FROM sights where id = #{id};")
    Integer ticketPreSaleDays(@Param("id") Long id);

}
