package com.piliofpala.craftstudio.shared.infra.cloud.storage.dto;

import lombok.Data;

import java.util.Map;

@Data
public class ObjectUploadResult {
    private boolean success;
    private String fileName;
    private Long fileSize;
    private String mimeType;
    private int width;
    private int height;
    private Map<String, Object> customValues;

    public ObjectUploadResult(boolean success, String fileName, Long fileSize, String mimeType, Map<String, Object> customValues) {
        this.success = success;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.mimeType = mimeType;
        this.customValues = customValues;
    }

    public static ObjectUploadResult success(String fileName, Long fileSize, String mimeType, Map<String, Object> customValues){
        return new ObjectUploadResult(true, fileName, fileSize, mimeType,customValues);
    }
    public static ObjectUploadResult fail(){
        return new ObjectUploadResult(false, null, null, null, null);
    }
}
