package com.web01.entity;

import com.web01.event.VideoEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class VideoEventPublisher {
    @Autowired
    private ApplicationEventPublisher eventPublisher;


    /**
     * 发送模版使用量+1 事件
     *
     * @param videoTemplateId
     */
    public void publishAddTemplateUseCountEvent(Long videoTemplateId) {
        VideoEvent event = new VideoEvent(this, videoTemplateId, VideoEvent.TYPE_ADD_TEMPLATE_USER_COUNT);
        eventPublisher.publishEvent(event);
    }


}
