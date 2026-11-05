package com.piliofpala.craftstudio.shared.domain.graphics.vo;

public class Size3D {
    private float width;
    private float height;
    private float depth;

    public Size3D() {
    }

    public Size3D(float width, float height, float depth) {
        this.width = width;
        this.height = height;
        this.depth = depth;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public float getDepth() {
        return depth;
    }

    public void setDepth(float depth) {
        this.depth = depth;
    }

    public float area() {
        return width * this.height;
    }

    public float volume() {
        return this.width * this.height * this.depth;
    }

    public float maxSide(){
        return Math.max(width, Math.max(height, depth));
    }

    public float minSide(){
        return Math.min(width, Math.min(height, depth));
    }

    public boolean valid(){
        return width>0 && height>0 && depth>0;
    }

    public Size3D clone() {
        return new Size3D(width, height, depth);
    }
}
