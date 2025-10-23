package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/6
 */
public class VideoTrack implements Serializable {
    private static final long serialVersionUID = 1L;

    @JSONField(name = "VideoTrackClips")
    private List<VideoTrackClip> videoTrackClips;

    //若当前视频轨道时长比主轨道时长长时，自适应缩短当前轨道，从而实现和主轨道对齐效果，支持设置：
    //AutoSpeed：对视频自动做加速处理。
    @JSONField(name = "TrackShortenMode")
    private String trackShortenMode;

    //若当前视频轨道时长比主轨道时长短时，自适应扩展当前轨道，从而实现和主轨道对齐效果，支持设置：
    //AutoSpeed：对视频自动做减速处理。
    @JSONField(name = "TrackExpandMode")
    private String trackExpandMode;

    public String getTrackShortenMode() {
        return trackShortenMode;
    }

    public void setTrackShortenMode(String trackShortenMode) {
        this.trackShortenMode = trackShortenMode;
    }

    public String getTrackExpandMode() {
        return trackExpandMode;
    }

    public void setTrackExpandMode(String trackExpandMode) {
        this.trackExpandMode = trackExpandMode;
    }

    public List<VideoTrackClip> getVideoTrackClips() {
        return videoTrackClips;
    }

    public void setVideoTrackClips(List<VideoTrackClip> videoTrackClips) {
        this.videoTrackClips = videoTrackClips;
    }
}
