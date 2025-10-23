package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/6
 */
public class Timeline implements Serializable {

    private static final long serialVersionUID = 1L;

    @JSONField(name = "Id")
    private String id;
    @JSONField(name = "Title")
    private String title;
    @JSONField(name = "CreationTime")
    private String creationTime;
    @JSONField(name = "ModifiedTime")
    private String modifiedTime;
    @JSONField(name = "Duration")
    private Float duration;
    @JSONField(name = "CurrentRuler")
    private Float currentRuler;//
    @JSONField(name = "CurrentPosition")
    private Float currentPosition;//

    @JSONField(name = "VideoTracks")
    private List<VideoTrack> videoTracks;
    @JSONField(name = "AudioTracks")
    private List<AudioTrack> audioTracks;
    @JSONField(name = "ImageTracks")
    private List<ImageTrack> imageTracks;
    @JSONField(name = "EffectTracks")
    private List<EffectTrack> effectTracks;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(String creationTime) {
        this.creationTime = creationTime;
    }

    public String getModifiedTime() {
        return modifiedTime;
    }

    public void setModifiedTime(String modifiedTime) {
        this.modifiedTime = modifiedTime;
    }

    public Float getDuration() {
        return duration;
    }

    public void setDuration(Float duration) {
        this.duration = duration;
    }

    public Float getCurrentRuler() {
        return currentRuler;
    }

    public void setCurrentRuler(Float currentRuler) {
        this.currentRuler = currentRuler;
    }

    public Float getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(Float currentPosition) {
        this.currentPosition = currentPosition;
    }

    public List<VideoTrack> getVideoTracks() {
        return videoTracks;
    }

    public void setVideoTracks(List<VideoTrack> videoTracks) {
        this.videoTracks = videoTracks;
    }

    public List<AudioTrack> getAudioTracks() {
        return audioTracks;
    }

    public void setAudioTracks(List<AudioTrack> audioTracks) {
        this.audioTracks = audioTracks;
    }


    public List<ImageTrack> getImageTracks() {
        return imageTracks;
    }

    public void setImageTracks(List<ImageTrack> imageTracks) {
        this.imageTracks = imageTracks;
    }

    public List<EffectTrack> getEffectTracks() {
        return effectTracks;
    }

    public void setEffectTracks(List<EffectTrack> effectTracks) {
        this.effectTracks = effectTracks;
    }
}
