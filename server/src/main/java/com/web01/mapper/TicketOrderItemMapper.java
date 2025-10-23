package com.web01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.entity.TicketOrderItem;
import com.web01.vo.OrderTicketCountVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 门票订单项 Mapper 接口
 * </p>
 *
 * @author hzg
 * @since 2023-08-17
 */
@Mapper
public interface TicketOrderItemMapper extends BaseMapper<TicketOrderItem> {


    int insertList(@Param("list") List<TicketOrderItem> list);

    /**
     * 获取订单 的门票 id 与数量关系
     *
     * @param orderId
     * @return
     */
    @Select("SELECT ticket_id as ticketId ,count(*) as ticketCount FROM ticket_order_item  where order_id = #{orderId} group by ticket_id;")
    List<OrderTicketCountVo> getOrderTicketCountList(Long orderId);
}
