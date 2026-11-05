package com.piliofpala.craftstudio.shared.domain.file.vo;

public class File {
    private String name;
    private String mimeType;
    private long sizeInBytes;
    private String rawFile;
    private FilePreview filePreview;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public long getSizeInBytes() {
        return sizeInBytes;
    }

    public void setSizeInBytes(long sizeInBytes) {
        this.sizeInBytes = sizeInBytes;
    }

    public String getRawFile() {
        return rawFile;
    }

    public void setRawFile(String rawFile) {
        this.rawFile = rawFile;
    }

    public FilePreview getFilePreview() {
        return filePreview;
    }

    public void setFilePreview(FilePreview filePreview) {
        this.filePreview = filePreview;
    }
}
