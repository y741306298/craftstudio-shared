package com.piliofpala.craftstudio.shared.domain.imgedit.vo;

import lombok.Data;

@Data
public class Shadow {
    private float blur;
    private float offset;
    private float transparent;
    private float angle;
    private String color;
}
