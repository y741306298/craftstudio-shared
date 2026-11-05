package com.piliofpala.craftstudio.shared.domain.imgedit.vo;

import lombok.Data;

@Data
public class Style {
    private String fillColor;
    private Border border;
    private Shadow shadow;
    private float transparent;
}
