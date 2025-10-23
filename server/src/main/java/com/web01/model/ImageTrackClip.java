package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

/**
 * @author Kevin.Z
 * @version 2018/10/11
 */
public class ImageTrackClip extends BaseAttribute{
    @JSONField(name = "ImageId")
    private String imageId;

    /**
     * "ImageId":"1234567890qwe",
     * "X":0.1234,
     * "Y":0.4321,
     * "Width":0.05,
     * "Height":0.07,
     * "TimelineIn":1,
     * "TimelineOut":13
     */

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }
}
