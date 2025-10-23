package com.web01.mapper;

import com.web01.entity.OrderVisitor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.TicketOrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* <p>
* 门票订单关联的游客 Mapper 接口
* </p>
*
* @author hzg
* @since 2023-08-24
*/
@Mapper
public interface OrderVisitorMapper extends BaseMapper<OrderVisitor> {

    int insertList(@Param("list") List<OrderVisitor> list);
}
