package com.web01.utils;

import com.web01.common.ProduceVideoEnum;
import com.web01.model.Effect;
import com.web01.model.FontFace;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Kevin.Z
 * @version 2018/10/25
 * 特效工具
 */
public class EffectUtil {
    private static final String TYPE_VFX = "VFX";
    private static final String TYPE_FILTER = "Filter";
    private static final String TYPE_VOLUME = "Volume";
    private static final String TYPE_FADE = "AFade";

    private static final String AUDIO_DEFAULT_VOLUME_VALUE = "1";
    private static final String VIDEO_DEFAULT_VOLUME_VALUE = "0.5";

    private static final String DEFAULT_FONT = "WenQuanYi Zen Hei";

    public static Effect audioLevel(String level, Float out) {
        Effect effect = new Effect();
        effect.setType(TYPE_VOLUME);
        effect.setGain(level);
        effect.setOut(out);

        return effect;
    }

    public static Effect audioLevel(String level) {
        Effect effect = new Effect();
        effect.setType(TYPE_VOLUME);
        effect.setGain(level);

        return effect;
    }



    /**
     *添加背景模糊特效
     * @param radius  模糊半径，取值范围[0.01, 1]
     * @return
     */
    public static Effect getBackgroundBlurEffect(Float radius) {
        Effect effect = new Effect();
        effect.setType("DeWatermark");
        effect.setRadius(radius);
        return effect;
    }

    /**
     * 添加Pad特效
     *
     * @param
     * @return
     */
    public static Effect getPadEffect(Float top, Float bottom) {
        Effect effect = new Effect();
        effect.setType("Pad");
        effect.setSubType("");
        effect.setTop(top);
        effect.setBottom(bottom);
        return effect;
    }

    /**
     * 添加Crop特效
     *
     * @param
     * @return
     */
    public static Effect getCropEffect(Float x, Float y, Float width, Float height) {
        Effect effect = new Effect();
        effect.setType("Crop");
        effect.setX(x);
        effect.setY(y);
        effect.setWidth(width);
        effect.setHeight(height);
        return effect;
    }

    /**
     * 添加滤镜特效
     *
     * @param subType
     * @return
     */
    public static Effect getFilter(String subType) {
        Effect effect = new Effect();
        effect.setType(TYPE_FILTER);
        effect.setSubType(subType);
        return effect;
    }

    /**
     * 添加特效
     *
     * @param subType
     * @return
     */
    public static Effect getVFXEffect(String subType) {
        Effect effect = new Effect();
        effect.setType(TYPE_VFX);
        effect.setSubType(subType);
        return effect;
    }

    /**
     * 添加滤镜特效(自定义)
     *
     * @param extParams
     * @return
     */
    public static Effect getFilterCustom(String extParams) {
        Effect effect = new Effect();
        effect.setType(TYPE_FILTER);
        effect.setSubType("color");
        effect.setExtParams(extParams);
        return effect;
    }

    public static Effect volumeEffectForVideo() {
        Effect effect = new Effect();
        effect.setType(TYPE_VOLUME);
        effect.setGain(VIDEO_DEFAULT_VOLUME_VALUE);

        return effect;
    }

    public static List<Effect> volumeEffectForAudio() {
        Effect effect = new Effect();
        effect.setType(TYPE_VOLUME);
        effect.setGain(AUDIO_DEFAULT_VOLUME_VALUE);

        List<Effect> effectList = new ArrayList<>();
        effectList.add(effect);
        return effectList;
    }

    /**
     * 渐入渐出的特效，目前只加入 渐出 的特效
     *
     * @param inOrOut 视频 进入/退出 时加入 渐变特效  // 增加 enum 枚举
     * @return
     */
    public static Effect fadeEffect(String inOrOut) {
        Effect effect = new Effect();
        effect.setType(TYPE_FADE);
        effect.setSubType(inOrOut);
        effect.setColor("#fffeee");

        effect.setDuration(1F);
        return effect;
    }

    /**
     * 字幕特效，具体参数需要继续调整。11-24
     * 文字换行可添加 \N
     *
     * @param content 显示在视频中的内容
     * @return
     */
    public static Effect fontEffect(String content) {
        Effect effect = new Effect();
        effect.setType("Text");
        effect.setContent(content);
        effect.setFont(DEFAULT_FONT);

        FontFace fontFace = new FontFace();
        fontFace.setBold(false);
        fontFace.setItalic(false);
        fontFace.setUnderline(false);
        effect.setFontFace(fontFace);

        effect.setFontColor("#FFFAFA");
        effect.setFontSize(50);
        effect.setFontColorOpacity(0.8F);
        effect.setX(0.6F);
        effect.setY(0.75F);

//        effect.setIn(1F);
        effect.setOut(3F);
        return effect;
    }

    /**
     * 对于 1920*1080 的视频，字符的大小为 96（width/20）的情况下：
     * 中文字符，大概 25 个占满一行，//76.8
     * 大写的英文字符，大概 43 个占满一行，//44.6
     * 小写的英文字符，大概 54 个占满一行， //35.5
     * 数字，大概 41 个占满一行 //46.8
     * <p>
     * 综上，一个中文字符占据的长度大概为 76.8， 1.8个其余字符约等于 一个 中文字符。
     *
     * @param content  文字内容
     * @param fontSize 文字大小
     * @param lastTime 持续时间
     * @param x        距离左边距的距离
     * @param y        距离上边距的距离
     * @return
     */
    private static Effect fontEffect(String content, int fontSize, float lastTime, float x, float y) {
        Effect effect = new Effect();
        effect.setType("Text");
        effect.setFont(DEFAULT_FONT);
        effect.setFontColor("#FFFAFA");
        effect.setFontColorOpacity(0.8F);

        effect.setContent(content);
        effect.setFontSize(fontSize);
        effect.setX(x);
        effect.setY(y);
        effect.setDuration(lastTime);

        return effect;
    }

    /**
     * 返回居中的文字
     *
     * @param content  文字内容
     * @param width    视频宽度
     * @param lastTime 文字的持续时间
     * @return
     */
    public static Effect fontEffectInMiddle(String content, int width, float lastTime) {
        int fontSize = width / 20;
        float x;
        if (content.contains("\\N"))
            x = (float) (0.5 - (content.split("\\\\N")[0].length() / 2 * 0.04));
        else
            x = (float) (0.5 - (content.length() / 2 * 2 / 3 * 0.04));

        return fontEffect(content, fontSize, lastTime, x, 0.4F);
    }

    public static Effect fontEffectInRightCorner(String content, int width, float lastTime) {
        int fontSize = width / 25;
        float x;
        if (content.contains("\\N"))
            x = (float) (1 - (content.split("\\\\N")[0].length() * 0.031));
        else
            x = (float) (0.9 - (content.length() * 2 / 3 * 0.03));
        return fontEffect(content, fontSize, lastTime, x, 0.8F);
    }

    public static Effect fontEffectInBottom(String content, int width, float lastTime) {
        int fontSize = width / 20;
        float x = (float) width / 2;
        float y = (float) (9 * width / 16 - width / 10 + width / 160);
        return fontEffect(content, fontSize, lastTime, x, y);
    }

    /**
     * 测试发现，好像偏移量以整个合成视频中最大的视频分辨率为准
     * 文字大小则是以当前视频分辨率为准
     *
     * @param content
     * @param width
     * @param lastTime
     * @param materialType 0 表示素材， 1表示用户视频
     * @return
     */
    public static Effect fontEffectForLogo(String content, int width, float lastTime, String materialType) {

        int textFontSizeWidth = width;
        if (ProduceVideoEnum.SOURCE_VIDEO_FLAG.getMessage().equals(materialType)) {
            width = Integer.valueOf(ProduceVideoEnum.DEFAULT_WIDTH.getMessage());
        }

        Effect effect = new Effect();
        effect.setType("Text");
        effect.setFont(DEFAULT_FONT);
        effect.setFontColor("#FFFFFF");
        effect.setFontColorOpacity(1F);

        FontFace fontFace = new FontFace();
        fontFace.setBold(true);
        fontFace.setItalic(false);
        fontFace.setUnderline(false);
        effect.setFontFace(fontFace);

        effect.setContent(content);
        effect.setFontSize(textFontSizeWidth / 20);

        int n = MergeVideoUtils.getChineseCharacterLength(content);
        float beginX = (float) (width / 2 + width / 50 - 0.309 * width + width / 17 + width / 50 +
                (0.309 * width - width / 25 - width / 17 - width / 50 -
                        width * n / 25 - (content.length() - n) * width / 45) / 2);

        effect.setX(beginX);
        effect.setY((float) (width * 0.133));
//        effect.setTimelineIn(4F);
        effect.setDuration(lastTime);

        return effect;
    }
}
