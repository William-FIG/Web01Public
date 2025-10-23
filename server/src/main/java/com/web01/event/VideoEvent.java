package com.web01.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class VideoEvent extends ApplicationEvent {
    //类型增加模版使用数量
    public static final int TYPE_ADD_TEMPLATE_USER_COUNT = 0;
    //模版id
    private Long videoTemplateId;

    private int eventType;

    public VideoEvent(Object source, Long videoTemplateId, int eventType) {
        super(source);
        this.videoTemplateId = videoTemplateId;
        this.eventType = eventType;
    }
}
