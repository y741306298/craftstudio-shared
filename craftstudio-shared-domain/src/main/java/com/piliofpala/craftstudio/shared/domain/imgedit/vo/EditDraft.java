package com.piliofpala.craftstudio.shared.domain.imgedit.vo;

import com.piliofpala.craftstudio.shared.domain.file.vo.ImageFile;
import lombok.Data;

import java.util.List;

@Data
public class EditDraft {
    private ImageFile originalImageFile;
    private List<Component> components;
}
