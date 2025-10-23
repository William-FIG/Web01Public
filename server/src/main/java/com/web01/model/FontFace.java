package com.web01.model;

import com.alibaba.fastjson.annotation.JSONField;

/**
 * @author Kevin.Z
 * @version 2018/10/9
 */
public class FontFace {
    @JSONField(name = "Bold")
    private Boolean bold;
    @JSONField(name = "Italic")
    private Boolean italic;
    @JSONField(name = "Underline")
    private Boolean underline;

    public Boolean getBold() {
        return bold;
    }

    public void setBold(Boolean bold) {
        this.bold = bold;
    }

    public Boolean getItalic() {
        return italic;
    }

    public void setItalic(Boolean italic) {
        this.italic = italic;
    }

    public Boolean getUnderline() {
        return underline;
    }

    public void setUnderline(Boolean underline) {
        this.underline = underline;
    }
}
