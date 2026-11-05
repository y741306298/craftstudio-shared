package com.piliofpala.craftstudio.shared.domain.file.vo;

public class FilePreview {
    private String thumbnail;
    private String preview;
    private String raw;

    public FilePreview() {
    }

    public FilePreview(String thumbnail, String preview, String raw) {
        this.thumbnail = thumbnail;
        this.preview = preview;
        this.raw = raw;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public String getRaw() {
        return raw;
    }

    public void setRaw(String raw) {
        this.raw = raw;
    }
}
