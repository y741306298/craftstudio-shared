package com.piliofpala.craftstudio.shared.domain.imgedit.vo.components;

import com.piliofpala.craftstudio.shared.domain.imgedit.vo.Component;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.Font;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.Typeset;
import lombok.Data;

@Data
public class Text extends Component {
    private String content;
    private String color;
    private Font font;
    private Typeset typeset;
}
