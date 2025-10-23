package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/11
 */
public class AudioTrack implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
    @JSONField(name = "AudioTrackClips")
    private List<AudioTrackClip> audioTrackClips;

    /**
     * // 第一段音频在 10秒 切入，20秒切出
     * "AudioTracks":[
     *  {
     *      "AudioTrackClips":[
     *          {
     *              "MediaId":"1234567890qwe",
     *              "TimelineIn":10,
     *              "TimelineOut":20
     *          }
     *      ]
     *  },
     *  // 第二段音频在 25秒 切入，增大原本的音量，直到该音频结束
     *  {
     *      "AudioTrackClips":[
     *          {
     *              "MediaId":"qwe1234567890",
     *              "TimelineIn":25,
     *              "Effects":[
     *                  {
     *                      "Type":"Volume",
     *                      "Volume":2
     *                  }
     *              ]
     *          }
     *      ]
     *  }
     *
     */

    public List<AudioTrackClip> getAudioTrackClips() {
        return audioTrackClips;
    }

    public void setAudioTrackClips(List<AudioTrackClip> audioTrackClips) {
        this.audioTrackClips = audioTrackClips;
    }
}
