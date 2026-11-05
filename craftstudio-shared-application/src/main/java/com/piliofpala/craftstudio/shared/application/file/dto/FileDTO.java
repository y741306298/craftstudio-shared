package com.piliofpala.craftstudio.shared.application.file.dto;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.file.vo.File;
import com.piliofpala.craftstudio.shared.domain.file.vo.FilePreview;
import com.piliofpala.craftstudio.shared.domain.file.vo.ImageFile;
import com.piliofpala.craftstudio.shared.domain.file.vo.ImageProperties;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.EditDraft;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.EditableImageFile;

import java.util.HashMap;
import java.util.Map;

public class FileDTO extends HashMap<String, Object> {

    public File toDO() {
        File file;
        var imagePropertiesData = get("imageProperties");
        if(imagePropertiesData instanceof Map){
            var imageProperties = JSONObject.from(imagePropertiesData).toJavaObject(ImageProperties.class);
            var editDraftData = get("editDraft");
            if(editDraftData instanceof Map<?,?>) {
                String jsonStr = JSON.toJSONString(editDraftData, JSONWriter.Feature.WriteMapNullValue);
                var editDraft = JSON.parseObject(jsonStr, ImageEditDraftDTO.class).toDO();
                file = new EditableImageFile(imageProperties, editDraft);//使用 EditableImageFile
            }else {
                file = new ImageFile(imageProperties);//使用ImageFile
            }

        }else {
            file = new File();
        }

        var filePreviewData = get("filePreview");
        if(!(filePreviewData instanceof Map)){
            throw BusinessNotAllowException.badParamsException("无效的 filePreview: " + filePreviewData);
        }
        FilePreview filePreview = new FilePreview();
        filePreview.setThumbnail((String) ((Map<?, ?>) filePreviewData).get("thumbnail"));
        filePreview.setPreview((String) ((Map<?, ?>) filePreviewData).get("preview"));
        filePreview.setRaw((String) ((Map<?, ?>) filePreviewData).get("raw"));

        file.setRawFile((String) get("rawFile"));
        file.setName((String) get("name"));
        file.setMimeType((String) get("mimeType"));
        file.setSizeInBytes(((Number)get("sizeInBytes")).longValue());
        file.setFilePreview(filePreview);

        return file;
    }
}
