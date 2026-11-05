package com.piliofpala.craftstudio.shared.domain.file.vo;

public class ImageProperties {
    private String colorSpace;
    private int width;
    private int height;
    private float dpiX;
    private float dpiY;
    private boolean confirm;//是否确认，检测算法可能无法解析出属性值，这个字段用于标识

    public String getColorSpace() {
        return colorSpace;
    }

    public void setColorSpace(String colorSpace) {
        this.colorSpace = colorSpace;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public float getDpiX() {
        return dpiX;
    }

    public void setDpiX(float dpiX) {
        this.dpiX = dpiX;
    }

    public float getDpiY() {
        return dpiY;
    }

    public void setDpiY(float dpiY) {
        this.dpiY = dpiY;
    }

    public boolean isConfirm() {
        return confirm;
    }

    public void setConfirm(boolean confirm) {
        this.confirm = confirm;
    }
}
