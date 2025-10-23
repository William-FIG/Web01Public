package com.web01.service;

import com.web01.param.*;
import org.springframework.transaction.annotation.Transactional;

/**
* <p>
* 品牌方 服务类
* </p>
*
* @author hzg
* @since 2023-08-17
*/

public interface IStatisticsService  {

    int addVideoTemplateUseCount(Long templateId, int count);

    @Transactional
    int addTicketSaleCount(Long orderId);

    @Transactional
    int refundTicketSaleCount(Long orderId);

    int addVideoViewCount(VideoCountParam param);

    int addVideoShareCount(VideoCountParam param);

    int addVideoDownloadCount(VideoCountParam param);
}
