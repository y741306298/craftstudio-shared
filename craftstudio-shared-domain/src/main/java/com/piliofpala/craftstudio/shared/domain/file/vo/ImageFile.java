package com.piliofpala.craftstudio.shared.domain.file.vo;

public class ImageFile extends File {
    private ImageProperties imageProperties;

    public ImageFile() {
    }

    public ImageFile(ImageProperties imageProperties) {
        this.imageProperties = imageProperties;
    }

    public ImageProperties getImageProperties() {
        return imageProperties;
    }

    public void setImageProperties(ImageProperties imageProperties) {
        this.imageProperties = imageProperties;
    }

    public ImageFile copy() {
        ImageFile imageFile = new ImageFile();
        imageFile.setName(this.getName());
        imageFile.setMimeType(this.getMimeType());
        imageFile.setSizeInBytes(this.getSizeInBytes());
        imageFile.setFilePreview(this.getFilePreview());
        imageFile.setRawFile(this.getRawFile());
        imageFile.setImageProperties(this.getImageProperties());
        return imageFile;
    }

    public static ImageFile cloneFromFile(File file){
        ImageFile imageFile = new ImageFile();
        imageFile.setName(file.getName());
        imageFile.setMimeType(file.getMimeType());
        imageFile.setSizeInBytes(file.getSizeInBytes());
        imageFile.setFilePreview(file.getFilePreview());
        imageFile.setRawFile(file.getRawFile());
        return imageFile;
    }
}
