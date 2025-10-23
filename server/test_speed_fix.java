import com.alibaba.fastjson.JSON;
import com.web01.model.VideoTrackClip;
import com.web01.model.VideoTrack;
import com.web01.model.Timeline;

import java.util.ArrayList;
import java.util.List;

public class TestSpeedFix {
    public static void main(String[] args) {
        // 测试VideoTrackClip的speed设置
        VideoTrackClip clip = new VideoTrackClip();
        clip.setMediaId("test123");
        clip.setSpeed(1.0f);
        
        System.out.println("VideoTrackClip speed: " + clip.getSpeed());
        
        // 测试JSON序列化
        String json = JSON.toJSONString(clip);
        System.out.println("JSON: " + json);
        
        // 测试Timeline序列化
        Timeline timeline = new Timeline();
        List<VideoTrack> videoTracks = new ArrayList<>();
        VideoTrack videoTrack = new VideoTrack();
        List<VideoTrackClip> clips = new ArrayList<>();
        clips.add(clip);
        videoTrack.setVideoTrackClips(clips);
        videoTracks.add(videoTrack);
        timeline.setVideoTracks(videoTracks);
        
        String timelineJson = JSON.toJSONString(timeline);
        System.out.println("Timeline JSON: " + timelineJson);
    }
}
