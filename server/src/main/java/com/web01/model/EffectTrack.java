package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/11
 */
public class EffectTrack {
    @JSONField(name = "EffectTrackItems")
    private List<Effect> effectTrackItems;

    public List<Effect> getEffectTrackItems() {
        return effectTrackItems;
    }

    public void setEffectTrackItems(List<Effect> effectTrackItems) {
        this.effectTrackItems = effectTrackItems;
    }
}
