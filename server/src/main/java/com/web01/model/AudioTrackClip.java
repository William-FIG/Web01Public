package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/11
 */
public class AudioTrackClip extends BaseAttribute implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
    @JSONField(name = "MediaId")
    private String mediaId;

    @JSONField(name = "Effects")
    private List<Effect> effects;

    /** 音视频相同
     * 在 Effects 下：
     *  "Effects": [
     *      {
     *          "Type":"Volume",
     *          "Volume":0,
     *          "In":3,
     *          "Out":4
     *      }
     *  ]
     */

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public List<Effect> getEffects() {
        return effects;
    }

    public void setEffects(List<Effect> effects) {
        this.effects = effects;
    }
}
