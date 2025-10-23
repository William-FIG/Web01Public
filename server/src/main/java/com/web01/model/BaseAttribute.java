package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

/**
 * @author Kevin.Z
 * @version 2018/10/11
 */
public class BaseAttribute {
	/**
	 * 相对于 素材片段 入点，单位秒， 不确定能否精确到小数点后4位 10-11
	 */
	@JSONField(name = "In")
	protected Float in;
	@JSONField(name = "Out")
	protected Float out;

	/**
	 * 相对于 时间线 入点，单位秒 不确定能否精确到小数点后4位 10-11
	 */
	@JSONField(name = "TimelineIn")
	protected Float timelineIn;
	@JSONField(name = "TimelineOut")
	protected Float timelineOut;

	/**
	 * 相对画面 TopLeft 的偏移位置 x 坐标 用小数代表相对于输出视频分辨率宽的比率 (0,1) 支持 4 位小数，如：0.6789
	 */
	@JSONField(name = "X")
	protected Float x;
	@JSONField(name = "Y")
	protected Float y;

	/**
	 * 特效区域的宽，相对于 视频分辨率宽 的比率 同样用小数来表示 (0,1)
	 */
	@JSONField(name = "Width")
	protected Float width;
	@JSONField(name = "Height")
	protected Float height;
	@JSONField(name = "FEWidth")

	protected Float feWidth;
	@JSONField(name = "FEHeight")
	protected Float feHeight;
	@JSONField(name = "Font")

	/**
	 * SimSun: 宋体
	 */
	protected String font;
	@JSONField(name = "FontFace")
	protected FontFace fontFace;
	/**
	 * 16 进制，#ffffff
	 */
	@JSONField(name = "FontColor")
	protected String fontColor; // #ffffff
	@JSONField(name = "FontSize")
	protected Integer fontSize;
	/**
	 * 字体透明度。取值0-1。1为不透明，0为完全透明
	 */
	@JSONField(name = "FontColorOpacity")
	protected Float fontColorOpacity;
	/**
	 * 文字内容
	 */
	@JSONField(name = "Content")
	protected String content;

	/**
	 * 与 音视频 的音量有关，0 表示静音，1 表示原音视频音量。 可大于 1
	 */
	@JSONField(name = "Gain")
	protected String gain;

	@JSONField(name = "Duration")
	protected Float duration;

	@JSONField(name = "AdaptMode")
	protected String adaptMode;

	public Float getIn() {
		return in;
	}

	public void setIn(Float in) {
		this.in = in;
	}

	public Float getOut() {
		return out;
	}

	public void setOut(Float out) {
		this.out = out;
	}

	public Float getTimelineIn() {
		return timelineIn;
	}

	public void setTimelineIn(Float timelineIn) {
		this.timelineIn = timelineIn;
	}

	public Float getTimelineOut() {
		return timelineOut;
	}

	public void setTimelineOut(Float timelineOut) {
		this.timelineOut = timelineOut;
	}

	public Float getX() {
		return x;
	}

	public void setX(Float x) {
		this.x = x;
	}

	public Float getY() {
		return y;
	}

	public void setY(Float y) {
		this.y = y;
	}

	public Float getWidth() {
		return width;
	}

	public void setWidth(Float width) {
		this.width = width;
	}

	public Float getHeight() {
		return height;
	}

	public void setHeight(Float height) {
		this.height = height;
	}

	public Float getFeWidth() {
		return feWidth;
	}

	public void setFeWidth(Float feWidth) {
		this.feWidth = feWidth;
	}

	public Float getFeHeight() {
		return feHeight;
	}

	public void setFeHeight(Float feHeight) {
		this.feHeight = feHeight;
	}

	public String getFont() {
		return font;
	}

	public void setFont(String font) {
		this.font = font;
	}

	public FontFace getFontFace() {
		return fontFace;
	}

	public void setFontFace(FontFace fontFace) {
		this.fontFace = fontFace;
	}

	public String getFontColor() {
		return fontColor;
	}

	public void setFontColor(String fontColor) {
		this.fontColor = fontColor;
	}

	public Integer getFontSize() {
		return fontSize;
	}

	public void setFontSize(Integer fontSize) {
		this.fontSize = fontSize;
	}

	public Float getFontColorOpacity() {
		return fontColorOpacity;
	}

	public void setFontColorOpacity(Float fontColorOpacity) {
		this.fontColorOpacity = fontColorOpacity;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getGain() {
		return gain;
	}

	public void setGain(String gain) {
		this.gain = gain;
	}

	public Float getDuration() {
		return duration;
	}

	public void setDuration(Float duration) {
		this.duration = duration;
	}

	public String getAdaptMode() {
		return adaptMode;
	}

	public void setAdaptMode(String adaptMode) {
		this.adaptMode = adaptMode;
	}
}
