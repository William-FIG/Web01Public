package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/11
 */
public class ImageTrack {
    @JSONField(name = "ImageTrackClips")
    private List<ImageTrackClip> imageTrackClips;

    public List<ImageTrackClip> getImageTrackClips() {
        return imageTrackClips;
    }

    public void setImageTrackClips(List<ImageTrackClip> imageTrackClips) {
        this.imageTrackClips = imageTrackClips;
    }
}
