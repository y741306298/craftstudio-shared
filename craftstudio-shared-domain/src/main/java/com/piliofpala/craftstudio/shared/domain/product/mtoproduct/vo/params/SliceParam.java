package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;

import java.util.List;

public class SliceParam extends ProcessParam {
    public List<Float> xs;
    public List<Float> ys;

    public SliceParam() {
    }

    public SliceParam(List<Float> xs, List<Float> ys) {
        this.xs = xs;
        this.ys = ys;
    }

    public List<Float> getXs() {
        return xs;
    }

    public void setXs(List<Float> xs) {
        this.xs = xs;
    }

    public List<Float> getYs() {
        return ys;
    }

    public void setYs(List<Float> ys) {
        this.ys = ys;
    }
}
