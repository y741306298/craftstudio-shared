package com.piliofpala.craftstudio.shared.domain.imgedit.vo;

import lombok.Data;

@Data
public class Typeset {
    private String alignment;
    private float leading;
    private float letterSpacing;
    private String writingMode;//书写方向，vertical或者horizontal
}
