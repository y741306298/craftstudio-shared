package com.piliofpala.craftstudio.shared.domain.imgedit.vo;

import lombok.Data;

@Data
public class Font {
    private String fontFamily;
    private int fontSize;
    private String weight;
    private boolean italic;
    private boolean underline;
    private boolean strikeThrough;
    private String strokeColor;
    private float strokeWidth;
}
