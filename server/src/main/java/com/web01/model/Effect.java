package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;

/**
 * 不要格式化代码！
 *
 * @author Kevin.Z
 * @version 2018/10/9
 */
@Data
public class Effect extends BaseAttribute implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * DeWatermark: 视频模糊， 需带上 TemplateId 字段（不确定在哪定义）
     * <p>
     * Text: 叠加文字
     * {
     * "Type": "Text",
     * "Content": "@昵称测试",
     * "Font": "SimSun",
     * "FontFace": {
     * "Bold": true,
     * "Italic": true,
     * "Underline": false
     * },
     * "FontColor": "#ff39ed",
     * "FontSize": 20,
     * "FontColorOpacity": 1,
     * "X": 0.334,
     * "Y": 0.8387
     * }
     * <p>
     * Subtitle: 字幕
     * {"Type":"Subtitle","SubType":"srt","FileURL":"https://testvodtestvod.oss-cnbeijing.
     * aliyuncs.com/test/test.srt"}. 字幕文件需要放在点播源站 —— 怎么上传srt的文件？ 目前支持 srt 和 ass
     * <p>
     * Zoom: 缩放 (类似专场的效果，不确定对视频有没有用，例子是作用于图片 10-11）
     * {
     * "Type": "Zoom",
     * "Width": 0.8512,
     * "Height": 1,
     * "X": 0.5,
     * "Y": 0.25,
     * "ZoomFrom": 0.8,
     * "ZoomTo": 1.2,
     * "TimelineIn": 0,
     * "TimelineOut": 2
     * }
     * <p>
     * Fade: 淡入淡出 (类似专场的效果，不确定对视频有没有用，例子是作用于图片 10-11）
     * {
     * "Type": "Fade",
     * "SubType": "In",
     * "TimelineIn": 0,
     * "TimelineOut": 2,
     * "Color": "#fffeee"
     * }
     * <p>
     * Filter: 滤镜
     * {
     * "Type": "Filter",
     * "SubType": "Out",
     * <p>
     * }
     * <p>
     * Scale: 画面分割、画中画
     * 画面分割：
     * {
     * "Type": "Scale",
     * "X": 0.0001,
     * "Y": 0.0001,
     * "Width":720
     * }
     * //另一视频：
     * {
     * "Type": "Scale",
     * "X": 0.5001,
     * "Y": 0.0001,
     * "Width":720
     * }
     */
    @JSONField(name = "Type")
    private String type;
    @JSONField(name = "Name")
    private String name;
    @JSONField(name = "SubType")
    private String subType;
    @JSONField(name = "Color")
    private String color;
    @JSONField(name = "Radius")
    private Float radius;
    @JSONField(name = "ZoomFrom")
    private Float zoomFrom;
    @JSONField(name = "ZoomTo")
    private Float zoomTo;
    @JSONField(name = "ExtParams")
    private String extParams;


    @JSONField(name = "Top")
    private Float top;
    @JSONField(name = "Bottom")
    private Float bottom;

    @JSONField(name = "X")
    private Float x;
    @JSONField(name = "Y")
    private Float y;
    @JSONField(name = "Width")
    private Float width;
    @JSONField(name = "Height")
    private Float height;
}
