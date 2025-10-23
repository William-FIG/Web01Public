package com.web01.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.entity.Ticket;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.web01.vo.TicketVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
* <p>
* 门票 Mapper 接口
* </p>
*
* @author hzg
* @since 2023-08-17
*/
@Mapper
public interface TicketMapper extends BaseMapper<Ticket> {

    IPage<TicketVo> selectPageVo(Page<TicketVo> page,@Param("param") TicketVo ticketVo);
}
