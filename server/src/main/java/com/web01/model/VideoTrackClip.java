package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

/**
 * 可生成图像视频
 * 视频可叠加，加入缩放的特效的话
 *
 * @author Kevin.Z
 * @version 2018/10/6
 */
public class VideoTrackClip extends BaseAttribute implements Serializable {
    private static final long serialVersionUID = 1L;

    @JSONField(name = "MediaId")
    private String mediaId;
    @JSONField(name = "Type")
    private String type;
    @JSONField(name = "Duration", serialize = false)
    private Float duration;
    @JSONField(name = "Speed", serialize = false)
    private Float speed = 1.0f; // 设置默认速度为1

    @JSONField(name = "Effects")
    private List<Effect> effects;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Float getDuration() {
        return duration;
    }

    public void setDuration(Float duration) {
        this.duration = duration;
    }

    public List<Effect> getEffects() {
        return effects;
    }

    public void setEffects(List<Effect> effects) {
        this.effects = effects;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public Float getSpeed() {
        return speed;
    }

    public void setSpeed(Float speed) {
        this.speed = speed;
        // 添加调试日志
        System.out.println("设置Speed值: " + speed + ", 当前对象: " + this);
    }
}
