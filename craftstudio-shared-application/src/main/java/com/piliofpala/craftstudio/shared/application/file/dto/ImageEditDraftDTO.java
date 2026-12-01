package com.piliofpala.craftstudio.shared.application.file.dto;

import com.alibaba.fastjson2.JSONObject;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.file.vo.ImageFile;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.Component;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.EditDraft;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.components.Image;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.components.Text;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Data
public class ImageEditDraftDTO {
    private ImageFile originalImageFile;
    private List<ComponentDTO> components;

    public static class ComponentDTO extends HashMap<String, Object> {
        public Component toDO() {
            if(containsKey("content") && containsKey("font") && containsKey("typeset")) {
                return JSONObject.from(this).toJavaObject(Text.class);
            }else if(containsKey("file")) {
                return JSONObject.from(this).toJavaObject(Image.class);
            }else {// 目前只有Text和Image，用Image兜底
                return JSONObject.from(this).toJavaObject(Image.class);
            }
        }
    }

    public EditDraft toDO() {
        EditDraft editDraft = new EditDraft();
        editDraft.setOriginalImageFile(originalImageFile);
        if(components!=null) {
            List<Component> comps = new ArrayList<>();
            components.forEach(componentDTO -> {
                comps.add(componentDTO.toDO());
            });
            editDraft.setComponents(comps);
        }
        return editDraft;
    }

}
