package com.piliofpala.craftstudio.shared.infra.media;

public class MimeType {
    private final String mimeType;
    public MimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getMimeType() {
        return mimeType;
    }

    public boolean isImage() {
        return mimeType != null && mimeType.startsWith("image/");
    }

    public String fileType() {
        if (mimeType == null || mimeType.isEmpty()) {
            return null;
        }
        String[] parts = mimeType.split("/");
        if (parts.length == 2) {
            return parts[1]; // 返回子类型，例如"png"
        }
        return null; // 格式无效
    }

    public static MimeType create(String mimeType) {
        return new MimeType(mimeType);
    }
}
