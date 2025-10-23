package com.web01.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.web01.param.VideoCountParam;
import com.web01.entity.MergeVideoInfo;
import com.web01.entity.PreviewVideo;
import com.web01.entity.Ticket;
import com.web01.entity.VideoTemplate;
import com.web01.vo.OrderTicketCountVo;
import com.web01.mapper.*;
import com.web01.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author:hzg 2
 * @Date:Created in 17:48 2023/8/28
 * @Description: 统计相关
 */
@Service
public class StatisticsService implements IStatisticsService {

    @Autowired
    private PreviewVideoMapper previewVideoMapper;
    @Autowired
    private MergeVideoInfoMapper mergeVideoInfoMapper;

    @Autowired
    private TicketOrderItemMapper ticketOrderItemMapper;
    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private VideoTemplateMapper videoTemplateMapper;

    /**
     * 更新视频模版的使用量
     *
     * @param templateId
     * @return
     */
    @Override
    public int addVideoTemplateUseCount(Long templateId, int count) {
        UpdateWrapper<VideoTemplate> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(VideoTemplate::getId, templateId)
                .setSql("use_count = use_count + " + count);
        int i = videoTemplateMapper.update(null, updateWrapper);

        return i;
    }


    /**
     * 更新订单的门票 已售数量
     *
     * @param orderId
     * @return
     */
    @Transactional
    @Override
    public int addTicketSaleCount(Long orderId) {
        List<OrderTicketCountVo> list = ticketOrderItemMapper.getOrderTicketCountList(orderId);
        int i = 0;
        for (OrderTicketCountVo vo : list) {
            UpdateWrapper<Ticket> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(Ticket::getId, vo.getTicketId())
                    .setSql("sold = sold + " + vo.getTicketCount());
            int k = ticketMapper.update(null, updateWrapper);
            i = i + k;
        }

        return i;
    }

    /**
     * 订单退款时 ,减少订单门票的 已售数量
     *
     * @param orderId
     * @return
     */
    @Transactional
    @Override
    public int refundTicketSaleCount(Long orderId) {
        List<OrderTicketCountVo> list = ticketOrderItemMapper.getOrderTicketCountList(orderId);
        int i = 0;
        for (OrderTicketCountVo vo : list) {
            UpdateWrapper<Ticket> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(Ticket::getId, vo.getTicketId())
                    .setSql("sold = sold - " + vo.getTicketCount());
            int k = ticketMapper.update(null, updateWrapper);
            i = i + k;
        }

        return i;
    }


    @Override
    public int addVideoViewCount(VideoCountParam param) {
        int i = this.commonUpdateCount(param, "view_count");
        return i;
    }

    @Override
    public int addVideoShareCount(VideoCountParam param) {
        int i = this.commonUpdateCount(param, "share_count");
        return i;
    }

    @Override
    public int addVideoDownloadCount(VideoCountParam param) {
        int i = this.commonUpdateCount(param, "download_count");
        return i;
    }

    /**
     * 通用的修改数量+1方法
     *
     * @param param
     * @param column
     * @return
     */
    public int commonUpdateCount(VideoCountParam param, String column) {
        String sql = " #1 = #1 + 1".replaceAll("#1", column);

        int i = 0;
        if (param.getType() == VideoCountParam.TYPE_PREVIEW) {
            if (column.equals("view_count")) {
                UpdateWrapper<PreviewVideo> updateWrapper = new UpdateWrapper<>();
                updateWrapper.lambda()
                        .eq(PreviewVideo::getId, param.getId())
                        .setSql(sql);

                i = previewVideoMapper.update(null, updateWrapper);
            }


        }
        if (param.getType() == VideoCountParam.TYPE_MERGE) {
            UpdateWrapper<MergeVideoInfo> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(MergeVideoInfo::getId, param.getId())
                    .setSql(sql);
            i = mergeVideoInfoMapper.update(null, updateWrapper);
        }


        return i;
    }


}
