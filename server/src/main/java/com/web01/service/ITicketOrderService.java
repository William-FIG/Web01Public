package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.param.*;
import com.web01.vo.OrderPayVo;
import com.web01.vo.TicketOrderAdminVo;
import com.web01.vo.TicketOrderVo;
import com.web01.entity.TicketOrder;

/**
 * <p>
 * 门票订单 服务类
 * </p>
 *
 * @author hzg
 * @since 2023-08-24
 */

public interface ITicketOrderService extends IService<TicketOrder> {
    IPage selectPageVo(Page<TicketOrder> page, TicketOrderAdminVo ticketOrder);

    TicketOrder selectOne(TicketOrder ticketOrder);

    IPage<TicketOrderVo> selectPageVoApp(Page<TicketOrder> page, TicketOrderListParam param);

    TicketOrderVo getOrderDetailAdmin(TicketOrder param);

    TicketOrderVo getOrderDetailApp(TicketOrderParam param);

    Long createOrderByApp(CreateOrderParam param);


    OrderPayVo createPay(TicketOrderPayParam orderPayParam);


    boolean refundOrder(Long orderId, Long userId);


    int cancelOrder(Long orderId, Long userId);


    int handleTimeOutOrder(TicketOrder order);


    int handleExpireOrder(TicketOrder order);

    /**
     * 订单核销
     *
     * @param param
     * @return
     */
    int verifyOrder(VerityOrderParam param);

    int paySuccessWx(TicketOrder order);
}
